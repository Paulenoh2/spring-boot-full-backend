// src/main/java/com/bill_app/send_money/ExchangeRate.java
package com.bill_app.send_money;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
public class ExchangeRate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sourceCurrency;
    private String targetCurrency;
    private BigDecimal rate;
    private LocalDateTime lastUpdated;
    private String dataSource;
}