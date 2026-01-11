package com.bill_app.soccer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface SoccerPredictionRepository extends JpaRepository<SoccerPrediction, Long> {
    List<SoccerPrediction> findByUserUserId(Long userId);
}
