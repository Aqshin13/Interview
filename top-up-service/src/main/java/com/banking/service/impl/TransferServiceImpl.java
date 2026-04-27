package com.banking.service.impl;


import com.banking.dao.TransferTransactionRepository;
import com.banking.dto.event.Event;
import com.banking.dto.event.ResultEvent;
import com.banking.dto.request.TransferRequest;
import com.banking.dto.response.TransactionDTO;
import com.banking.entity.Outbox;
import com.banking.entity.TransferTransaction;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@RequiredArgsConstructor
@Service
public class TransferServiceImpl {


    private final TransferTransactionRepository repository;

    private final KafkaTemplate<String, Event> producer;
    private final OutboxService outboxService;
    private final ObjectMapper objectMapper;


    public List<TransactionDTO> getAll(long customerId) {
        return repository.
                findAllByReceiverOrSender(customerId, customerId)
                .stream()
                .map(x -> new TransactionDTO(x.getId(),x.getType(),
                        x.getSender(),
                        x.getReceiver(),
                        x.getCreatedTime(),
                        x.getStatus(),
                        x.getAmount()
                )).toList();
    }

    @Transactional(rollbackOn = Exception.class)
    public void createTopUpRequest(TransferRequest request) {
        TransferTransaction transferTransaction = TransferTransaction.builder()
                .sender(request.sender())
                .amount(request.amount())
                .receiver(request.receiver())
                .type(TransferTransaction.TransactionType.TOP_UP)
                .status(TransferTransaction.TransactionStatus.PROCESSING)
                .build();

        TransferTransaction fromDB = repository.save(transferTransaction);
        Event event = new Event(fromDB.getId(),
                fromDB.getSender(),
                fromDB.getReceiver(),
                fromDB.getAmount());

        Outbox outbox = Outbox.builder()
                .aggregateType("topup-created-topic")
                .type("topUpCreate")
                .aggregateId(event.transactionId()+"TOPUP")
                .payload(objectMapper.writeValueAsString(event))
                .build();

        outboxService.saveSuccess(outbox);

    }

    @Transactional(rollbackOn = Exception.class)
    public void onFAILED(ResultEvent event) {

        handler(event,TransferTransaction.TransactionStatus.FAILED,
                "topUpFailedFinished");

    }


    @Transactional(rollbackOn = Exception.class)
    public void onSUCCESS(ResultEvent event) {
        handler(event,TransferTransaction.TransactionStatus.SUCCESS,
                "topUpSuccessFinished");

    }



    private void handler(ResultEvent event, TransferTransaction.TransactionStatus status,String eventType){
        TransferTransaction transferTransaction = repository.findById(event.transactionId()).orElseThrow(
                () -> new RuntimeException("Transaction is not found")
        );
        transferTransaction.setStatus(status);
        repository.save(transferTransaction);

        Outbox outbox = Outbox.builder()
                .aggregateType("top-up-finish-topic")
                .type(eventType)
                .aggregateId(event.transactionId()+"TOPUP")
                .payload(objectMapper.writeValueAsString(event))
                .build();

        outboxService.saveSuccess(outbox);


    }



}
