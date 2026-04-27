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

    private final CustomerRepository repository;
    private final CustomerMapper customerMapper;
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
                .orElseThrow(() -> new CustomerNotFoundException("Customer is not found"));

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



}
