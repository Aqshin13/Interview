package com.banking.consumer;

import com.banking.dto.event.ResultEvent;
import com.banking.service.PurchaseServiceInter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class PurchaseResultConsumer {

    private final PurchaseServiceInter service;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "purchase-result-processing-topic", groupId = "purchase-group")
    public void consume(ConsumerRecord<String, String> record) {
        ResultEvent event = objectMapper
                .readValue(objectMapper.readValue(record.value(), String.class),
                        ResultEvent.class);
        if (event.isSuccess()) {
            service.purchaseOnSuccess(event);
        } else {
            service.purchaseOnFailed(event);
        }

    }
}
