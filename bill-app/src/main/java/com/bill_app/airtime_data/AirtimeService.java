package com.bill_app.airtime_data;

import com.bill_app.dto.AirtimeRequest;

import com.bill_app.user.User;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AirtimeService {

    private final AirtimeTransactionRepository transactionRepository;
    private final ReloadlyClient reloadlyClient;

    @Transactional
    public AirtimeTransaction purchaseAirtime(User user, AirtimeRequest request) {
        AirtimeTransaction tx = AirtimeTransaction.builder()
                .provider(request.getProvider())
                .phoneNumber(request.getPhoneNumber())
                .country(request.getCountry())
                .amount(request.getAmount())
                .beneficiarySaved(request.isSaveAsBeneficiary())
                .status("PENDING")
                .user(user)
                .build();

        tx = transactionRepository.save(tx);
        log.info("Created airtime transaction {} for user {}", tx.getId(), user.getEmail());

        try {
            boolean success = reloadlyClient.sendAirtime(
                    request.getPhoneNumber(),
                    request.getProvider(),
                    request.getAmount().doubleValue()
            );

            if (success) {
                tx.setStatus("SUCCESS");
                log.info("Airtime purchase successful for transaction {}", tx.getId());
            } else {
                tx.setStatus("FAILED");
                log.warn("Airtime purchase failed for transaction {}", tx.getId());
            }
        } catch (Exception e) {
            tx.setStatus("FAILED");
            // Use WARN for expected API failures instead of ERROR
            log.warn("Airtime purchase failed for user {}: {}", user.getEmail(), e.getMessage());
            log.debug("Full error details for transaction {}", tx.getId(), e);
        }

        return transactionRepository.save(tx);
    }
}