package com.ruipatinha.youthfootball.dto;

import com.ruipatinha.youthfootball.entity.AgeGroup;

public record AgeGroupResponse(Long id, String name, int maxAge) {

    public static AgeGroupResponse from(AgeGroup ageGroup) {
        return new AgeGroupResponse(ageGroup.getId(), ageGroup.getName(), ageGroup.getMaxAge());
    }
}
