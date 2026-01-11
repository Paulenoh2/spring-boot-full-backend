package com.bill_app.controllers;

import com.bill_app.airtime_data.AirtimeService;
import com.bill_app.airtime_data.AirtimeTransaction;
import com.bill_app.airtime_data.DataService;
import com.bill_app.airtime_data.DataTransaction;
import com.bill_app.dto.*;

import com.bill_app.send_money.TransactionService;
import com.bill_app.user.User;
import com.bill_app.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServicesController {

    private final AirtimeService airtimeService;
    private final DataService dataService;
    private final UserRepository userRepository;

    private final TransactionService transactionService;

    @PostMapping("/airtime")
    public ResponseEntity<?> purchaseAirtime(@RequestBody AirtimeRequest request,
                                             @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        AirtimeTransaction txn = airtimeService.purchaseAirtime(user, request);
        return ResponseEntity.ok(txn);
    }

    @PostMapping("/data")
    public ResponseEntity<DataTransactionResponse> purchaseData(
            @AuthenticationPrincipal User user,
            @RequestBody DataRequest request
    ) {
        DataTransaction tx = dataService.purchaseData(user, request);

        DataTransactionResponse response = new DataTransactionResponse();
        response.setId(tx.getId());
        response.setPhoneNumber(tx.getPhoneNumber());
        response.setProvider(tx.getProvider());
        response.setCountry(tx.getCountry());
        response.setAmount(tx.getAmount());
        response.setStatus(tx.getStatus());
        response.setBeneficiarySaved(tx.isBeneficiarySaved());
        response.setCreatedAt(tx.getCreatedAt());
        response.setUsername(tx.getUser().getUsername());

        return ResponseEntity.ok(response);
    }

}
