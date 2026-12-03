package com.ruipatinha.youthfootball.service;

import com.ruipatinha.youthfootball.dto.CurrentUserResponse;
import com.ruipatinha.youthfootball.dto.LoginRequest;
import com.ruipatinha.youthfootball.dto.LoginResponse;
import com.ruipatinha.youthfootball.entity.AppUser;
import com.ruipatinha.youthfootball.entity.Permission;
import com.ruipatinha.youthfootball.entity.Role;
import com.ruipatinha.youthfootball.exception.InvalidCredentialsException;
import com.ruipatinha.youthfootball.exception.ResourceNotFoundException;
import com.ruipatinha.youthfootball.repository.AppUserRepository;
import com.ruipatinha.youthfootball.security.AccessToken;
import com.ruipatinha.youthfootball.security.JwtService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Login and "who am I" logic. */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /**
     * A real BCrypt hash that matches no password. When the email does not exist we still
     * check the password against it, so a failed login takes the same time either way and
     * attackers cannot tell which emails are registered.
     */
    private final String dummyPasswordHash;

    public AuthService(AppUserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.dummyPasswordHash = passwordEncoder.encode("dummy-password-for-timing-protection");
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        String email = AppUser.normalizeEmail(request.email());
        Optional<AppUser> found = userRepository.findWithRolesByEmail(email);

        String hashToCheck = found.map(AppUser::getPasswordHash).orElse(dummyPasswordHash);
        boolean passwordMatches = passwordEncoder.matches(request.password(), hashToCheck);

        if (found.isEmpty() || !passwordMatches || !found.get().isEnabled()) {
            log.info("Failed login attempt");
            throw new InvalidCredentialsException();
        }

        AppUser user = found.get();
        user.recordLogin();
        AccessToken token = jwtService.createToken(user);
        log.info("User {} logged in", user.getId());
        return LoginResponse.bearer(token.value(), token.expiresAt());
    }

    @Transactional(readOnly = true)
    public CurrentUserResponse currentUser(Long userId) {
        AppUser user = userRepository.findWithRolesById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .sorted()
                .toList();
        List<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getName)
                .distinct()
                .sorted()
                .toList();

        return new CurrentUserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getClub().getId(),
                roles,
                permissions);
    }
}
