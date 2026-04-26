package com.banking.dto.event;

import java.math.BigDecimal;

public record ResultEvent(Long transactionId,
                          Long senderId,
                          Long receiverId,
                          BigDecimal amount,
                          boolean isSuccess) {
}
