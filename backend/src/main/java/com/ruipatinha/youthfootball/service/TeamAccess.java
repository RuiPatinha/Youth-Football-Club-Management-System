package com.ruipatinha.youthfootball.service;

import com.ruipatinha.youthfootball.entity.Team;
import com.ruipatinha.youthfootball.exception.ResourceNotFoundException;
import com.ruipatinha.youthfootball.repository.TeamRepository;
import com.ruipatinha.youthfootball.security.CurrentUser;
import com.ruipatinha.youthfootball.security.Permissions;

import org.springframework.stereotype.Component;

/**
 * The access rule for teams, shared by every service that works with a team.
 *
 * <p>Users with TEAM_MANAGE see every team of their club. Everyone else only sees the
 * teams where they are on the staff. A team the user may not see is reported as
 * "not found", so nobody can find out which team ids exist.
 */
@Component
public class TeamAccess {

    private final TeamRepository teamRepository;

    public TeamAccess(TeamRepository teamRepository) {
        this.teamRepository = teamRepository;
    }

    /** A team of the user's club, whatever their role. Use it for actions that already need TEAM_MANAGE. */
    public Team findInClub(CurrentUser user, Long teamId) {
        return teamRepository.findWithStaffByIdAndClubId(teamId, user.clubId())
                .orElseThrow(() -> new ResourceNotFoundException("Team", teamId));
    }

    /** A team the user may see. */
    public Team findVisible(CurrentUser user, Long teamId) {
        Team team = findInClub(user, teamId);
        boolean onStaff = team.getStaff().stream().anyMatch(s -> s.getUser().getId().equals(user.userId()));
        if (!user.has(Permissions.TEAM_MANAGE) && !onStaff) {
            throw new ResourceNotFoundException("Team", teamId);
        }
        return team;
    }
}
