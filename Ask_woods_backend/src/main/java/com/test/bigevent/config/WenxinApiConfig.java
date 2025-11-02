package com.test.bigevent.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "wenxin.api")
public class WenxinApiConfig {
    private String appId;
    private String secretKey;
    private String url;
    private String clientId;
} 