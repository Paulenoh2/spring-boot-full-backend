// src/main/java/com/bill_app/controllers/BeneficiaryController.java
package com.bill_app.send_money;

import com.bill_app.send_money.Beneficiary;

import com.bill_app.user.User;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    @GetMapping
    public ResponseEntity<List<Beneficiary>> getBeneficiaries(@AuthenticationPrincipal User user) {
        List<Beneficiary> beneficiaries = beneficiaryService.getUserBeneficiaries(user);
        return ResponseEntity.ok(beneficiaries);
    }

    @GetMapping("/recent")
    public ResponseEntity<List<Beneficiary>> getRecentBeneficiaries(@AuthenticationPrincipal User user) {
        List<Beneficiary> beneficiaries = beneficiaryService.getRecentBeneficiaries(user);
        return ResponseEntity.ok(beneficiaries);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Beneficiary>> searchBeneficiaries(
            @AuthenticationPrincipal User user,
            @RequestParam String q) {
        List<Beneficiary> beneficiaries = beneficiaryService.searchBeneficiaries(user, q);
        return ResponseEntity.ok(beneficiaries);
    }

    @PostMapping
    public ResponseEntity<Beneficiary> addBeneficiary(
            @AuthenticationPrincipal User user,
            @RequestBody AddBeneficiaryRequest request) {

        Beneficiary beneficiary = beneficiaryService.addBeneficiary(
                user,
                request.getRecipientId(),
                request.getRecipientName(),
                request.getRecipientType(),
                request.getPhoneNumber(),
                request.getEmail()
        );

        return ResponseEntity.ok(beneficiary);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Beneficiary> updateBeneficiary(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestBody UpdateBeneficiaryRequest request) {

        Beneficiary beneficiary = beneficiaryService.updateBeneficiary(
                id,
                user,
                request.getRecipientName(),
                request.getPhoneNumber(),
                request.getEmail()
        );

        return ResponseEntity.ok(beneficiary);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBeneficiary(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {

        beneficiaryService.deleteBeneficiary(id, user);
        return ResponseEntity.ok().build();
    }

    // DTO classes
    @Data
    static class AddBeneficiaryRequest {
        private String recipientId;
        private String recipientName;
        private String recipientType = "USER";
        private String phoneNumber;
        private String email;
        private String bankName;
        private String accountNumber;
        private String country;
    }

    @Data
    static class UpdateBeneficiaryRequest {
        private String recipientName;
        private String phoneNumber;
        private String email;
        private String bankName;
        private String accountNumber;
        private String country;
    }
}