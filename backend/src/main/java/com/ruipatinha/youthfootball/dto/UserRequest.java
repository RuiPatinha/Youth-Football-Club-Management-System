package com.ruipatinha.youthfootball.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * A new staff account. The admin chooses the first password and gives it to the person.
 * BCrypt only uses the first 72 bytes of a password, hence the maximum.
 */
public record UserRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 80) String firstName,
        @NotBlank @Size(max = 80) String lastName,
        @NotBlank @Size(min = 12, max = 72) String password,
        @NotBlank String role) {

    @Override
    public String toString() {
        return "UserRequest[email=" + email + ", firstName=" + firstName + ", lastName=" + lastName
                + ", password=****, role=" + role + "]";
    }
}
