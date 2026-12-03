package com.ruipatinha.youthfootball.dto;

import com.ruipatinha.youthfootball.entity.StaffRole;

import jakarta.validation.constraints.NotNull;

public record StaffRequest(@NotNull Long userId, @NotNull StaffRole role) {
}
