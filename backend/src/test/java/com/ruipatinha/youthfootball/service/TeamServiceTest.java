package com.ruipatinha.youthfootball.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ruipatinha.youthfootball.dto.TeamDetailResponse;
import com.ruipatinha.youthfootball.entity.AgeGroup;
import com.ruipatinha.youthfootball.entity.AppUser;
import com.ruipatinha.youthfootball.entity.Club;
import com.ruipatinha.youthfootball.entity.Season;
import com.ruipatinha.youthfootball.entity.StaffRole;
import com.ruipatinha.youthfootball.entity.Team;
import com.ruipatinha.youthfootball.exception.ResourceNotFoundException;
import com.ruipatinha.youthfootball.repository.AgeGroupRepository;
import com.ruipatinha.youthfootball.repository.AppUserRepository;
import com.ruipatinha.youthfootball.repository.SeasonRepository;
import com.ruipatinha.youthfootball.repository.TeamRepository;
import com.ruipatinha.youthfootball.security.CurrentUser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** The access rule for teams, without a database. */
@ExtendWith(MockitoExtension.class)
class TeamServiceTest {

    private static final long CLUB_ID = 1L;
    private static final long TEAM_ID = 10L;
    private static final long COACH_ID = 100L;

    private static final CurrentUser MANAGER = new CurrentUser(50L, CLUB_ID, Set.of("TEAM_READ", "TEAM_MANAGE"));
    private static final CurrentUser COACH = new CurrentUser(COACH_ID, CLUB_ID, Set.of("TEAM_READ"));
    private static final CurrentUser OTHER_COACH = new CurrentUser(200L, CLUB_ID, Set.of("TEAM_READ"));

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private SeasonRepository seasonRepository;

    @Mock
    private AgeGroupRepository ageGroupRepository;

    @Mock
    private AppUserRepository userRepository;

    private TeamService teamService;
    private Team team;

    @BeforeEach
    void setUp() {
        teamService = new TeamService(teamRepository, new TeamAccess(teamRepository),
                seasonRepository, ageGroupRepository, userRepository);

        Club club = new Club("Test Club");
        Season season = new Season(club, "2026/27", LocalDate.of(2026, 8, 1), LocalDate.of(2027, 6, 30));
        team = new Team(season, new AgeGroup(club, "U13", 13), "U13 A");
        ReflectionTestUtils.setField(team, "id", TEAM_ID);

        AppUser coach = new AppUser(club, "coach@test.local", "hash", "Ana", "Silva");
        ReflectionTestUtils.setField(coach, "id", COACH_ID);
        team.assignStaff(coach, StaffRole.HEAD_COACH);
    }

    @Test
    void managerListsEveryTeamOfTheClub() {
        when(teamRepository.findAllByClubIdOrderByNameAsc(CLUB_ID)).thenReturn(List.of(team));

        assertThat(teamService.list(MANAGER)).hasSize(1);
        verify(teamRepository, never()).findAllAssignedTo(anyLong(), anyLong());
    }

    @Test
    void coachListsOnlyAssignedTeams() {
        when(teamRepository.findAllAssignedTo(CLUB_ID, COACH_ID)).thenReturn(List.of(team));

        assertThat(teamService.list(COACH)).hasSize(1);
        verify(teamRepository, never()).findAllByClubIdOrderByNameAsc(anyLong());
    }

    @Test
    void coachCanOpenOwnTeam() {
        when(teamRepository.findWithStaffByIdAndClubId(TEAM_ID, CLUB_ID)).thenReturn(Optional.of(team));

        TeamDetailResponse response = teamService.get(COACH, TEAM_ID);

        assertThat(response.name()).isEqualTo("U13 A");
        assertThat(response.staff()).singleElement()
                .satisfies(staff -> assertThat(staff.role()).isEqualTo(StaffRole.HEAD_COACH));
    }

    @Test
    void coachCannotOpenSomeoneElsesTeam() {
        when(teamRepository.findWithStaffByIdAndClubId(TEAM_ID, CLUB_ID)).thenReturn(Optional.of(team));

        assertThatThrownBy(() -> teamService.get(OTHER_COACH, TEAM_ID))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void managerCanOpenAnyTeamOfTheClub() {
        when(teamRepository.findWithStaffByIdAndClubId(TEAM_ID, CLUB_ID)).thenReturn(Optional.of(team));

        assertThat(teamService.get(MANAGER, TEAM_ID).id()).isEqualTo(TEAM_ID);
    }

    @Test
    void teamOfAnotherClubIsNotFound() {
        when(teamRepository.findWithStaffByIdAndClubId(TEAM_ID, CLUB_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> teamService.get(MANAGER, TEAM_ID))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
