package com.bill_app.professionals;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProfessionalRepository extends JpaRepository<Professional, Long> {

    List<Professional> findByUserUserId(Long userId);

    List<Professional> findByProfessionTypeAndLocationContainingIgnoreCaseAndNameContainingIgnoreCase(
            String professionType, String location, String name
    );

    List<Professional> findByLocationContainingIgnoreCaseAndNameContainingIgnoreCase(
            String location, String name
    );
}
