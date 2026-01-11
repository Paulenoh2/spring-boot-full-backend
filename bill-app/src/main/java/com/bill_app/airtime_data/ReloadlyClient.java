package com.bill_app.airtime_data;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class ReloadlyClient {

    private final ReloadlyAuthService authService;

    @Value("${reloadly.baseUrl}")
    private String baseUrl;

    public ReloadlyClient(ReloadlyAuthService authService) {
        this.authService = authService;
    }

    public boolean sendAirtime(String phone, String providerCode, double amount) {
        String token = authService.getAccessToken();
        WebClient client = WebClient.builder().baseUrl(baseUrl).build();

        TopupRequest request = new TopupRequest(phone, mapProviderToOperatorId(providerCode), amount);

        try {
            String response = client.post()
                    .uri("/topups")
                    .header("Authorization", "Bearer " + token)
                    .header("Accept", "application/com.reloadly.topups-v1+json")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            System.out.println("Reloadly response: " + response);
            return true;
        } catch (Exception e) {
            System.err.println("Reloadly airtime failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private String mapProviderToOperatorId(String providerCode) {
        switch (providerCode.toUpperCase()) {
            case "VODACOM": return "vodacom";
            case "MTN": return "mtn";
            case "CELLC": return "cellc";
            case "TELKOM": return "telkom";
            default: throw new RuntimeException("Unknown provider code: " + providerCode);
        }
    }

    private static class TopupRequest {
        private String recipientPhone;
        private String operatorId;
        private double amount;

        public TopupRequest(String recipientPhone, String operatorId, double amount) {
            this.recipientPhone = recipientPhone;
            this.operatorId = operatorId;
            this.amount = amount;
        }
    }
}
