package com.ruipatinha.youthfootball.dto;

import com.ruipatinha.youthfootball.entity.Team;

import java.util.Comparator;
import java.util.List;

public record TeamDetailResponse(
        Long id,
        String name,
        SeasonResponse season,
        AgeGroupResponse ageGroup,
        List<StaffResponse> staff) {

    public static TeamDetailResponse from(Team team) {
        List<StaffResponse> staff = team.getStaff().stream()
                .map(StaffResponse::from)
                .sorted(Comparator.comparing(StaffResponse::role).thenComparing(StaffResponse::lastName))
                .toList();
        return new TeamDetailResponse(
                team.getId(),
                team.getName(),
                SeasonResponse.from(team.getSeason()),
                AgeGroupResponse.from(team.getAgeGroup()),
                staff);
    }
}
