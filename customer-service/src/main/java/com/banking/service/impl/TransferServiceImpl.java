package com.banking.service.impl;

import com.banking.client.PurchaseServiceClient;
import com.banking.client.TopupServiceClient;
import com.banking.dao.CustomerRepository;
import com.banking.dao.InboxRepository;
import com.banking.dto.event.Event;
import com.banking.dto.event.ResultEvent;
import com.banking.entity.Customer;
import com.banking.entity.Inbox;
import com.banking.entity.Outbox;
import com.banking.exception.CustomerNotFoundException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.service.inter.TransferServiceInter;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransferServiceImpl implements TransferServiceInter {

    private final CustomerRepository repository;
    private final OutboxService service;
    private final ObjectMapper objectMapper;
    private final InboxRepository inboxRepository;

    private void processHandler(Event event
            , String eventSuffix
            , String topicName
            , String typeSuccess
            , String typeFailed) {
        if (inboxRepository.existsByMessageId(event.transactionId() + eventSuffix)) {
            return;
        }
        try {
            transferMoney(event);
            Outbox outbox = Outbox.builder()
                    .aggregateType(topicName)
                    .type(typeSuccess)
                    .aggregateId(event.transactionId().toString())
                    .payload(objectMapper.writeValueAsString(new ResultEvent(event
                            .transactionId(),
                            event.senderId(),
                            event.receiverId(),
                            event.amount(), true)))
                    .build();
            service.saveSuccess(outbox);
            inboxRepository.save(Inbox.builder().messageId(event.transactionId() + eventSuffix).build());
        } catch (CustomerNotFoundException | InsufficientBalanceException exception) {
            Outbox outbox = Outbox.builder()
                    .aggregateType(topicName)
                    .type(typeFailed)
                    .aggregateId(event.transactionId().toString())
                    .payload(objectMapper.writeValueAsString(new ResultEvent(event
                            .transactionId(),
                            event.senderId(),
                            event.receiverId(),
                            event.amount(), false)))
                    .build();
            service.saveFailed(outbox);
        }
    }


    @Override
    @Transactional(rollbackOn = Exception.class)
    public void processTransfer(Event event) {
        processHandler(event, "TOPUP",
                "top-up-result-topic",
                "successTopup"
                , "failedTopup");
    }

    @Override
    @Transactional(rollbackOn = Exception.class)
    public void processPurchase(Event event) {
        processHandler(event, "PURCHASE",
                "purchase-result-topic",
                "successPurchase", "failedPurchase");
    }

    @Override
    @Transactional(rollbackOn = Exception.class)
    public void processRefund(Event event) {
        processHandler(event,
                "REFUND",
                "refund-result-topic",
                "successRefund",
                "failedRefund");
    }

    private void transferMoney(Event event) {
        Customer sender = repository.findById(event.senderId())
                .orElseThrow(() -> new CustomerNotFoundException("Customer is not found"));
        Customer receiver = repository.findById(event.receiverId())
                .orElseThrow(() -> new CustomerNotFoundException("Customer is not found"));
        if (event.amount().compareTo(sender.getBalance()) > 0) {
            log.error("Balance is not enough {}", event.amount());
            throw new InsufficientBalanceException("Balance is not enough");
        }
        sender.setBalance(sender.getBalance().subtract(event.amount()));
        receiver.setBalance(receiver.getBalance().add(event.amount()));
        repository.saveAll(List.of(sender, receiver));
    }
}
