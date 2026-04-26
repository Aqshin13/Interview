package com.banking.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class SagaState {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    private String businessId;

    @Enumerated(EnumType.STRING)
    private SagaStep currentStep;

    @Enumerated(EnumType.STRING)
    private SagaStatus status;

    @Enumerated(EnumType.STRING)
    private SagaType sagaType;

    private String payload;

    private int retryCount;
    private LocalDateTime lastUpdatedAt;

    public enum SagaType {
        TOPUP_SAGA,
        REFUND_SAGA,
        PURCHASE_SAGA
    }

    public enum SagaStep {
        TOPUP_REQUESTED,
        TOPUP_COMPLETED,
        TOPUP_COMPLETING,
        TOPUP_CANCELLING,
        TOPUP_CANCELLED,


        REFUND_REQUESTED,
        REFUND_COMPLETED,
        REFUND_CANCELLING,
        REFUND_CANCELLED,
        REFUND_COMPLETING,

        PURCHASE_REQUESTED,
        PURCHASE_COMPLETED,
        PURCHASE_CANCELLED,
        PURCHASE_CANCELLING,
        PURCHASE_COMPLETING,
        COMPLETED



    }

    public enum SagaStatus {
        STARTED,
        IN_PROGRESS,
        COMPLETED,
        FAILED
    }

}
