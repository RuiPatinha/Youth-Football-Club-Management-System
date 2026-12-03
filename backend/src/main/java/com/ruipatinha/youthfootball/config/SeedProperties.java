package com.ruipatinha.youthfootball.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Demo data settings (app.seed.*), used only by DevDataSeeder in the dev profile. */
@ConfigurationProperties(prefix = "app.seed")
public record SeedProperties(boolean enabled, String clubName, String adminEmail, String adminPassword) {
}
