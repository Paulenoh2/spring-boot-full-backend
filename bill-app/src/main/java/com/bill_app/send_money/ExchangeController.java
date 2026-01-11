// src/main/java/com/bill_app/controllers/ExchangeController.java
package com.bill_app.send_money;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/exchange")
@RequiredArgsConstructor
public class ExchangeController {
    private final ExchangeService exchangeService;

    @GetMapping("/rate")
    public ExchangeRateResponse getExchangeRate(
            @RequestParam String from,
            @RequestParam String to) {
        BigDecimal rate = exchangeService.getExchangeRate(from, to);
        return new ExchangeRateResponse(from, to, rate);
    }

    @GetMapping("/convert")
    public ConvertResponse convertAmount(
            @RequestParam BigDecimal amount,
            @RequestParam String from,
            @RequestParam String to) {
        BigDecimal result = exchangeService.convertAmount(amount, from, to);
        return new ConvertResponse(amount, from, to, result);
    }

    // DTO classes
    @Data
    @AllArgsConstructor
    static class ExchangeRateResponse {
        private String sourceCurrency;
        private String targetCurrency;
        private BigDecimal rate;
    }

    @Data
    @AllArgsConstructor
    static class ConvertResponse {
        private BigDecimal originalAmount;
        private String sourceCurrency;
        private String targetCurrency;
        private BigDecimal convertedAmount;
    }
}