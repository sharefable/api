package com.sharefable.api.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.firehose.FirehoseClient;

@Configuration
@ConfigurationProperties(prefix = "com.sharefable.api.firehose")
@NoArgsConstructor
@AllArgsConstructor
@Data
@Slf4j
public class FirehoseConfig {

    private String name;

    private String region;

    @Bean
    FirehoseClient firehoseClient() {
        return FirehoseClient.builder()
                .region(Region.of(region))
                .build();
    }

}
