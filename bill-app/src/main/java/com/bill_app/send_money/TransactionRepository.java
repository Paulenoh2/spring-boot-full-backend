// src/main/java/com/bill_app/send_money/TransactionRepository.java
package com.bill_app.send_money;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findBySenderId(String senderId);
    List<Transaction> findByRecipientId(String recipientId);

    List<Transaction> findBySenderIdAndCreatedAtBetween(
            String senderId,
            LocalDateTime start,
            LocalDateTime end
    );

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.senderId = :senderId AND t.createdAt BETWEEN :start AND :end")
    BigDecimal sumAmountBySenderAndDate(
            @Param("senderId") String senderId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    List<Transaction> findByReferenceNumber(String referenceNumber);
}