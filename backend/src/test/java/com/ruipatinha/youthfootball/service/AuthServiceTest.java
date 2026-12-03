package com.ruipatinha.youthfootball.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ruipatinha.youthfootball.dto.LoginRequest;
import com.ruipatinha.youthfootball.dto.LoginResponse;
import com.ruipatinha.youthfootball.entity.AppUser;
import com.ruipatinha.youthfootball.entity.Club;
import com.ruipatinha.youthfootball.exception.InvalidCredentialsException;
import com.ruipatinha.youthfootball.repository.AppUserRepository;
import com.ruipatinha.youthfootball.security.AccessToken;
import com.ruipatinha.youthfootball.security.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String DUMMY_HASH = "dummy-hash";

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        when(passwordEncoder.encode(anyString())).thenReturn(DUMMY_HASH);
        authService = new AuthService(userRepository, passwordEncoder, jwtService);
    }

    private static AppUser user(boolean enabled) {
        AppUser user = new AppUser(new Club("Test Club"), "coach@test.local", "real-hash", "Test", "Coach");
        user.setEnabled(enabled);
        return user;
    }

    @Test
    void loginReturnsTokenWhenPasswordIsCorrect() {
        AppUser user = user(true);
        when(userRepository.findWithRolesByEmail("coach@test.local")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret", "real-hash")).thenReturn(true);
        Instant expiresAt = Instant.parse("2030-01-01T00:00:00Z");
        when(jwtService.createToken(user)).thenReturn(new AccessToken("signed.jwt.token", expiresAt));

        LoginResponse response = authService.login(new LoginRequest("  Coach@Test.local ", "secret"));

        assertThat(response.accessToken()).isEqualTo("signed.jwt.token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.expiresAt()).isEqualTo(expiresAt);
        assertThat(user.getLastLoginAt()).isNotNull();
    }

    @Test
    void loginFailsWhenPasswordIsWrong() {
        when(userRepository.findWithRolesByEmail("coach@test.local")).thenReturn(Optional.of(user(true)));
        when(passwordEncoder.matches("wrong", "real-hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("coach@test.local", "wrong")))
                .isInstanceOf(InvalidCredentialsException.class);
        verify(jwtService, never()).createToken(any());
    }

    @Test
    void loginFailsForUnknownEmailButStillChecksAPassword() {
        when(userRepository.findWithRolesByEmail("nobody@test.local")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("nobody@test.local", "secret")))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid email or password");
        // The dummy hash is checked, so unknown emails take as long as wrong passwords.
        verify(passwordEncoder).matches(eq("secret"), eq(DUMMY_HASH));
    }

    @Test
    void loginFailsWhenAccountIsDisabledEvenWithCorrectPassword() {
        when(userRepository.findWithRolesByEmail("coach@test.local")).thenReturn(Optional.of(user(false)));
        when(passwordEncoder.matches("secret", "real-hash")).thenReturn(true);

        assertThatThrownBy(() -> authService.login(new LoginRequest("coach@test.local", "secret")))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid email or password");
        verify(jwtService, never()).createToken(any());
    }
}
