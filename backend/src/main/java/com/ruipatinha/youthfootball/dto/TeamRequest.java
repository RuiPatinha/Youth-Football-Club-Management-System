package com.ruipatinha.youthfootball.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TeamRequest(
        @NotNull Long seasonId,
        @NotNull Long ageGroupId,
        @NotBlank @Size(max = 60) String name) {
}
