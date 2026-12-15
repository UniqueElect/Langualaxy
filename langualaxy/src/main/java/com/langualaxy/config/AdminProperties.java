package com.langualaxy.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "langualaxy.admin")
public record AdminProperties(String username, String email, String password) {
}
