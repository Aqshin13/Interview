package com.banking.consumer;

import com.banking.dto.event.Event;
import com.banking.service.impl.ManageServiceImpl;
import com.banking.service.inter.ManageServiceInter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreateTopUpConsumer {

    private final ManageServiceInter service;
    private final ObjectMapper objectMapper;


    @KafkaListener(topics = "topup-created-topic", groupId = "orchestrator-service-group")
    public void consume(ConsumerRecord<String, String> record) {
           String s=objectMapper.readValue(record.value(), String.class);

            service.handleTopUpCreate(objectMapper.readValue(s,Event.class));


    }


    @DltHandler
    public void handleDlt(Event id) {
        log.error("Create transfer topic error {}",id);
    }


}
