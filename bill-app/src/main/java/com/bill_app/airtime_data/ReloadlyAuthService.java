package com.bill_app.airtime_data;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class ReloadlyAuthService {

    @Value("${reloadly.clientId}")
    private String clientId;

    @Value("${reloadly.clientSecret}")
    private String clientSecret;

    @Value("${reloadly.authUrl}")
    private String authUrl;

    private String token;
    private Instant tokenExpiry;

    public String getAccessToken() {
        // Return cached token if still valid (with 1-minute buffer)
        if (token != null && Instant.now().isBefore(tokenExpiry)) {
            log.debug("Using cached Reloadly access token");
            return token;
        }

        WebClient client = WebClient.builder().build();

        try {
            Map<String, String> formData = new HashMap<>();
            formData.put("client_id", clientId);
            formData.put("client_secret", clientSecret);
            formData.put("grant_type", "client_credentials");
            formData.put("scope", "topups");

            log.info("Requesting new access token from Reloadly auth service");

            Mono<TokenResponse> response = client.post()
                    .uri(authUrl + "/connect/token")
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .bodyValue(buildFormData(formData))
                    .retrieve()
                    .bodyToMono(TokenResponse.class);

            TokenResponse tokenResponse = response.block();

            if (tokenResponse == null) {
                log.warn("Reloadly token response is null - authentication may have failed");
                throw new RuntimeException("Reloadly token response is null");
            }

            token = tokenResponse.getAccess_token();
            tokenExpiry = Instant.now().plusSeconds(tokenResponse.getExpires_in() - 60); // 1 min buffer

            log.info("Successfully obtained Reloadly access token, expires in {} seconds", tokenResponse.getExpires_in());
            return token;

        } catch (WebClientResponseException e) {
            // Use WARN instead of ERROR for expected authentication failures
            if (e.getStatusCode().is4xxClientError()) {
                log.warn("Reloadly authentication failed ({}): Please check your credentials and auth URL configuration", e.getStatusCode());
                log.debug("Auth URL: {}, Client ID: {}", authUrl, clientId);
            } else if (e.getStatusCode().is5xxServerError()) {
                log.warn("Reloadly auth server error ({}): This may be temporary", e.getStatusCode());
            } else {
                log.warn("Reloadly auth HTTP error ({}): {}", e.getStatusCode(), e.getResponseBodyAsString());
            }
            throw new RuntimeException("Failed to get Reloadly token: " + e.getStatusCode(), e);
        } catch (Exception e) {
            // Use WARN for network/connection issues that might be temporary
            log.warn("Reloadly auth connection issue: {}", e.getMessage());
            log.debug("Full auth error details for debugging", e);
            throw new RuntimeException("Failed to get Reloadly token: " + e.getMessage(), e);
        }
    }

    private String buildFormData(Map<String, String> formData) {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, String> entry : formData.entrySet()) {
            if (builder.length() > 0) {
                builder.append("&");
            }
            builder.append(entry.getKey())
                    .append("=")
                    .append(java.net.URLEncoder.encode(entry.getValue(), java.nio.charset.StandardCharsets.UTF_8));
        }
        return builder.toString();
    }

    /**
     * Clear the cached token to force a new token request on next call
     * Useful for testing or when credentials change
     */
    public void clearCachedToken() {
        token = null;
        tokenExpiry = null;
        log.debug("Cleared cached Reloadly token");
    }

    /**
     * Check if the current token is valid (not expired)
     */
    public boolean isTokenValid() {
        return token != null && Instant.now().isBefore(tokenExpiry);
    }

    private static class TokenResponse {
        private String access_token;
        private int expires_in;
        private String scope;
        private String token_type;

        public String getAccess_token() { return access_token; }
        public int getExpires_in() { return expires_in; }
        public String getScope() { return scope; }
        public String getToken_type() { return token_type; }

        @Override
        public String toString() {
            return "TokenResponse{access_token='***', expires_in=" + expires_in +
                    ", scope='" + scope + "', token_type='" + token_type + "'}";
        }
    }
}