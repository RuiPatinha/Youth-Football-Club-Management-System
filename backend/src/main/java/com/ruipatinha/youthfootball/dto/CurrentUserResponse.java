package com.ruipatinha.youthfootball.dto;

import java.util.List;

/** The logged-in user, as shown to the frontend. Never includes the password hash. */
public record CurrentUserResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        Long clubId,
        List<String> roles,
        List<String> permissions) {
}
