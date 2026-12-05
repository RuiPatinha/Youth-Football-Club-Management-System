package com.ruipatinha.youthfootball.dto;

import com.ruipatinha.youthfootball.entity.SquadMember;

/** One line of a player's history, for example "2026/27 – U13 A". */
public record SquadHistoryResponse(Long teamId, String teamName, String seasonName) {

    public static SquadHistoryResponse from(SquadMember member) {
        return new SquadHistoryResponse(
                member.getTeam().getId(),
                member.getTeam().getName(),
                member.getTeam().getSeason().getName());
    }
}
