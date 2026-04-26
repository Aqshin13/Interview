package com.banking.consumer;


import com.banking.dto.event.ResultEvent;
import com.banking.service.impl.ManageServiceImpl;
import com.banking.service.inter.ManageServiceInter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@RequiredArgsConstructor
@Component
@Slf4j
public class PurchaseResultConsumer {

    private final ManageServiceInter manageService;
    private final ObjectMapper objectMapper;


    @KafkaListener(topics = "purchase-result-topic", groupId = "orchestrator-service-group")
    public void consume(ConsumerRecord<String, String> record) {
        ResultEvent event=objectMapper
                .readValue(objectMapper
                        .readValue(record.value(),String.class),ResultEvent.class);
        try {
            manageService.handleResultPurchase(event);
        } catch (Exception e) {
            System.out.println(e);
//            throw new RuntimeException(e);
        }
    }
}
