package com.banking.client.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Transaction {
    private Long transactionId;
    private LocalDateTime createdTime;
    private TransactionType type;
    private BigDecimal amount;
    private Long senderId;
    private Long receiverId;
    private TransactionStatus status;

    public enum TransactionType {
        TOP_UP ,PURCHASE, REFUND
    }

    public enum TransactionStatus {
        FAILED, SUCCESS, PROCESSING
    }
}
