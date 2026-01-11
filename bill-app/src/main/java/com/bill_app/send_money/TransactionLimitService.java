// src/main/java/com/bill_app/send_money/TransactionLimitService.java
package com.bill_app.send_money;

import com.bill_app.user.User;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class TransactionLimitService {
    private static final BigDecimal DAILY_LIMIT = new BigDecimal("5000");
    private static final BigDecimal MONTHLY_LIMIT = new BigDecimal("20000");
    private static final BigDecimal MAX_SINGLE_TRANSACTION = new BigDecimal("2500");

    private final TransactionRepository transactionRepository;

    public TransactionLimitService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public void validateTransactionLimits(User user, BigDecimal amount) {
        // Check single transaction limit
        if (amount.compareTo(MAX_SINGLE_TRANSACTION) > 0) {
            throw new RuntimeException("Single transaction cannot exceed " + MAX_SINGLE_TRANSACTION);
        }

        LocalDate today = LocalDate.now();
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);

        // Check daily limit
        BigDecimal dailyTotal = transactionRepository.sumAmountBySenderAndDate(
                user.getUsername(),
                today.atStartOfDay(),
                today.atTime(23, 59, 59)
        );

        if (dailyTotal.add(amount).compareTo(DAILY_LIMIT) > 0) {
            throw new RuntimeException("Daily transaction limit exceeded. Limit: " + DAILY_LIMIT);
        }

        // Check monthly limit
        BigDecimal monthlyTotal = transactionRepository.sumAmountBySenderAndDate(
                user.getUsername(),
                firstDayOfMonth.atStartOfDay(),
                today.atTime(23, 59, 59)
        );

        if (monthlyTotal.add(amount).compareTo(MONTHLY_LIMIT) > 0) {
            throw new RuntimeException("Monthly transaction limit exceeded. Limit: " + MONTHLY_LIMIT);
        }
    }
}