package com.ruipatinha.youthfootball.security;

import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.Set;

/**
 * The logged-in user as the services need it: who they are, which club they belong to,
 * and what they may do. Built from the access token, so no database call is needed.
 */
public record CurrentUser(Long userId, Long clubId, Set<String> authorities) {

    public static CurrentUser from(Jwt jwt) {
        Number clubId = jwt.getClaim("clubId");
        List<String> authorities = jwt.getClaimAsStringList(JwtService.AUTHORITIES_CLAIM);
        return new CurrentUser(
                Long.valueOf(jwt.getSubject()),
                clubId.longValue(),
                authorities == null ? Set.of() : Set.copyOf(authorities));
    }

    public boolean has(String authority) {
        return authorities.contains(authority);
    }
}
