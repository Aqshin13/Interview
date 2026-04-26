package com.banking.config;


import com.banking.dto.event.Event;
import com.banking.dto.event.ResultEvent;
import com.banking.entity.SagaState;
import com.banking.repository.SagaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class RetryConfig {


    private final SagaRepository sagaRepository;
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelay =  60 * 1000)
    public void retry() {

        List<SagaState> states = sagaRepository
                .findByStatusIn(List.of(SagaState.SagaStatus.STARTED,
                        SagaState.SagaStatus.IN_PROGRESS));

        states = states.stream()
                .filter(x -> x.getLastUpdatedAt()
                        .isBefore(LocalDateTime.now().minusMinutes(10))).toList();

        System.out.println(states);
        states.forEach(this::checkSaga);

    }


    public void checkSaga(SagaState sagaState) {
        Event event = objectMapper.readValue(sagaState.getPayload(), Event.class);
        ResultEvent happyResult=new ResultEvent(event.transactionId(),
                event.senderId(),
                event.receiverId(),
                event.amount(), true);

        ResultEvent sadResult=new ResultEvent(event.transactionId(),
                event.senderId(),
                event.receiverId(),
                event.amount(), false);

        switch (sagaState.getCurrentStep()) {

            case TOPUP_REQUESTED -> kafkaTemplate.send("topup-processing-topic",
                    objectMapper.writeValueAsString(event));
            case TOPUP_COMPLETING -> kafkaTemplate.send("topup-result-processing-topic",
                    objectMapper.writeValueAsString(
                          happyResult
                    )
            );
            case TOPUP_CANCELLING -> kafkaTemplate.send("topup-result-processing-topic",
                    objectMapper.writeValueAsString(sadResult
                    )
            );

            case PURCHASE_REQUESTED -> kafkaTemplate.send("purchase-processing-topic",
                    objectMapper.writeValueAsString(event));
            case PURCHASE_COMPLETING -> kafkaTemplate.send("purchase-result-processing-topic",
                    objectMapper.writeValueAsString(happyResult
                    )
            );
            case PURCHASE_CANCELLING -> kafkaTemplate.send("purchase-result-processing-topic",
                    objectMapper.writeValueAsString(
                            sadResult
                    )
            );

            case REFUND_REQUESTED -> kafkaTemplate.send("refund-processing-topic",
                    objectMapper.writeValueAsString(event));
            case REFUND_COMPLETING -> kafkaTemplate.send("refund-result-processing-topic",
                    objectMapper.writeValueAsString(
                            happyResult
                    )
            );
            case REFUND_CANCELLING -> kafkaTemplate.send("refund-result-processing-topic",
                    objectMapper.writeValueAsString(
                            sadResult
                    )
            );


        }


    }


}
