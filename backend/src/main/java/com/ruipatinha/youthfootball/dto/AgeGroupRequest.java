package com.ruipatinha.youthfootball.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AgeGroupRequest(
        @NotBlank @Size(max = 30) String name,
        @NotNull @Min(4) @Max(23) Integer maxAge) {
}
