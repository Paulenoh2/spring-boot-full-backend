package com.bill_app.send_money;

import com.bill_app.user.User;
import com.bill_app.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final UserRepository userRepository;

    /**
     * Get all active beneficiaries for a user
     */
    public List<Beneficiary> getUserBeneficiaries(User user) {
        return beneficiaryRepository.findByUserAndActiveTrue(user);
    }

    /**
     * Get recent beneficiaries (last 5)
     */
    public List<Beneficiary> getRecentBeneficiaries(User user) {
        return beneficiaryRepository.findTop5ByUserOrderByCreatedAtDesc(user);
    }

    /**
     * Search beneficiaries by name or ID
     */
    public List<Beneficiary> searchBeneficiaries(User user, String searchTerm) {
        return beneficiaryRepository.searchByUserAndNameOrId(user, searchTerm);
    }

    /**
     * Add a new beneficiary
     */
    @Transactional
    public Beneficiary addBeneficiary(User user, String recipientId, String recipientName,
                                      String recipientType, String phoneNumber, String email) {

        // Check if beneficiary already exists
        if (beneficiaryRepository.existsByUserAndRecipientId(user, recipientId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Beneficiary already exists");
        }

        // Verify recipient exists (for USER type)
        if ("USER".equals(recipientType)) {
            Optional<User> recipient = userRepository.findByUsername(recipientId)
                    .or(() -> userRepository.findByEmail(recipientId))
                    .or(() -> userRepository.findByPhoneNumber(recipientId));

            if (recipient.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipient user not found");
            }

            // Use recipient's actual name if not provided
            if (recipientName == null || recipientName.trim().isEmpty()) {
                recipientName = recipient.get().getFullName();
            }
        }

        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setUser(user);
        beneficiary.setRecipientId(recipientId);
        beneficiary.setRecipientName(recipientName);
        beneficiary.setRecipientType(recipientType);
        beneficiary.setPhoneNumber(phoneNumber);
        beneficiary.setEmail(email);
        beneficiary.setCreatedAt(LocalDateTime.now());
        beneficiary.setActive(true);

        return beneficiaryRepository.save(beneficiary);
    }

    /**
     * Update beneficiary information
     */
    @Transactional
    public Beneficiary updateBeneficiary(Long beneficiaryId, User user,
                                         String recipientName, String phoneNumber, String email) {

        Beneficiary beneficiary = beneficiaryRepository.findById(beneficiaryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Beneficiary not found"));

        // Verify user owns this beneficiary
        if (!beneficiary.getUser().getUserId().equals(user.getUserId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to update this beneficiary");
        }

        if (recipientName != null) {
            beneficiary.setRecipientName(recipientName);
        }
        if (phoneNumber != null) {
            beneficiary.setPhoneNumber(phoneNumber);
        }
        if (email != null) {
            beneficiary.setEmail(email);
        }

        return beneficiaryRepository.save(beneficiary);
    }

    /**
     * Soft delete beneficiary (set inactive)
     */
    @Transactional
    public void deleteBeneficiary(Long beneficiaryId, User user) {
        Beneficiary beneficiary = beneficiaryRepository.findById(beneficiaryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Beneficiary not found"));

        if (!beneficiary.getUser().getUserId().equals(user.getUserId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to delete this beneficiary");
        }

        beneficiary.setActive(false);
        beneficiaryRepository.save(beneficiary);
    }

    /**
     * Check if recipient is a saved beneficiary
     */
    public boolean isBeneficiary(User user, String recipientId) {
        return beneficiaryRepository.findByUserAndRecipientId(user, recipientId)
                .map(Beneficiary::isActive)
                .orElse(false);
    }
}
