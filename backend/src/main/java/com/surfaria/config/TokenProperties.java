package com.surfaria.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("surfaria.token")
public record TokenProperties(String segredo,
                              Duration validadeDoAccessToken,
                              Duration validadeDoRefreshToken) {
}
