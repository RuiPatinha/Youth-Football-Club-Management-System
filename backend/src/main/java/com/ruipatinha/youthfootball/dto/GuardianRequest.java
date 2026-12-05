package com.ruipatinha.youthfootball.dto;

import com.ruipatinha.youthfootball.entity.Relationship;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Links a guardian to a player. If a guardian with this email already exists in the club,
 * that guardian is linked (for example a brother or sister) and the names are ignored.
 */
public record GuardianRequest(
        @NotBlank @Size(max = 80) String firstName,
        @NotBlank @Size(max = 80) String lastName,
        @NotBlank @Email @Size(max = 255) String email,
        @Size(max = 30) String phone,
        @NotNull Relationship relationship) {
}
