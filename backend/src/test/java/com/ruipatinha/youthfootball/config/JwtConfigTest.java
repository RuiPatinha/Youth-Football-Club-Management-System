package com.ruipatinha.youthfootball.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ruipatinha.youthfootball.security.JwtProperties;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Base64;

/** The app must refuse to start without a strong JWT secret (fail closed). */
class JwtConfigTest {

    private final JwtConfig config = new JwtConfig();

    private static JwtProperties withSecret(String secret) {
        return new JwtProperties(secret, "test-issuer", Duration.ofHours(1));
    }

    @Test
    void missingSecretStopsStartup() {
        assertThatThrownBy(() -> config.jwtSecretKey(withSecret("")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JWT_SECRET");
        assertThatThrownBy(() -> config.jwtSecretKey(withSecret(null)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void secretShorterThan256BitsStopsStartup() {
        String shortSecret = Base64.getEncoder().encodeToString(new byte[16]);

        assertThatThrownBy(() -> config.jwtSecretKey(withSecret(shortSecret)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("256 bits");
    }

    @Test
    void strongSecretIsAccepted() {
        String strongSecret = Base64.getEncoder().encodeToString(new byte[32]);

        assertThat(config.jwtSecretKey(withSecret(strongSecret)).getAlgorithm()).isEqualTo("HmacSHA256");
    }
}
