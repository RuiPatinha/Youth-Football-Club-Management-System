package com.ruipatinha.youthfootball.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * JWT settings from application.yml (app.security.jwt.*).
 *
 * @param secret     Base64-encoded HMAC key, at least 256 bits. Comes from the JWT_SECRET
 *                   environment variable outside development.
 * @param issuer     Value of the "iss" claim. Tokens from any other issuer are rejected.
 * @param expiration How long an access token stays valid.
 */
@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties(String secret, String issuer, Duration expiration) {
}
