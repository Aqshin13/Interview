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

    @Transactional(rollbackFor = Exception.class)
    public void handleTopUpCreate(Event event) {
        log.info("[SAGA START] TOPUP: {}", event.transactionId());
        if (sagaRepository.findByBusinessIdAndSagaType(String.valueOf(event
                .transactionId()), SagaState.SagaType.TOPUP_SAGA).isPresent()) {
            log.warn("[SAGA SKIP] Artıq mövcuddur. TOPUP : {}", event.transactionId());
            return;
        }
        SagaState saga = SagaState.builder()
                .businessId(event.transactionId().toString())
                .currentStep(SagaState.SagaStep.TOPUP_REQUESTED)
                .sagaType(SagaState.SagaType.TOPUP_SAGA)
                .status(SagaState.SagaStatus.STARTED)
                .payload(objectMapper.writeValueAsString(event))
                .retryCount(0)
                .lastUpdatedAt(LocalDateTime.now())
                .build();
        sagaRepository.save(saga);

        Outbox outbox = Outbox.builder()
                .aggregateType("topup-processing-topic")
                .type("topUpProcessing")
                .aggregateId(event.transactionId() + "TOPUP")
                .payload(objectMapper.writeValueAsString(event))
                .build();

        outboxService.saveSuccess(outbox);
    }


    @Transactional(rollbackFor = Exception.class)
    public void handleResultTopUp(ResultEvent event) {
        SagaState sagaState = sagaRepository.findByBusinessIdAndSagaType(event.transactionId().toString(),
                SagaState.SagaType.TOPUP_SAGA).get();
        if (sagaState.getCurrentStep() != SagaState.SagaStep.TOPUP_REQUESTED) {
            log.warn("[SAGA SKIP] Step: {}", sagaState.getCurrentStep());
            return;
        }
        if (event.isSuccess()) {
            updateSaga(sagaState, SagaState.SagaStep.TOPUP_COMPLETING, SagaState.SagaStatus.IN_PROGRESS);
            log.info("[SAGA COMPLETING] TOPUP: {}", event.transactionId());
            Outbox outbox = Outbox.builder()
                    .aggregateType("topup-result-processing-topic")
                    .type("topUpCompleting")
                    .aggregateId(event.transactionId() + "TOPUP")
                    .payload(objectMapper.writeValueAsString(event))
                    .build();
            outboxService.saveSuccess(outbox);
        } else {
            updateSaga(sagaState, SagaState.SagaStep.TOPUP_CANCELLING, SagaState.SagaStatus.FAILED);
            Outbox outbox = Outbox.builder()
                    .aggregateType("topup-result-processing-topic")
                    .type("topUpCanceling")
                    .aggregateId(event.transactionId() + "TOPUP")
                    .payload(objectMapper.writeValueAsString(event))
                    .build();
            outboxService.saveSuccess(outbox);
        }
    }

    // yuxaridaki kodlar topup-a xidmet edir
    @Transactional(rollbackFor = Exception.class)
    public void handlePurchaseCreate(Event event) {
        log.info("[SAGA START] PURCHASE_SAGA: {}", event.transactionId());
        if (sagaRepository.findByBusinessIdAndSagaType(String.valueOf(event
                .transactionId()), SagaState.SagaType.PURCHASE_SAGA).isPresent()) {
            log.warn("[SAGA SKIP] Artıq mövcuddur. PURCHASE_SAGA : {}", event.transactionId());
            return;
        }
        SagaState saga = SagaState.builder()
                .businessId(event.transactionId().toString())
                .currentStep(SagaState.SagaStep.PURCHASE_REQUESTED)
                .sagaType(SagaState.SagaType.PURCHASE_SAGA)
                .status(SagaState.SagaStatus.STARTED)
                .payload(objectMapper.writeValueAsString(event))
                .retryCount(0)
                .lastUpdatedAt(LocalDateTime.now())
                .build();
        sagaRepository.save(saga);

        Outbox outbox = Outbox.builder()
                .aggregateType("purchase-processing-topic")
                .type("purchaseProcessing")
                .aggregateId(event.transactionId() + "PURCHASE")
                .payload(objectMapper.writeValueAsString(event))
                .build();
        outboxService.saveSuccess(outbox);

    }

    @Transactional(rollbackFor = Exception.class)
    public void handleResultPurchase(ResultEvent event) {

        SagaState sagaState = sagaRepository.findByBusinessIdAndSagaType(event.transactionId().toString(),
                SagaState.SagaType.PURCHASE_SAGA).get();
        if (sagaState.getCurrentStep() != SagaState.SagaStep.PURCHASE_REQUESTED) {
            log.warn("[SAGA SKIP] Step: {}", sagaState.getCurrentStep());
            return;
        }
        if (event.isSuccess()) {
            updateSaga(sagaState, SagaState.SagaStep.PURCHASE_COMPLETING, SagaState.SagaStatus.IN_PROGRESS);
            log.info("[SAGA COMPLETED] PURCHASE: {}", event.transactionId());
            Outbox outbox = Outbox.builder()
                    .aggregateType("purchase-result-processing-topic")
                    .type("purchaseCompleting")
                    .aggregateId(event.transactionId() + "PURCHASE")
                    .payload(objectMapper.writeValueAsString(event))
                    .build();
            outboxService.saveSuccess(outbox);

        } else {
            updateSaga(sagaState, SagaState.SagaStep.PURCHASE_CANCELLING, SagaState.SagaStatus.FAILED);
            Outbox outbox = Outbox.builder()
                    .aggregateType("purchase-result-processing-topic")
                    .type("purchaseCanceling")
                    .aggregateId(event.transactionId() + "PURCHASE")
                    .payload(objectMapper.writeValueAsString(event))
                    .build();
            outboxService.saveSuccess(outbox);
        }


    }

    // yuxaridakilar purchase ucundur

    @Transactional(rollbackFor = Exception.class)
    public void handleRefundCreate(Event event) {
        log.info("[SAGA START] REFUND: {}", event.transactionId());
        if (sagaRepository.findByBusinessIdAndSagaType(String.valueOf(event
                .transactionId()), SagaState.SagaType.REFUND_SAGA).isPresent()) {
            log.warn("[SAGA SKIP] Artıq mövcuddur. REFUND : {}", event.transactionId());
            return;
        }
        SagaState saga = SagaState.builder()
                .businessId(event.transactionId().toString())
                .currentStep(SagaState.SagaStep.REFUND_REQUESTED)
                .sagaType(SagaState.SagaType.REFUND_SAGA)
                .status(SagaState.SagaStatus.STARTED)
                .payload(objectMapper.writeValueAsString(event))
                .retryCount(0)
                .lastUpdatedAt(LocalDateTime.now())
                .build();
        sagaRepository.save(saga);

        Outbox outbox = Outbox.builder()
                .aggregateType("refund-processing-topic")
                .type("refundProcessing")
                .aggregateId(event.transactionId() + "REFUND")
                .payload(objectMapper.writeValueAsString(event))
                .build();
        outboxService.saveSuccess(outbox);


    }

    @Transactional(rollbackFor = Exception.class)
    public void handleResultRefund(ResultEvent event) {
        SagaState sagaState = sagaRepository.findByBusinessIdAndSagaType(event.transactionId().toString(),
                SagaState.SagaType.REFUND_SAGA).get();
        if (sagaState.getCurrentStep() != SagaState.SagaStep.REFUND_REQUESTED) {
            log.warn("[SAGA SKIP] Step: {}", sagaState.getCurrentStep());
            return;
        }
        if (event.isSuccess()) {
            updateSaga(sagaState, SagaState.SagaStep.REFUND_COMPLETING, SagaState.SagaStatus.IN_PROGRESS);
            log.info("[SAGA COMPLETED] REFUND: {}", event.transactionId());

            Outbox outbox = Outbox.builder()
                    .aggregateType("refund-result-processing-topic")
                    .type("refundCompleting")
                    .aggregateId(event.transactionId() + "REFUND")
                    .payload(objectMapper.writeValueAsString(event))
                    .build();
            outboxService.saveSuccess(outbox);

        } else {
            updateSaga(sagaState, SagaState.SagaStep.REFUND_CANCELLING, SagaState.SagaStatus.FAILED);
            Outbox outbox = Outbox.builder()
                    .aggregateType("refund-result-processing-topic")
                    .type("refundCanceling")
                    .aggregateId(event.transactionId() + "REFUND")
                    .payload(objectMapper.writeValueAsString(event))
                    .build();
            outboxService.saveSuccess(outbox);

        }
    }


    private void updateSaga(SagaState saga, SagaState.SagaStep step, SagaState.SagaStatus status) {
        saga.setCurrentStep(step);
        saga.setStatus(status);
        saga.setLastUpdatedAt(LocalDateTime.now());
        sagaRepository.save(saga);
    }


}
