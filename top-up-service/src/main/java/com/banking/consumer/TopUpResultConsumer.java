package com.banking.consumer;

import com.banking.dto.event.ResultEvent;
import com.banking.service.impl.TransferServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class TopUpResultConsumer {

    private  final TransferServiceImpl service;
    private final KafkaTemplate<String,Object> kafkaTemplate;
    private final ObjectMapper objectMapper;
    @RetryableTopic(
            attempts = "4",
            backOff = @BackOff(delay = 2000, multiplier = 1.5, maxDelay = 10000),
            autoCreateTopics = "true",
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE
    )
    @KafkaListener(topics = "topup-result-processing-topic", groupId = "top-up-group")
    public void consume(ConsumerRecord<String, String> record) {
        ResultEvent  event=objectMapper
                .readValue(objectMapper.readValue(record.value(),String.class),
                        ResultEvent.class);

        if (event.isSuccess()){
            service.onSUCCESS(event);
        }else{
            service.onFAILED(event);
        }

    }
}
