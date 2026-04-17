package com.example.demo.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@EnableConfigurationProperties(AppConfig.ScalewayProperties.class)
public class AppConfig {

    @Bean
    public WebClient scalewayWebClient(ScalewayProperties props) {
        return WebClient.builder()
                .baseUrl(props.getBaseUrl())
                .defaultHeader("X-Auth-Token", props.getSecretKey())
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    @Getter
    @Setter
    @ConfigurationProperties(prefix = "scaleway")
    public static class ScalewayProperties {
        private String secretKey;
        private String orgId;
        private String projectId;
        private String region;
        private String baseUrl;

        // extra fields
        private String auditEventsPath;
        private String authEventsPath;
        private String remediationUserPathTemplate;
        private boolean enabled;
    }
}