package com.example.backend.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app")
@Data
public class AppProperties {
    private String frontendUrl;
    private Verification verification = new Verification();

    @Data
    public static class Verification {
        private long expiredMinutes;
    }
}
