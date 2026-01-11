package com.bill_app.send_money;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Scheduled;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ExchangeService {

    private final RestTemplate restTemplate;
    private final ExchangeRateRepository exchangeRateRepository;

    /**
     * Get exchange rate between two currencies with caching
     */
    @Cacheable(value = "exchangeRates", key = "#sourceCurrency + #targetCurrency")
    public BigDecimal getExchangeRate(String sourceCurrency, String targetCurrency) {
        if (sourceCurrency.equals(targetCurrency)) {
            return BigDecimal.ONE;
        }

        // Try to get from database first
        return exchangeRateRepository
                .findTopBySourceCurrencyAndTargetCurrencyOrderByLastUpdatedDesc(sourceCurrency, targetCurrency)
                .map(ExchangeRate::getRate)
                .orElseGet(() -> fetchAndSaveExchangeRate(sourceCurrency, targetCurrency));
    }

    /**
     * Fetch exchange rate from external API and save to database
     */
    private BigDecimal fetchAndSaveExchangeRate(String sourceCurrency, String targetCurrency) {
        try {
            // First try Treasury API
            BigDecimal rate = fetchTreasuryExchangeRate(sourceCurrency, targetCurrency);

            // Save to database for future use
            ExchangeRate exchangeRate = new ExchangeRate();
            exchangeRate.setSourceCurrency(sourceCurrency);
            exchangeRate.setTargetCurrency(targetCurrency);
            exchangeRate.setRate(rate);
            exchangeRate.setLastUpdated(LocalDateTime.now());
            exchangeRate.setDataSource("TREASURY_API");

            exchangeRateRepository.save(exchangeRate);
            return rate;
        } catch (Exception e) {
            // Log error and fall back to default rates
            System.err.println("Failed to fetch exchange rate: " + e.getMessage());
            return getFallbackExchangeRate(sourceCurrency, targetCurrency);
        }
    }

    /**
     * Fetch exchange rate from U.S. Treasury API
     */
    private BigDecimal fetchTreasuryExchangeRate(String sourceCurrency, String targetCurrency) {
        try {
            // Treasury API provides rates relative to USD
            String apiUrl = "https://api.fiscaldata.treasury.gov/services/api/fiscal_service/" +
                    "v1/accounting/od/rates_of_exchange" +
                    "?fields=country_currency_desc,exchange_rate,record_date" +
                    "&filter=record_date:gte:" + LocalDate.now().minusMonths(3).toString() +
                    "&sort=-record_date&page[size]=100";

            Map<String, Object> response = restTemplate.getForObject(apiUrl, Map.class);

            return extractRateFromTreasuryResponse(response, sourceCurrency, targetCurrency);
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch from Treasury API", e);
        }
    }

    /**
     * Extract rate from Treasury API response
     */
    private BigDecimal extractRateFromTreasuryResponse(Map<String, Object> response,
                                                       String sourceCurrency, String targetCurrency) {
        try {
            if (response != null && response.containsKey("data")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> data = (List<Map<String, Object>>) response.get("data");

                // For Treasury API, we need to find the specific currency pair
                // Treasury rates are against USD, so we need to handle conversions
                if ("USD".equals(sourceCurrency)) {
                    // Find the target currency in Treasury data
                    String treasuryCurrencyName = convertCurrencyCodeToTreasuryFormat(targetCurrency);

                    for (Map<String, Object> item : data) {
                        String currencyDesc = (String) item.get("country_currency_desc");
                        if (currencyDesc != null && currencyDesc.contains(treasuryCurrencyName)) {
                            String rateStr = (String) item.get("exchange_rate");
                            if (rateStr != null) {
                                return new BigDecimal(rateStr);
                            }
                        }
                    }
                } else if ("USD".equals(targetCurrency)) {
                    // Find the source currency in Treasury data and get inverse rate
                    String treasuryCurrencyName = convertCurrencyCodeToTreasuryFormat(sourceCurrency);

                    for (Map<String, Object> item : data) {
                        String currencyDesc = (String) item.get("country_currency_desc");
                        if (currencyDesc != null && currencyDesc.contains(treasuryCurrencyName)) {
                            String rateStr = (String) item.get("exchange_rate");
                            if (rateStr != null) {
                                // Return inverse rate (1/USD rate)
                                BigDecimal usdRate = new BigDecimal(rateStr);
                                return BigDecimal.ONE.divide(usdRate, 6, RoundingMode.HALF_UP);
                            }
                        }
                    }
                } else {
                    // Convert between two non-USD currencies using USD as intermediary
                    BigDecimal sourceToUsd = extractRateFromTreasuryResponse(response, sourceCurrency, "USD");
                    BigDecimal usdToTarget = extractRateFromTreasuryResponse(response, "USD", targetCurrency);
                    return sourceToUsd.multiply(usdToTarget);
                }
            }
        } catch (Exception e) {
            System.err.println("Error extracting rate from Treasury response: " + e.getMessage());
        }

        throw new RuntimeException("Exchange rate not found in Treasury response for " +
                sourceCurrency + " to " + targetCurrency);
    }

    /**
     * Helper method to convert ISO currency codes to Treasury format
     */
    private String convertCurrencyCodeToTreasuryFormat(String currencyCode) {
        Map<String, String> currencyMapping = new HashMap<>();
        currencyMapping.put("ZAR", "South Africa-Rand");
        currencyMapping.put("EUR", "Euro");
        currencyMapping.put("GBP", "United Kingdom-Pound");
        currencyMapping.put("CAD", "Canada-Dollar");
        currencyMapping.put("AUD", "Australia-Dollar");
        currencyMapping.put("JPY", "Japan-Yen");
        currencyMapping.put("CNY", "China-Yuan");
        currencyMapping.put("INR", "India-Rupee");
        currencyMapping.put("CHF", "Switzerland-Franc");
        currencyMapping.put("MXN", "Mexico-Peso");
        currencyMapping.put("BRL", "Brazil-Real");
        // Add more mappings as needed

        return currencyMapping.getOrDefault(currencyCode, currencyCode);
    }

    /**
     * Provide fallback exchange rates for major currencies
     */
    private BigDecimal getFallbackExchangeRate(String sourceCurrency, String targetCurrency) {
        Map<String, BigDecimal> zarRates = new HashMap<>();
        zarRates.put("USD", new BigDecimal("0.054"));
        zarRates.put("EUR", new BigDecimal("0.049"));
        zarRates.put("GBP", new BigDecimal("0.042"));
        zarRates.put("ZAR", BigDecimal.ONE);

        Map<String, BigDecimal> usdRates = new HashMap<>();
        usdRates.put("ZAR", new BigDecimal("18.50"));
        usdRates.put("EUR", new BigDecimal("0.91"));
        usdRates.put("GBP", new BigDecimal("0.78"));
        usdRates.put("USD", BigDecimal.ONE);

        Map<String, BigDecimal> eurRates = new HashMap<>();
        eurRates.put("USD", new BigDecimal("1.10"));
        eurRates.put("ZAR", new BigDecimal("20.41"));
        eurRates.put("GBP", new BigDecimal("0.86"));
        eurRates.put("EUR", BigDecimal.ONE);

        Map<String, Map<String, BigDecimal>> rates = new HashMap<>();
        rates.put("ZAR", zarRates);
        rates.put("USD", usdRates);
        rates.put("EUR", eurRates);

        if (rates.containsKey(sourceCurrency) && rates.get(sourceCurrency).containsKey(targetCurrency)) {
            return rates.get(sourceCurrency).get(targetCurrency);
        }

        // Try reverse rate
        if (rates.containsKey(targetCurrency) && rates.get(targetCurrency).containsKey(sourceCurrency)) {
            BigDecimal reverseRate = rates.get(targetCurrency).get(sourceCurrency);
            return BigDecimal.ONE.divide(reverseRate, 6, RoundingMode.HALF_UP);
        }

        throw new RuntimeException("Exchange rate not available for " + sourceCurrency + " to " + targetCurrency);
    }

    /**
     * Convert amount between currencies
     */
    public BigDecimal convertAmount(BigDecimal amount, String sourceCurrency, String targetCurrency) {
        BigDecimal rate = getExchangeRate(sourceCurrency, targetCurrency);
        return amount.multiply(rate);
    }

    /**
     * Clear cache every hour to get fresh rates
     */
    @Scheduled(fixedRate = 3600000) // 1 hour
    @CacheEvict(value = "exchangeRates", allEntries = true)
    public void clearExchangeRateCache() {
        // Cache cleared automatically by annotation
    }
}