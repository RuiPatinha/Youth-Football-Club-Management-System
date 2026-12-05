package com.ruipatinha.youthfootball.dto;

import com.ruipatinha.youthfootball.entity.Player;
import com.ruipatinha.youthfootball.entity.Position;

import java.time.LocalDate;
import java.util.List;

public record PlayerDetailResponse(
        Long id,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        Position position,
        String registrationNumber,
        List<GuardianResponse> guardians,
        List<SquadHistoryResponse> history) {

    public static PlayerDetailResponse from(Player player, List<SquadHistoryResponse> history) {
        List<GuardianResponse> guardians = player.getGuardians().stream()
                .map(GuardianResponse::from)
                .toList();
        return new PlayerDetailResponse(
                player.getId(),
                player.getFirstName(),
                player.getLastName(),
                player.getDateOfBirth(),
                player.getPosition(),
                player.getRegistrationNumber(),
                guardians,
                history);
    }
}
