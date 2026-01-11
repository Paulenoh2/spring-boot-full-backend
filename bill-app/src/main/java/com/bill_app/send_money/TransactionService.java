package com.bill_app.send_money;

import com.bill_app.dto.SendMoneyRequest;
import com.bill_app.dto.SendMoneyResponse;
import com.bill_app.user.User;
import com.bill_app.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final ExchangeRateRepository exchangeRateRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final TransactionLimitService transactionLimitService;

    @Transactional
    public SendMoneyResponse sendMoney(SendMoneyRequest request) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User sender = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sender not found"));

        // Find recipient by username, email, or phone number
        User recipient = findRecipient(request.getRecipientId());

        // Validate transaction limits
        transactionLimitService.validateTransactionLimits(sender, request.getAmount());

        // Calculate fee
        BigDecimal fee = calculateFee(request.getAmount());
        BigDecimal totalAmount = request.getAmount().add(fee);

        // Check if sender has sufficient balance (amount + fee)
        if (sender.getBalance().compareTo(totalAmount) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Insufficient balance. Amount: " + request.getAmount() + ", Fee: " + fee);
        }

        // Apply exchange rate if currencies are different
        BigDecimal amountToTransfer = request.getAmount();
        BigDecimal exchangeRate = BigDecimal.ONE;

        if (request.getSourceCurrency() != null && request.getTargetCurrency() != null &&
                !request.getSourceCurrency().equals(request.getTargetCurrency())) {
            exchangeRate = getExchangeRate(request.getSourceCurrency(), request.getTargetCurrency());
            amountToTransfer = request.getAmount().multiply(exchangeRate);
        }

        // Update balances
        sender.setBalance(sender.getBalance().subtract(totalAmount));
        recipient.setBalance(recipient.getBalance().add(amountToTransfer));

        userRepository.save(sender);
        userRepository.save(recipient);

        // Create transaction record
        Transaction transaction = Transaction.builder()
                .senderId(sender.getUsername())
                .recipientId(recipient.getUsername())
                .amount(request.getAmount())
                .fee(fee)
                .exchangeRate(exchangeRate)
                .sourceCurrency(request.getSourceCurrency() != null ? request.getSourceCurrency() : "ZAR")
                .targetCurrency(request.getTargetCurrency() != null ? request.getTargetCurrency() : "ZAR")
                .note(request.getNote())
                .referenceNumber(generateReferenceNumber())
                .createdAt(LocalDateTime.now())
                .status(TransactionStatus.SUCCESS)
                .savedAsBeneficiary(request.isSaveAsBeneficiary())
                .build();

        transactionRepository.save(transaction);

        // Save as beneficiary if requested
        if (request.isSaveAsBeneficiary()) {
            saveBeneficiary(sender, recipient, request.getRecipientName());
        }

        return new SendMoneyResponse(
                "Transfer successful. Reference: " + transaction.getReferenceNumber(),
                sender.getBalance(),
                fee,
                transaction.getReferenceNumber()
        );
    }

    private User findRecipient(String recipientId) {
        return userRepository.findByUsername(recipientId)
                .or(() -> userRepository.findByEmail(recipientId))
                .or(() -> userRepository.findByPhoneNumber(recipientId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipient not found"));
    }

    private BigDecimal calculateFee(BigDecimal amount) {
        BigDecimal calculatedFee = amount.multiply(new BigDecimal("0.01"));
        BigDecimal minFee = new BigDecimal("5");
        BigDecimal maxFee = new BigDecimal("50");

        if (calculatedFee.compareTo(minFee) < 0) return minFee;
        if (calculatedFee.compareTo(maxFee) > 0) return maxFee;
        return calculatedFee.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal getExchangeRate(String sourceCurrency, String targetCurrency) {
        if (sourceCurrency.equals(targetCurrency)) {
            return BigDecimal.ONE;
        }

        Optional<ExchangeRate> rate = exchangeRateRepository
                .findTopBySourceCurrencyAndTargetCurrencyOrderByLastUpdatedDesc(sourceCurrency, targetCurrency);

        return rate.map(ExchangeRate::getRate)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Exchange rate not available for " + sourceCurrency + " to " + targetCurrency
                ));
    }

    private String generateReferenceNumber() {
        return "REF" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }

    private void saveBeneficiary(User sender, User recipient, String recipientName) {
        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setUser(sender);
        beneficiary.setRecipientId(recipient.getUsername());
        beneficiary.setRecipientName(recipientName != null ? recipientName : recipient.getFullName());
        beneficiary.setRecipientType("USER");
        beneficiary.setCreatedAt(LocalDateTime.now());
        beneficiary.setActive(true);

        beneficiaryRepository.save(beneficiary);
    }

    public List<Transaction> getTransactionHistory(String userId, LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null) {
            return transactionRepository.findBySenderIdAndCreatedAtBetween(
                    userId,
                    startDate.atStartOfDay(),
                    endDate.atTime(23, 59, 59)
            );
        }
        return transactionRepository.findBySenderId(userId);
    }
}
