package com.banking.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;



@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(
        name = "Customer Save Request",
        description = "Schema to save Customer"
)
public class CustomerSaveRequest {

    @Schema(
            description = "Customer name", example = "Sophia"
    )
    @NotBlank(message = "Bos ola bilmez")
    private String name;
    @Schema(
            description = "Customer surname", example = "Quliyeva"
    )
    @NotBlank(message = "Bos ola bilmez")
    private String surname;
    @NotNull(message = "Bos ola bilmez")
    @Schema(
            description = "Customer birthdate", example = "1999-02-17"
    )
    private LocalDate birthDate;
    @Schema(
            description = "Customer birthdate", example = "+994519999999"
    )
    @Pattern(
            regexp = "^\\+994(50|51|55|70|77|99)\\d{7}$",
            message = "Azərbaycan mobil nömrəsi +994 ilə başlamalı və 050, 051, 055, 070, 077 və ya 099 ilə davam etməlidir (məs: +994501234567)"
    )
    @NotBlank(message = "Bos ola bilmez")
    private String gsmNumber;

}
