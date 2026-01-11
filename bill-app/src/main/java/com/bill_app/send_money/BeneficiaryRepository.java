package com.bill_app.send_money;

import com.bill_app.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {

    // Find all beneficiaries for a user
    List<Beneficiary> findByUser(User user);

    // Find only active beneficiaries for a user
    List<Beneficiary> findByUserAndActiveTrue(User user);

    // Find beneficiary by user and recipient ID
    Optional<Beneficiary> findByUserAndRecipientId(User user, String recipientId);

    // Find beneficiaries by type (USER, BANK, MOBILE_WALLET)
    List<Beneficiary> findByUserAndRecipientType(User user, String recipientType);

    // Check if beneficiary already exists for user
    boolean existsByUserAndRecipientId(User user, String recipientId);

    // Find recent beneficiaries (last 5)
    @Query("SELECT b FROM Beneficiary b WHERE b.user = :user ORDER BY b.createdAt DESC")
    List<Beneficiary> findTop5ByUserOrderByCreatedAtDesc(@Param("user") User user);

    // Search beneficiaries by name or ID
    @Query("SELECT b FROM Beneficiary b WHERE b.user = :user AND " +
            "(LOWER(b.recipientName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(b.recipientId) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<Beneficiary> searchByUserAndNameOrId(@Param("user") User user,
                                              @Param("searchTerm") String searchTerm);
}
