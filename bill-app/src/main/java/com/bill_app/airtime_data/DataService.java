package com.bill_app.airtime_data;

import com.bill_app.dto.DataRequest;

import com.bill_app.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataService {

    private final DataTransactionRepository transactionRepository;
    private final ReloadlyClient reloadlyClient;

    @Transactional
    public DataTransaction purchaseData(User user, DataRequest request) {
        log.info("Starting data purchase for phone={} provider={} amount={} country={}",
                request.getPhoneNumber(), request.getProvider(), request.getAmount(), request.getCountry());

        DataTransaction tx = DataTransaction.builder()
                .provider(request.getProvider())
                .phoneNumber(request.getPhoneNumber())
                .country(request.getCountry())
                .amount(request.getAmount())
                .beneficiarySaved(request.isSaveAsBeneficiary())
                .status("PENDING")
                .user(user)
                .build();

        tx = transactionRepository.save(tx);

        try {
            boolean success = reloadlyClient.sendAirtime(
                    request.getPhoneNumber(),
                    request.getProvider(),
                    request.getAmount().doubleValue()
            );
            tx.setStatus(success ? "SUCCESS" : "FAILED");
            log.info("Data purchase result for txId {}: {}", tx.getId(), tx.getStatus());
        } catch (Exception e) {
            tx.setStatus("FAILED");
            log.error("Data purchase failed for txId {}: {}", tx.getId(), e.getMessage(), e);
        }

        return transactionRepository.save(tx);
    }
}
