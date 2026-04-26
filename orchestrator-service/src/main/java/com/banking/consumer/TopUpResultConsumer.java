package com.banking.consumer;

import com.banking.dto.event.ResultEvent;
import com.banking.service.impl.ManageServiceImpl;
import com.banking.service.inter.ManageServiceInter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@RequiredArgsConstructor
@Component
@Slf4j
public class TopUpResultConsumer {


    private final ManageServiceInter manageService;
    private final ObjectMapper objectMapper;


    @KafkaListener(topics = "top-up-result-topic", groupId = "orchestrator-service-group")
    public void consume(ConsumerRecord<String, String> record) {
        ResultEvent event=objectMapper
                .readValue(objectMapper
                        .readValue(record.value(),String.class),ResultEvent.class);
        try {
            manageService.handleResultTopUp(event);
        } catch (Exception e) {
            System.out.println(e);
//            throw new RuntimeException(e);
        }
    }
}
