package com.banking.service.impl;


import com.banking.dao.TransactionRepository;
import com.banking.dto.event.Event;
import com.banking.dto.event.ResultEvent;
import com.banking.entity.Outbox;
import com.banking.entity.Transaction;
import com.banking.exception.AuthException;
import com.banking.service.OutboxService;
import com.banking.service.RefundServiceInter;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class RefundServiceImpl implements RefundServiceInter {


    private final TransactionRepository transactionRepository;
    private final OutboxService outboxService;
    private final ObjectMapper objectMapper;


    @Transactional(rollbackOn = Exception.class)
    public void refundOnFailed(ResultEvent event) {

        Transaction transaction = transactionRepository.findById(event.transactionId())
                .orElseThrow(() -> new RuntimeException("Transaction is not found"));
        transaction.setStatus(Transaction.TransactionStatus.FAILED);
        transactionRepository.save(transaction);
        Outbox outbox = Outbox.builder()
                .aggregateType("refund-finish-topic")
                .type("refundFailedFinished")
                .aggregateId(event.transactionId() + "REFUND")
                .payload(objectMapper.writeValueAsString(event))
                .build();
        outboxService.saveSuccess(outbox);
    }

    @Transactional(rollbackOn = Exception.class)
    public void refundOnSuccess(ResultEvent event) {

        Transaction transaction = transactionRepository.findById(event.transactionId())
                .orElseThrow(() -> new RuntimeException("Transaction is not found"));
        transaction.setStatus(Transaction.TransactionStatus.SUCCESS);
        Transaction purchase = transaction.getPurchase();
        purchase.setRefund(true);
        transactionRepository.save(purchase);
        transactionRepository.save(transaction);

        Outbox outbox = Outbox.builder()
                .aggregateType("refund-finish-topic")
                .type("refundSuccessFinished")
                .aggregateId(event.transactionId() + "REFUND")
                .payload(objectMapper.writeValueAsString(event))
                .build();
        outboxService.saveSuccess(outbox);
    }


    @Transactional(rollbackOn = Exception.class)
    public void createRefund(Long id,String senderId) {

        Transaction transaction = transactionRepository.getTransaction(id)
                .orElseThrow(() -> new RuntimeException("Transaction is not found"));

        if(transaction.getSender()!=Long.parseLong(senderId)){
            throw new AuthException("Unauthorized");
        }

        Transaction transactionRefund = Transaction
                .builder()
                .sender(transaction.getReceiver())
                .receiver(transaction.getSender())
                .amount(transaction.getAmount()
                        .multiply(new BigDecimal("0.33")))
                .isRefund(false)
                .type(Transaction.TransactionType.REFUND)
                .status(Transaction.TransactionStatus.PROCESSING)
                .purchase(transaction)
                .build();

        Transaction fromDB = transactionRepository.save(transactionRefund);


        Event event = new Event(
                fromDB.getId(),
                fromDB.getSender(),
                fromDB.getReceiver(),
                fromDB.getAmount()
        );

        Outbox outbox = Outbox.builder()
                .aggregateType("refund-created-topic")
                .type("createRefund")
                .aggregateId(event.transactionId() + "REFUND")
                .payload(objectMapper.writeValueAsString(event))
                .build();
        outboxService.saveSuccess(outbox);

    }




}
