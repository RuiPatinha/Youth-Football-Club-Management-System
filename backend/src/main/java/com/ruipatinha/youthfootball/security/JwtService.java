package com.ruipatinha.youthfootball.security;

import com.ruipatinha.youthfootball.entity.AppUser;
import com.ruipatinha.youthfootball.entity.Permission;
import com.ruipatinha.youthfootball.entity.Role;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.TreeSet;

/** Creates signed access tokens for logged-in users. */
@Service
public class JwtService {

    /** Claim that holds the user's roles (ROLE_ADMIN, ...) and permissions (TEAM_READ, ...). */
    public static final String AUTHORITIES_CLAIM = "authorities";
    public static final String ROLE_PREFIX = "ROLE_";

    private final JwtEncoder jwtEncoder;
    private final JwtProperties properties;
    private final Clock clock;

    public JwtService(JwtEncoder jwtEncoder, JwtProperties properties, Clock clock) {
        this.jwtEncoder = jwtEncoder;
        this.properties = properties;
        this.clock = clock;
    }

    public AccessToken createToken(AppUser user) {
        Instant now = clock.instant();
        Instant expiresAt = now.plus(properties.expiration());

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.issuer())
                .subject(String.valueOf(user.getId()))
                .issuedAt(now)
                .expiresAt(expiresAt)
                .claim("email", user.getEmail())
                .claim("clubId", user.getClub().getId())
                .claim(AUTHORITIES_CLAIM, authoritiesOf(user))
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new AccessToken(token, expiresAt);
    }

    /** Roles become ROLE_X, permissions keep their own name. Sorted so tokens are predictable. */
    static List<String> authoritiesOf(AppUser user) {
        TreeSet<String> authorities = new TreeSet<>();
        for (Role role : user.getRoles()) {
            authorities.add(ROLE_PREFIX + role.getName());
            for (Permission permission : role.getPermissions()) {
                authorities.add(permission.getName());
            }
        }
        return List.copyOf(authorities);
    }
}
