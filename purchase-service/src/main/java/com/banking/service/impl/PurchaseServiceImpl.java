package com.banking.service.impl;

import com.banking.dao.TransactionRepository;
import com.banking.dto.event.Event;
import com.banking.dto.event.ResultEvent;
import com.banking.dto.request.PurchaseRequest;
import com.banking.dto.response.PurchaseResponse;
import com.banking.entity.Outbox;
import com.banking.entity.Transaction;
import com.banking.service.OutboxService;
import com.banking.service.PurchaseServiceInter;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class PurchaseServiceImpl implements PurchaseServiceInter {

    private final TransactionRepository transactionRepository;
    private final OutboxService outboxService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackOn = Exception.class)
    public PurchaseResponse createPurchase(PurchaseRequest request) {
        Transaction transaction = Transaction
                .builder()
                .sender(request.sender())
                .receiver(request.receiver())
                .amount(request.amount())
                .isRefund(false)
                .type(Transaction.TransactionType.PURCHASE)
                .status(Transaction.TransactionStatus.PROCESSING)
                .build();
        Transaction fromDB = transactionRepository.save(transaction);
        Event event = new Event(fromDB.getId(),
                fromDB.getSender(),
                fromDB.getReceiver(),
                fromDB.getAmount());
        Outbox outbox = Outbox.builder()
                .aggregateType("purchase-created-topic")
                .type("createPurchase")
                .aggregateId(event.transactionId() + "PURCHASE")
                .payload(objectMapper.writeValueAsString(event))
                .build();
        outboxService.saveSuccess(outbox);

        return PurchaseResponse.builder()
                .id(fromDB.getId())
                .sender(fromDB.getSender())
                .status(fromDB.getStatus())
                .receiver(fromDB.getReceiver())
                .type(fromDB.getType())
                .amount(fromDB.getAmount())
                .build();
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public void purchaseOnFailed(ResultEvent event) {
        handlePurchase(event,Transaction.TransactionStatus.FAILED,
                "purchaseFailedFinished"
               );

    }
    @Transactional(rollbackOn = Exception.class)
    @Override
    public void purchaseOnSuccess(ResultEvent event) {
       handlePurchase(event,Transaction.TransactionStatus.SUCCESS,
               "purchaseSuccessFinished");
    }




    private void handlePurchase(ResultEvent event,
                                Transaction.TransactionStatus status,
                                String eventType

    ){
        Transaction transaction = transactionRepository.findById(event.transactionId())
                .orElseThrow(() -> new RuntimeException("Transaction is not found"));
        transaction.setStatus(status);
        transactionRepository.save(transaction);
        Outbox outbox = Outbox.builder()
                .aggregateType("purchase-finish-topic")
                .type(eventType)
                .aggregateId(event.transactionId() + "PURCHASE")
                .payload(objectMapper.writeValueAsString(event))
                .build();
        outboxService.saveSuccess(outbox);
    }
}
