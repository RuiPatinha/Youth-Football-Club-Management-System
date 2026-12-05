package com.ruipatinha.youthfootball.dto;

import com.ruipatinha.youthfootball.entity.Position;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Used both to create and to update a player. Position and registration number are optional. */
public record PlayerRequest(
        @NotBlank @Size(max = 80) String firstName,
        @NotBlank @Size(max = 80) String lastName,
        @NotNull @Past LocalDate dateOfBirth,
        Position position,
        @Size(max = 30) String registrationNumber) {
}
