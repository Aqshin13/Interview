package com.banking.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record TopupRequest(
        @Schema(
                description = "Transfer amount", example = "20"
        )
        @PositiveOrZero(message = "menfi ola bilmez")
        @NotNull(message = "Bos ola bilmez")
        BigDecimal amount,
        @NotNull(message = "Bos ola bilmez")
        @Schema(
                description = "Receiver ID", example = "2"
        )
        Long receiver

) {
}
