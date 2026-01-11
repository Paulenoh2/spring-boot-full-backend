// src/main/java/com/bill_app/send_money/Transaction.java
package com.bill_app.send_money;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String senderId;
    private String recipientId;
    private BigDecimal amount;
    private BigDecimal fee;
    private BigDecimal exchangeRate;
    private String sourceCurrency;
    private String targetCurrency;
    private String note;
    private String referenceNumber;

    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    // For beneficiary tracking
    private Boolean savedAsBeneficiary = false;
}