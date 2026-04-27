package com.banking.service.impl;


import com.banking.dto.event.Event;
import com.banking.dto.event.ResultEvent;
import com.banking.entity.Outbox;
import com.banking.entity.SagaState;
import com.banking.repository.SagaRepository;
import com.banking.service.inter.ManageServiceInter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ManageServiceImpl implements ManageServiceInter {


    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaTemplate<String, Long> producer;
    private final SagaRepository sagaRepository;
    private final ObjectMapper objectMapper;
    private final OutboxService outboxService;

    private void handleCreate(Event event,
                              SagaState.SagaStep step,
                              SagaState.SagaType type,
                              String topicName,
                              String eventType,
                              String suffix){

        log.info(suffix+" [SAGA START] : {}", event.transactionId());
        if (sagaRepository.findByBusinessIdAndSagaType(String.valueOf(event
                .transactionId()), type).isPresent()) {
            log.warn(suffix+" [SAGA SKIP] Artıq mövcuddur.  : {}", event.transactionId());
            return;
        }
        SagaState saga = SagaState.builder()
                .businessId(event.transactionId().toString())
                .currentStep(step)
                .sagaType(type)
                .status(SagaState.SagaStatus.STARTED)
                .payload(objectMapper.writeValueAsString(event))
                .lastUpdatedAt(LocalDateTime.now())
                .build();
        sagaRepository.save(saga);

        Outbox outbox = Outbox.builder()
                .aggregateType(topicName)
                .type(eventType)
                .aggregateId(event.transactionId() + suffix)
                .payload(objectMapper.writeValueAsString(event))
                .build();

        outboxService.saveSuccess(outbox);
    }

    public void handleResult(ResultEvent event,
                             SagaState.SagaType sagaType,
                             SagaState.SagaStep firstStep,
                             SagaState.SagaStep successStep,
                             SagaState.SagaStep failedStep,
                             String topicName,
                             String successType,
                             String failedType,
                             String suffix
    ){
        SagaState sagaState = sagaRepository
                .findByBusinessIdAndSagaType(event.transactionId().toString(),
                        sagaType).get();
        if (sagaState.getCurrentStep() != firstStep) {
            log.warn(suffix+" [SAGA SKIP] Step: {}", sagaState.getCurrentStep());
            return;
        }
        if (event.isSuccess()) {
            updateSaga(sagaState, successStep, SagaState.SagaStatus.IN_PROGRESS);
            log.info(suffix+" [SAGA COMPLETING] : {}", event.transactionId());
            Outbox outbox = Outbox.builder()
                    .aggregateType(topicName)
                    .type(successType)
                    .aggregateId(event.transactionId() + suffix)
                    .payload(objectMapper.writeValueAsString(event))
                    .build();
            outboxService.saveSuccess(outbox);
        } else {
            updateSaga(sagaState, failedStep, SagaState.SagaStatus.FAILED);
            Outbox outbox = Outbox.builder()
                    .aggregateType(topicName)
                    .type(failedType)
                    .aggregateId(event.transactionId() + suffix)
                    .payload(objectMapper.writeValueAsString(event))
                    .build();
            outboxService.saveSuccess(outbox);
        }

    }



    @Transactional(rollbackFor = Exception.class)
    public void handleTopUpCreate(Event event) {
      handleCreate(event,
              SagaState.SagaStep.TOPUP_REQUESTED,
              SagaState.SagaType.TOPUP_SAGA,
              "topup-processing-topic",
              "topUpProcessing",
              "TOPUP");
    }


    @Transactional(rollbackFor = Exception.class)
    public void handlePurchaseCreate(Event event) {
        handleCreate(event,
                SagaState.SagaStep.PURCHASE_REQUESTED,
                SagaState.SagaType.PURCHASE_SAGA,
                "purchase-processing-topic",
                "purchaseProcessing",
                "PURCHASE");
    }




    @Transactional(rollbackFor = Exception.class)
    public void handleRefundCreate(Event event) {
        handleCreate(event,
                SagaState.SagaStep.REFUND_REQUESTED,
                SagaState.SagaType.REFUND_SAGA,
                "refund-processing-topic",
                "refundProcessing",
                "REFUND");
    }


    @Transactional(rollbackFor = Exception.class)
    public void handleResultTopUp(ResultEvent event) {
        handleResult(event,SagaState.SagaType.TOPUP_SAGA,
                SagaState.SagaStep.TOPUP_REQUESTED,SagaState.SagaStep.TOPUP_COMPLETING,
                SagaState.SagaStep.TOPUP_CANCELLING,"topup-result-processing-topic",
                "topUpCompleting","topUpCanceling","TOPUP"
                );
    }



    @Transactional(rollbackFor = Exception.class)
    public void handleResultPurchase(ResultEvent event) {
        handleResult(event,SagaState.SagaType.PURCHASE_SAGA,
                SagaState.SagaStep.PURCHASE_REQUESTED,SagaState.SagaStep.PURCHASE_COMPLETING,
                SagaState.SagaStep.PURCHASE_CANCELLING,"purchase-result-processing-topic",
                "purchaseCompleting","purchaseCanceling","PURCHASE"
        );
    }


    @Transactional(rollbackFor = Exception.class)
    public void handleResultRefund(ResultEvent event) {
        handleResult(event,SagaState.SagaType.REFUND_SAGA,
                SagaState.SagaStep.REFUND_REQUESTED,SagaState.SagaStep.REFUND_COMPLETING,
                SagaState.SagaStep.REFUND_CANCELLING,"refund-result-processing-topic",
                "refundCompleting","refundCanceling","REFUND"
        );
    }


    private void updateSaga(SagaState saga, SagaState.SagaStep step, SagaState.SagaStatus status) {
        saga.setCurrentStep(step);
        saga.setStatus(status);
        saga.setLastUpdatedAt(LocalDateTime.now());
        sagaRepository.save(saga);
    }


}
