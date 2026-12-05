package com.ruipatinha.youthfootball.dto;

import com.ruipatinha.youthfootball.entity.Guardian;
import com.ruipatinha.youthfootball.entity.PlayerGuardian;
import com.ruipatinha.youthfootball.entity.Relationship;

public record GuardianResponse(
        Long guardianId,
        String firstName,
        String lastName,
        String email,
        String phone,
        Relationship relationship) {

    public static GuardianResponse from(PlayerGuardian link) {
        Guardian guardian = link.getGuardian();
        return new GuardianResponse(
                guardian.getId(),
                guardian.getFirstName(),
                guardian.getLastName(),
                guardian.getEmail(),
                guardian.getPhone(),
                link.getRelationship());
    }
}
