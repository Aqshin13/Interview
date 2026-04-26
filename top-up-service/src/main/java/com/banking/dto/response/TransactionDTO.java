package com.banking.dto.response;

import com.banking.entity.TransferTransaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionDTO(
        long transactionId,
        TransferTransaction.TransactionType type,
        Long senderId,
        Long receiverId,
        LocalDateTime createTime,
        TransferTransaction.TransactionStatus status,
        BigDecimal amount) {
}
