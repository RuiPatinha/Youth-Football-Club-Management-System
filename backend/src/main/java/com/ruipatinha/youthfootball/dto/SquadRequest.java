package com.ruipatinha.youthfootball.dto;

import jakarta.validation.constraints.NotNull;

public record SquadRequest(@NotNull Long playerId) {
}
