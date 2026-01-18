package com.bill_app.number;

import com.bill_app.number.NumberPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NumberPredictionRepository extends JpaRepository<NumberPrediction, Long> {

    List<NumberPrediction> findByUserUserId(Long userId);
}
