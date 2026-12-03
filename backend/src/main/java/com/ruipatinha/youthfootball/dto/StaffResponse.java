package com.ruipatinha.youthfootball.dto;

import com.ruipatinha.youthfootball.entity.StaffRole;
import com.ruipatinha.youthfootball.entity.TeamStaff;

public record StaffResponse(Long id, Long userId, String firstName, String lastName, StaffRole role) {

    public static StaffResponse from(TeamStaff assignment) {
        return new StaffResponse(
                assignment.getId(),
                assignment.getUser().getId(),
                assignment.getUser().getFirstName(),
                assignment.getUser().getLastName(),
                assignment.getStaffRole());
    }
}
