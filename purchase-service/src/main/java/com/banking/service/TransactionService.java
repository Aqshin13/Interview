package com.banking.service;


import com.banking.dao.TransactionRepository;
import com.banking.dto.event.Event;
import com.banking.dto.event.ResultEvent;
import com.banking.dto.request.PurchaseRequest;
import com.banking.dto.response.PurchaseResponse;
import com.banking.dto.response.TransactionDTO;
import com.banking.entity.Outbox;
import com.banking.entity.Transaction;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {


    private final TransactionRepository transactionRepository;
    private final KafkaTemplate<String, Event> producer;
    private final OutboxService outboxService;
    private final ObjectMapper objectMapper;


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
    public void onFAILEDPurchase(ResultEvent event) {

        Transaction transaction = transactionRepository.findById(event.transactionId())
                .orElseThrow(() -> new RuntimeException("Transaction is not found"));
        transaction.setStatus(Transaction.TransactionStatus.FAILED);
        transactionRepository.save(transaction);
        Outbox outbox = Outbox.builder()
                .aggregateType("purchase-finish-topic")
                .type("purchaseFailedFinished")
                .aggregateId(event.transactionId() + "PURCHASE")
                .payload(objectMapper.writeValueAsString(event))
                .build();
        outboxService.saveSuccess(outbox);
    }

    @Transactional(rollbackOn = Exception.class)
    public void onSUCCESSPurchase(ResultEvent event) {
        Transaction transaction = transactionRepository.findById(event.transactionId())
                .orElseThrow(() -> new RuntimeException("Transaction is not found"));
        transaction.setStatus(Transaction.TransactionStatus.SUCCESS);
        transactionRepository.save(transaction);
        Outbox outbox = Outbox.builder()
                .aggregateType("purchase-finish-topic")
                .type("purchaseSuccessFinished")
                .aggregateId(event.transactionId() + "PURCHASE")
                .payload(objectMapper.writeValueAsString(event))
                .build();
        outboxService.saveSuccess(outbox);

    }

    @Transactional(rollbackOn = Exception.class)
    public void onFAILEDRefund(ResultEvent event) {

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
    public void onSUCCESSRefund(ResultEvent event) {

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
            throw new RuntimeException("Unauthorized");
        }

        Transaction transactionRefund = Transaction
                .builder()
                .sender(transaction.getReceiver())
                .receiver(transaction.getSender())
                .amount(transaction.getAmount())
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


    public List<TransactionDTO> getAll(long customerId) {
        return transactionRepository.
                findAllByReceiverOrSender(customerId, customerId)
                .stream()
                .map(x -> new TransactionDTO(x.getId(), x.getType(),
                        x.getSender(),
                        x.getReceiver(),
                        x.getCreatedTime(),
                        x.getStatus(),
                        x.getAmount()
                )).toList();
    }


}
