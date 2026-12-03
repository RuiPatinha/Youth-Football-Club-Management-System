package com.ruipatinha.youthfootball.dto;

import java.time.Instant;

/** Returned after a successful login. Send accessToken as "Authorization: Bearer &lt;token&gt;". */
public record LoginResponse(String accessToken, String tokenType, Instant expiresAt) {

    public static LoginResponse bearer(String accessToken, Instant expiresAt) {
        return new LoginResponse(accessToken, "Bearer", expiresAt);
    }
}
