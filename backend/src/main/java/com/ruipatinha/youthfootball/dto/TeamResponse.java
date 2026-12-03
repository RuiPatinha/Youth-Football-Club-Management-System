package com.ruipatinha.youthfootball.dto;

import com.ruipatinha.youthfootball.entity.Team;

/** A team in a list. Use TeamDetailResponse when the staff is needed too. */
public record TeamResponse(Long id, String name, SeasonResponse season, AgeGroupResponse ageGroup) {

    public static TeamResponse from(Team team) {
        return new TeamResponse(
                team.getId(),
                team.getName(),
                SeasonResponse.from(team.getSeason()),
                AgeGroupResponse.from(team.getAgeGroup()));
    }
}
