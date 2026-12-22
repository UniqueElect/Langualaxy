package com.langualaxy.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "langualaxy.jwt")
public record JwtProperties(String secret, Duration expiration, Duration refreshExpiration) {
}
