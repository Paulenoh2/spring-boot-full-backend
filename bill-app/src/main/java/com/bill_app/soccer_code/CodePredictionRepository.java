package com.bill_app.soccer_code;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CodePredictionRepository extends JpaRepository<CodePrediction, Long> {

    // Use @Query to avoid naming convention issues
    @Query("SELECT c FROM CodePrediction c WHERE c.user.userId = :userId ORDER BY c.dateCreated DESC")
    List<CodePrediction> findByUserId(@Param("userId") Long userId);
}