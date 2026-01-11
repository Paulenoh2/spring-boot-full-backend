package com.bill_app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataTransactionResponse {
    private Long id;
    private String phoneNumber;
    private String provider;
    private String country;
    private BigDecimal amount;
    private String status;
    private boolean beneficiarySaved;
    private LocalDateTime createdAt;
    private String username; // from User entity
}
