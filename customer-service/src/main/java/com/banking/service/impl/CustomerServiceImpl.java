package com.banking.service.impl;

import com.banking.client.PurchaseServiceClient;
import com.banking.client.TopupServiceClient;
import com.banking.client.dto.Transaction;
import com.banking.dao.CustomerRepository;
import com.banking.dao.InboxRepository;
import com.banking.dto.event.Event;
import com.banking.dto.event.ResultEvent;
import com.banking.dto.request.CustomerSaveRequest;
import com.banking.dto.response.BalanceResponse;
import com.banking.dto.response.CustomerHistory;
import com.banking.dto.response.CustomerResponse;
import com.banking.entity.Customer;
import com.banking.entity.Inbox;
import com.banking.entity.Outbox;
import com.banking.exception.CustomerNotFoundException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.mapper.CustomerMapper;
import com.banking.service.inter.CustomerServiceInter;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerServiceInter {

    private final KafkaTemplate<String, Object> producer;
    private final CustomerRepository repository;
    private final CustomerMapper customerMapper;
    private final OutboxService service;
    private final ObjectMapper objectMapper;
    private final InboxRepository inboxRepository;
    private final TopupServiceClient topupServiceClient;
    private final PurchaseServiceClient purchaseServiceClient;

    @Override
    public CustomerResponse save(CustomerSaveRequest request) {
        return customerMapper.mapToResponseFromEntity(
                repository.save(customerMapper.mapToEntityFromRequest(request))
        );
    }


    @Override
    public Customer findByGSM(String gsm) {
        return repository.findByGsmNumber(gsm).orElse(null);
    }

    @Override
    public CustomerHistory getCustomer(long id) {
        Customer customer = repository.findById(id)
                .orElseThrow(()->new CustomerNotFoundException("Customer is not found"));

        System.out.println(customer.getBalance());
        List<Transaction> topops = topupServiceClient.getAllTopUp(id);
        List<Transaction> purchaseAndRefunds = purchaseServiceClient.getAllPurchaseAndRefunds(id);


        return CustomerHistory.builder()
                .name(customer.getName())
                .balance(customer.getBalance())
                .purchaseAndRefund(purchaseAndRefunds)
                .topUpTransactions(topops)
                .build();

    }


    @Override
    @Transactional(rollbackOn = Exception.class)
    public void processTransfer(Event event) {

        if (inboxRepository.existsByMessageId(event.transactionId() + "TOPUP")) {
            return;
        }

        try {
            transferMoney(event);
            Outbox outbox = Outbox.builder()
                    .aggregateType("top-up-result-topic")
                    .type("successTopup")
                    .aggregateId(event.transactionId().toString())
                    .payload(objectMapper.writeValueAsString(new ResultEvent(event
                            .transactionId(),
                            event.senderId(),
                            event.receiverId(),
                            event.amount(), true)))
                    .build();
            service.saveSuccess(outbox);
            inboxRepository.save(Inbox.builder().messageId(event.transactionId() + "TOPUP").build());
        } catch (CustomerNotFoundException | InsufficientBalanceException exception) {
            Outbox outbox = Outbox.builder()
                    .aggregateType("top-up-result-topic")
                    .type("failedTopup")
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
    public void processPurchase(Event event) {
        if (inboxRepository.existsByMessageId(event.transactionId() + "PURCHASE")) {
            return;
        }

        try {
            transferMoney(event);
            Outbox outbox = Outbox.builder()
                    .aggregateType("purchase-result-topic")
                    .type("successPurchase")
                    .aggregateId(event.transactionId().toString())
                    .payload(objectMapper.writeValueAsString(new ResultEvent(event
                            .transactionId(),
                            event.senderId(),
                            event.receiverId(),
                            event.amount(), true)))
                    .build();
            service.saveSuccess(outbox);
            inboxRepository.save(Inbox.builder().messageId(event.transactionId() + "PURCHASE").build());

        } catch (CustomerNotFoundException | InsufficientBalanceException exception) {
            Outbox outbox = Outbox.builder()
                    .aggregateType("purchase-result-topic")
                    .type("failedPurchase")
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
    public void processRefund(Event event) {
        if (inboxRepository.existsByMessageId(event.transactionId() + "REFUND")) {
            return;
        }
        try {
            transferMoney(event);
            Outbox outbox = Outbox.builder()
                    .aggregateType("refund-result-topic")
                    .type("successRefund")
                    .aggregateId(event.transactionId().toString())
                    .payload(objectMapper.writeValueAsString(new ResultEvent(event
                            .transactionId(),
                            event.senderId(),
                            event.receiverId(),
                            event.amount(), true)))
                    .build();
            service.saveSuccess(outbox);
            inboxRepository.save(Inbox.builder().messageId(event.transactionId() + "REFUND").build());

        } catch (RuntimeException exception) {
            Outbox outbox = Outbox.builder()
                    .aggregateType("refund-result-topic")
                    .type("failedRefund")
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
    public BalanceResponse getBalance(Long id) {
        Customer customer = repository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer is not found"));
        return customerMapper.mapToBalanceResponseFromEntity(customer);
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
