// src/main/java/com/bill_app/dto/SendMoneyRequest.java
package com.bill_app.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class SendMoneyRequest {
    private String recipientId;
    private String recipientName; // For beneficiary saving
    private BigDecimal amount;
    private String note;
    private String sourceCurrency = "ZAR";
    private String targetCurrency = "ZAR";
    private boolean saveAsBeneficiary = false;
    private String transactionPin; // For security confirmation
}