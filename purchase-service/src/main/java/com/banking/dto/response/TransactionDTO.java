package com.banking.dto.response;

import com.banking.entity.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionDTO(
        long transactionId,
        Transaction.TransactionType type,
                             Long senderId,
                             Long receiverId,
                             LocalDateTime createdTime,
                             Transaction.TransactionStatus status,
                             BigDecimal amount) {
}
