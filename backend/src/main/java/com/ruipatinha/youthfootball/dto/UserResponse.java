package com.ruipatinha.youthfootball.dto;

import com.ruipatinha.youthfootball.entity.AppUser;
import com.ruipatinha.youthfootball.entity.Role;

import java.util.List;

/** A user account as admins see it. Never includes the password hash. */
public record UserResponse(Long id, String email, String firstName, String lastName, boolean enabled, List<String> roles) {

    public static UserResponse from(AppUser user) {
        List<String> roles = user.getRoles().stream().map(Role::getName).sorted().toList();
        return new UserResponse(user.getId(), user.getEmail(), user.getFirstName(), user.getLastName(),
                user.isEnabled(), roles);
    }
}
