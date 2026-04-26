package com.banking.consumer;

import com.banking.dto.event.ResultEvent;
import com.banking.entity.SagaState;
import com.banking.repository.SagaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Component
@Slf4j
public class PurchaseFinishConsumer {

    private final SagaRepository sagaRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "purchase-finish-topic", groupId = "orchestrator-service-group")
    public void consume(ConsumerRecord<String, String> record) {

        ResultEvent event=objectMapper.readValue(
                objectMapper.readValue(record.value(),String.class)
                ,ResultEvent.class);
        SagaState sagaState= sagaRepository.findByBusinessIdAndSagaType(event.transactionId().toString(),
                SagaState.SagaType.PURCHASE_SAGA).get();
        if (event.isSuccess()){
            sagaState.setCurrentStep(SagaState.SagaStep.PURCHASE_COMPLETED);
            sagaState.setStatus(SagaState.SagaStatus.COMPLETED);
        }else{
            sagaState.setCurrentStep(SagaState.SagaStep.PURCHASE_CANCELLED);
        }
        sagaState.setLastUpdatedAt(LocalDateTime.now());
        sagaRepository.save(sagaState);


    }

}
