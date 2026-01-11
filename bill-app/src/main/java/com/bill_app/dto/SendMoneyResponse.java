// src/main/java/com/bill_app/dto/SendMoneyResponse.java
package com.bill_app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class SendMoneyResponse {
    private String message;
    private BigDecimal newBalance;
    private BigDecimal fee;
    private String referenceNumber;
}