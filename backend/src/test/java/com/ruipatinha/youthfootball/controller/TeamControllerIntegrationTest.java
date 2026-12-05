package com.ruipatinha.youthfootball.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.ruipatinha.youthfootball.entity.AppUser;
import com.ruipatinha.youthfootball.entity.Club;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Seasons, age groups and teams over HTTP, including the coach rule and club isolation. */
class TeamControllerIntegrationTest extends ApiIntegrationTest {

    private String adminToken;
    private String coachToken;
    private Long coachId;
    private String otherCoachToken;
    private String playerToken;
    private String otherClubAdminToken;
    private Long otherClubCoachId;

    @BeforeEach
    void createClubsAndUsers() throws Exception {
        Club club = createClub();
        Club otherClub = createClub();

        adminToken = login(createUser(club, "ADMIN"));
        AppUser coach = createUser(club, "COACH");
        coachId = coach.getId();
        coachToken = login(coach);
        otherCoachToken = login(createUser(club, "COACH"));
        playerToken = login(createUser(club, "PLAYER"));
        otherClubAdminToken = login(createUser(otherClub, "ADMIN"));
        otherClubCoachId = createUser(otherClub, "COACH").getId();
    }

    @Test
    void adminCreatesSeasonAgeGroupAndTeam() throws Exception {
        Long teamId = createTeam("U13 A");

        call(get("/api/teams"), adminToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(teamId))
                .andExpect(jsonPath("$[0].season.name").value("2026/27"))
                .andExpect(jsonPath("$[0].ageGroup.name").value("U13"));
    }

    @Test
    void coachOnlySeesAssignedTeams() throws Exception {
        Long seasonId = createSeason("2026/27");
        Long ageGroupId = createAgeGroup("U13", 13);
        Long ownTeam = createTeam(seasonId, ageGroupId, "U13 A");
        Long otherTeam = createTeam(seasonId, ageGroupId, "U13 B");
        assignStaff(ownTeam, coachId, "HEAD_COACH").andExpect(status().isCreated());

        call(get("/api/teams"), coachToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(ownTeam));

        call(get("/api/teams/" + ownTeam), coachToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.staff[0].userId").value(coachId))
                .andExpect(jsonPath("$.staff[0].role").value("HEAD_COACH"));

        call(get("/api/teams/" + otherTeam), coachToken).andExpect(status().isNotFound());
        call(get("/api/teams"), otherCoachToken).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void removingStaffTakesAwayAccess() throws Exception {
        Long teamId = createTeam("U13 A");
        String body = assignStaff(teamId, coachId, "ASSISTANT_COACH")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer assignmentId = JsonPath.read(body, "$.id");

        call(delete("/api/teams/" + teamId + "/staff/" + assignmentId), adminToken)
                .andExpect(status().isNoContent());

        call(get("/api/teams/" + teamId), coachToken).andExpect(status().isNotFound());
    }

    @Test
    void sameStaffRoleTwiceIsAConflict() throws Exception {
        Long teamId = createTeam("U13 A");
        assignStaff(teamId, coachId, "HEAD_COACH").andExpect(status().isCreated());

        assignStaff(teamId, coachId, "HEAD_COACH").andExpect(status().isConflict());
    }

    @Test
    void coachCannotCreateTeamsOrSeasons() throws Exception {
        call(post("/api/seasons").content(seasonJson("2026/27", "2026-08-01", "2027-06-30")), coachToken)
                .andExpect(status().isForbidden());
        call(post("/api/teams").content("{\"seasonId\":1,\"ageGroupId\":1,\"name\":\"X\"}"), coachToken)
                .andExpect(status().isForbidden());
    }

    @Test
    void playerCannotListTeams() throws Exception {
        call(get("/api/teams"), playerToken).andExpect(status().isForbidden());
    }

    @Test
    void otherClubCannotSeeOrUseOurData() throws Exception {
        Long seasonId = createSeason("2026/27");
        Long ageGroupId = createAgeGroup("U13", 13);
        Long teamId = createTeam(seasonId, ageGroupId, "U13 A");

        call(get("/api/teams"), otherClubAdminToken).andExpect(jsonPath("$", hasSize(0)));
        call(get("/api/seasons"), otherClubAdminToken).andExpect(jsonPath("$", hasSize(0)));
        call(get("/api/teams/" + teamId), otherClubAdminToken).andExpect(status().isNotFound());

        // Using our season to create a team in their club does not work either.
        call(post("/api/teams").content(teamJson(seasonId, ageGroupId, "Stolen")), otherClubAdminToken)
                .andExpect(status().isNotFound());
    }

    @Test
    void cannotAssignUserFromAnotherClub() throws Exception {
        Long teamId = createTeam("U13 A");

        assignStaff(teamId, otherClubCoachId, "HEAD_COACH").andExpect(status().isNotFound());
    }

    @Test
    void seasonMustStartBeforeItEnds() throws Exception {
        call(post("/api/seasons").content(seasonJson("2026/27", "2027-06-30", "2026-08-01")), adminToken)
                .andExpect(status().isBadRequest());
    }

    @Test
    void duplicateSeasonNameIsAConflict() throws Exception {
        createSeason("2026/27");

        call(post("/api/seasons").content(seasonJson("2026/27", "2026-08-01", "2027-06-30")), adminToken)
                .andExpect(status().isConflict());
    }

    @Test
    void ageGroupOutsideAllowedAgesIsRejected() throws Exception {
        call(post("/api/age-groups").content("{\"name\":\"U99\",\"maxAge\":99}"), adminToken)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.maxAge").exists());
    }

    // --- helpers (everything is created by the club admin) ---

    private Long createSeason(String name) throws Exception {
        return createSeason(adminToken, name);
    }

    private Long createAgeGroup(String name, int maxAge) throws Exception {
        return createAgeGroup(adminToken, name, maxAge);
    }

    private Long createTeam(String name) throws Exception {
        return createTeam(createSeason("2026/27"), createAgeGroup("U13", 13), name);
    }

    private Long createTeam(Long seasonId, Long ageGroupId, String name) throws Exception {
        return createTeam(adminToken, seasonId, ageGroupId, name);
    }

    private ResultActions assignStaff(Long teamId, Long userId, String role) throws Exception {
        return assignStaff(adminToken, teamId, userId, role);
    }
}
