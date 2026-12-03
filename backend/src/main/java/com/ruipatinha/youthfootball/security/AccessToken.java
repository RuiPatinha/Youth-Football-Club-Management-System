package com.ruipatinha.youthfootball.security;

import java.time.Instant;

/** A signed JWT and the moment it expires. */
public record AccessToken(String value, Instant expiresAt) {
}
