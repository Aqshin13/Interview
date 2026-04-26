package com.banking.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

@Schema(
        name = "Customer Save Request",
        description = "Schema to save Customer"
)
public record TransferRequest(@PositiveOrZero(message = "menfi ola bilmez")
                              @NotNull(message = "Bos ola bilmez")
                              @Schema(
                                      description = "Purchase amount", example = "20"
                              )
                              BigDecimal amount,
                              @Schema(
                                      description = "Receiver ID", example = "2"
                              )
                              @NotNull(message = "Bos ola bilmez")
                              Long receiver) {
}
