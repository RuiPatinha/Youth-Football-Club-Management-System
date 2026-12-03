package com.ruipatinha.youthfootball.dto;

import com.ruipatinha.youthfootball.entity.Season;

import java.time.LocalDate;

public record SeasonResponse(Long id, String name, LocalDate startDate, LocalDate endDate) {

    public static SeasonResponse from(Season season) {
        return new SeasonResponse(season.getId(), season.getName(), season.getStartDate(), season.getEndDate());
    }
}
