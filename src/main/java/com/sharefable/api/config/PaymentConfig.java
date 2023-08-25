package com.sharefable.api.config;

import com.chargebee.Environment;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "com.sharefable.payment")
@NoArgsConstructor
@AllArgsConstructor
@Data
@Slf4j
public class PaymentConfig {
    private String cbSiteName;

    private String cbApiKey;

    @PostConstruct
    public void configure() {
        Environment.configure(cbSiteName, cbApiKey);
    }
}
