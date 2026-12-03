package com.ruipatinha.youthfootball.service;

import com.ruipatinha.youthfootball.dto.StaffRequest;
import com.ruipatinha.youthfootball.dto.StaffResponse;
import com.ruipatinha.youthfootball.dto.TeamDetailResponse;
import com.ruipatinha.youthfootball.dto.TeamRequest;
import com.ruipatinha.youthfootball.dto.TeamResponse;
import com.ruipatinha.youthfootball.entity.AgeGroup;
import com.ruipatinha.youthfootball.entity.AppUser;
import com.ruipatinha.youthfootball.entity.Season;
import com.ruipatinha.youthfootball.entity.Team;
import com.ruipatinha.youthfootball.entity.TeamStaff;
import com.ruipatinha.youthfootball.exception.ConflictException;
import com.ruipatinha.youthfootball.exception.ResourceNotFoundException;
import com.ruipatinha.youthfootball.repository.AgeGroupRepository;
import com.ruipatinha.youthfootball.repository.AppUserRepository;
import com.ruipatinha.youthfootball.repository.SeasonRepository;
import com.ruipatinha.youthfootball.repository.TeamRepository;
import com.ruipatinha.youthfootball.security.CurrentUser;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Teams and their staff.
 *
 * <p>Access rule: users with TEAM_MANAGE see every team of their club. Everyone else
 * only sees the teams where they are on the staff. A team the user may not see is
 * reported as "not found", so nobody can find out which team ids exist.
 */
@Service
@Transactional(readOnly = true)
public class TeamService {

    static final String TEAM_MANAGE = "TEAM_MANAGE";

    private final TeamRepository teamRepository;
    private final SeasonRepository seasonRepository;
    private final AgeGroupRepository ageGroupRepository;
    private final AppUserRepository userRepository;

    public TeamService(TeamRepository teamRepository,
                       SeasonRepository seasonRepository,
                       AgeGroupRepository ageGroupRepository,
                       AppUserRepository userRepository) {
        this.teamRepository = teamRepository;
        this.seasonRepository = seasonRepository;
        this.ageGroupRepository = ageGroupRepository;
        this.userRepository = userRepository;
    }

    public List<TeamResponse> list(CurrentUser user) {
        List<Team> teams = user.has(TEAM_MANAGE)
                ? teamRepository.findAllByClubIdOrderByNameAsc(user.clubId())
                : teamRepository.findAllAssignedTo(user.clubId(), user.userId());
        return teams.stream().map(TeamResponse::from).toList();
    }

    public TeamDetailResponse get(CurrentUser user, Long teamId) {
        return TeamDetailResponse.from(findVisibleTeam(user, teamId));
    }

    @Transactional
    public TeamResponse create(CurrentUser user, TeamRequest request) {
        Season season = seasonRepository.findByIdAndClubId(request.seasonId(), user.clubId())
                .orElseThrow(() -> new ResourceNotFoundException("Season", request.seasonId()));
        AgeGroup ageGroup = ageGroupRepository.findByIdAndClubId(request.ageGroupId(), user.clubId())
                .orElseThrow(() -> new ResourceNotFoundException("Age group", request.ageGroupId()));

        String name = request.name().trim();
        if (teamRepository.existsBySeasonIdAndName(season.getId(), name)) {
            throw new ConflictException("A team called '" + name + "' already exists in " + season.getName());
        }
        return TeamResponse.from(teamRepository.save(new Team(season, ageGroup, name)));
    }

    @Transactional
    public StaffResponse assignStaff(CurrentUser user, Long teamId, StaffRequest request) {
        Team team = findTeamInClub(user, teamId);
        AppUser member = userRepository.findById(request.userId())
                .filter(u -> u.getClub().getId().equals(user.clubId()))
                .orElseThrow(() -> new ResourceNotFoundException("User", request.userId()));

        if (team.hasStaff(member, request.role())) {
            throw new ConflictException("This user already has that role in the team");
        }
        TeamStaff assignment = team.assignStaff(member, request.role());
        teamRepository.flush();
        return StaffResponse.from(assignment);
    }

    @Transactional
    public void removeStaff(CurrentUser user, Long teamId, Long assignmentId) {
        Team team = findTeamInClub(user, teamId);
        TeamStaff assignment = team.getStaff().stream()
                .filter(s -> s.getId().equals(assignmentId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Staff assignment", assignmentId));
        team.removeStaff(assignment);
    }

    private Team findTeamInClub(CurrentUser user, Long teamId) {
        return teamRepository.findWithStaffByIdAndClubId(teamId, user.clubId())
                .orElseThrow(() -> new ResourceNotFoundException("Team", teamId));
    }

    private Team findVisibleTeam(CurrentUser user, Long teamId) {
        Team team = findTeamInClub(user, teamId);
        boolean onStaff = team.getStaff().stream().anyMatch(s -> s.getUser().getId().equals(user.userId()));
        if (!user.has(TEAM_MANAGE) && !onStaff) {
            throw new ResourceNotFoundException("Team", teamId);
        }
        return team;
    }
}
