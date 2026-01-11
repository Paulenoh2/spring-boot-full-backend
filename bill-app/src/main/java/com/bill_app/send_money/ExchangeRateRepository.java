// src/main/java/com/bill_app/exchange/ExchangeRateRepository.java
package com.bill_app.send_money;

import com.bill_app.send_money.ExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {
    Optional<ExchangeRate> findTopBySourceCurrencyAndTargetCurrencyOrderByLastUpdatedDesc(
            String sourceCurrency, String targetCurrency);

    @Query("SELECT er FROM ExchangeRate er WHERE er.sourceCurrency = :sourceCurrency " +
            "AND er.targetCurrency = :targetCurrency AND er.lastUpdated = " +
            "(SELECT MAX(er2.lastUpdated) FROM ExchangeRate er2 WHERE er2.sourceCurrency = :sourceCurrency " +
            "AND er2.targetCurrency = :targetCurrency)")
    Optional<ExchangeRate> findLatestRate(
            @Param("sourceCurrency") String sourceCurrency,
            @Param("targetCurrency") String targetCurrency);
}