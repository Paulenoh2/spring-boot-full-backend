package com.bill_app.airtime_data;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "reloadly")
public class ReloadlyConfig {
    private String clientId;
    private String clientSecret;
    private String baseUrl;
    private String authUrl;
}
