package com.bill_app.airtime_data;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AirtimeTransactionRepository extends JpaRepository<AirtimeTransaction, Long> {
}
