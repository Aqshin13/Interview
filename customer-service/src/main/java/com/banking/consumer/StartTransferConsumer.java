package com.banking.consumer;


import com.banking.dao.InboxRepository;
import com.banking.dto.event.Event;
import com.banking.dto.event.ResultEvent;
import com.banking.entity.Outbox;
import com.banking.exception.CustomerNotFoundException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.service.impl.OutboxService;
import com.banking.service.inter.CustomerServiceInter;
import com.banking.util.ConvertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class StartTransferConsumer {

    private final CustomerServiceInter customerServiceInter;
    private final KafkaTemplate<String, Long> producer;
    private final OutboxService service;
    private final ObjectMapper objectMapper;

    @RetryableTopic(
            attempts = "4",
            backOff = @BackOff(delay = 2000, multiplier = 1.5, maxDelay = 10000),
            autoCreateTopics = "true",
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE

    )
    @KafkaListener(topics = "topup-processing-topic",
            groupId = "customer-service-group")
    public void consume(ConsumerRecord<String, String> record) {

        Event event=ConvertUtil.convertToEvent(record);
        log.info("Transfer is started {}", record);
        customerServiceInter
                .processTransfer(event);
        log.info("Transfer is finished successfully {}", record);

    }


    @DltHandler
    public void handleDlt(ConsumerRecord<String, String> record) {
        Event event= ConvertUtil.convertToEvent(record);
        log.error("Error is occurred when transfer {}", event);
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
