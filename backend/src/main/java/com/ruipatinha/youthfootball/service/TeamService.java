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
import com.ruipatinha.youthfootball.security.Permissions;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Teams and their staff. Who may see which team is decided by {@link TeamAccess}. */
@Service
@Transactional(readOnly = true)
public class TeamService {

    private final TeamRepository teamRepository;
    private final TeamAccess teamAccess;
    private final SeasonRepository seasonRepository;
    private final AgeGroupRepository ageGroupRepository;
    private final AppUserRepository userRepository;

    public TeamService(TeamRepository teamRepository,
                       TeamAccess teamAccess,
                       SeasonRepository seasonRepository,
                       AgeGroupRepository ageGroupRepository,
                       AppUserRepository userRepository) {
        this.teamRepository = teamRepository;
        this.teamAccess = teamAccess;
        this.seasonRepository = seasonRepository;
        this.ageGroupRepository = ageGroupRepository;
        this.userRepository = userRepository;
    }

    public List<TeamResponse> list(CurrentUser user) {
        List<Team> teams = user.has(Permissions.TEAM_MANAGE)
                ? teamRepository.findAllByClubIdOrderByNameAsc(user.clubId())
                : teamRepository.findAllAssignedTo(user.clubId(), user.userId());
        return teams.stream().map(TeamResponse::from).toList();
    }

    public TeamDetailResponse get(CurrentUser user, Long teamId) {
        return TeamDetailResponse.from(teamAccess.findVisible(user, teamId));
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
        Team team = teamAccess.findInClub(user, teamId);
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
        Team team = teamAccess.findInClub(user, teamId);
        TeamStaff assignment = team.getStaff().stream()
                .filter(s -> s.getId().equals(assignmentId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Staff assignment", assignmentId));
        team.removeStaff(assignment);
    }
}
