package com.bill_app.dto;


import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class AirtimeRequest {

    @NotBlank
    private String provider;

    @NotBlank
    private String phoneNumber;

    @NotNull
    @DecimalMin(value = "0.01", inclusive = true)
    private BigDecimal amount; // IMPORTANT: BigDecimal matches entity

    private boolean saveAsBeneficiary;

    private String country; // "ZA"
}
