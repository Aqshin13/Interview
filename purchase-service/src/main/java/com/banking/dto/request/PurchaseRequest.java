package com.banking.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;



public record PurchaseRequest(
                              BigDecimal amount,
                              Long sender,
                              Long receiver) {
}
