package com.nishant.ticketing_backend.catalog.config;

import com.workos.WorkOS;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class WorkOSConfig {

    @Value("${workos.api-key}")
    private String apiKey;

    @Value("${workos.client-id}")
    private String clientId;

    @Value("${workos.redirect-uri}")
    private String redirectUri;

    @Bean
    public WorkOS workOS() {
        return new WorkOS(apiKey);
    }
}
