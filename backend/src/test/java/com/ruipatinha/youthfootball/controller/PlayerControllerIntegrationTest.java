package com.ruipatinha.youthfootball.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.ruipatinha.youthfootball.entity.AppUser;
import com.ruipatinha.youthfootball.entity.Club;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Players, guardians and squads over HTTP, including the coach rule and the squad rules. */
class PlayerControllerIntegrationTest extends ApiIntegrationTest {

    /** 12 years old on 1 August 2026, so fine for U13 in 2026/27. */
    private static final String U13_BIRTH_DATE = "2014-03-10";

    private String adminToken;
    private String coachToken;
    private String otherCoachToken;
    private String otherClubAdminToken;
    private Long seasonId;
    private Long u13Id;
    private Long teamId;

    @BeforeEach
    void createClubTeamAndStaff() throws Exception {
        Club club = createClub();
        adminToken = login(createUser(club, "ADMIN"));
        AppUser coach = createUser(club, "COACH");
        coachToken = login(coach);
        otherCoachToken = login(createUser(club, "COACH"));
        otherClubAdminToken = login(createUser(createClub(), "ADMIN"));

        seasonId = createSeason(adminToken, "2026/27");
        u13Id = createAgeGroup(adminToken, "U13", 13);
        teamId = createTeam(adminToken, seasonId, u13Id, "U13 A");
        assignStaff(adminToken, teamId, coach.getId(), "HEAD_COACH").andExpect(status().isCreated());
    }

    @Test
    void adminCreatesPlayerWithGuardianAndSquad() throws Exception {
        Long playerId = createPlayer("João", "Silva", U13_BIRTH_DATE, "FPF-1001");
        addGuardian(playerId, "Maria", "maria.silva@test.local", "MOTHER").andExpect(status().isCreated());
        addToSquad(teamId, playerId).andExpect(status().isCreated());

        call(get("/api/players/" + playerId), adminToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationNumber").value("FPF-1001"))
                .andExpect(jsonPath("$.guardians[0].email").value("maria.silva@test.local"))
                .andExpect(jsonPath("$.guardians[0].relationship").value("MOTHER"))
                .andExpect(jsonPath("$.history[0].teamName").value("U13 A"))
                .andExpect(jsonPath("$.history[0].seasonName").value("2026/27"));

        call(get("/api/teams/" + teamId + "/players"), adminToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void coachOnlySeesPlayersOfOwnTeams() throws Exception {
        Long inSquad = createPlayer("João", "Silva", U13_BIRTH_DATE, null);
        Long notInSquad = createPlayer("Rui", "Costa", U13_BIRTH_DATE, null);
        addToSquad(teamId, inSquad).andExpect(status().isCreated());

        call(get("/api/players"), coachToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(inSquad));
        call(get("/api/players/" + inSquad), coachToken).andExpect(status().isOk());
        call(get("/api/players/" + notInSquad), coachToken).andExpect(status().isNotFound());

        call(get("/api/players"), otherCoachToken).andExpect(jsonPath("$", hasSize(0)));
        call(get("/api/players/" + inSquad), otherCoachToken).andExpect(status().isNotFound());
        call(get("/api/teams/" + teamId + "/players"), otherCoachToken).andExpect(status().isNotFound());
    }

    @Test
    void coachCannotCreatePlayersOrChangeSquads() throws Exception {
        Long playerId = createPlayer("João", "Silva", U13_BIRTH_DATE, null);

        call(post("/api/players").content(playerJson("Rui", "Costa", U13_BIRTH_DATE, null)), coachToken)
                .andExpect(status().isForbidden());
        call(post("/api/teams/" + teamId + "/players").content("{\"playerId\":" + playerId + "}"), coachToken)
                .andExpect(status().isForbidden());
    }

    @Test
    void playerTooOldForAgeGroupIsRejected() throws Exception {
        // 14 years old on 1 August 2026.
        Long playerId = createPlayer("Old", "Player", "2012-01-01", null);

        addToSquad(teamId, playerId)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("The player is too old for U13 in 2026/27"));
    }

    @Test
    void playerIsInOnlyOneTeamPerSeason() throws Exception {
        Long otherTeam = createTeam(adminToken, seasonId, u13Id, "U13 B");
        Long playerId = createPlayer("João", "Silva", U13_BIRTH_DATE, null);
        addToSquad(teamId, playerId).andExpect(status().isCreated());

        addToSquad(otherTeam, playerId).andExpect(status().isConflict());
    }

    @Test
    void removingPlayerFromSquadHidesItFromCoach() throws Exception {
        Long playerId = createPlayer("João", "Silva", U13_BIRTH_DATE, null);
        addToSquad(teamId, playerId).andExpect(status().isCreated());

        call(delete("/api/teams/" + teamId + "/players/" + playerId), adminToken)
                .andExpect(status().isNoContent());

        call(get("/api/players/" + playerId), coachToken).andExpect(status().isNotFound());
    }

    @Test
    void siblingsShareOneGuardian() throws Exception {
        Long first = createPlayer("João", "Silva", U13_BIRTH_DATE, null);
        Long second = createPlayer("Ana", "Silva", "2016-05-20", null);

        Integer guardianA = JsonPath.read(addGuardian(first, "Maria", "maria.silva@test.local", "MOTHER")
                .andReturn().getResponse().getContentAsString(), "$.guardianId");
        Integer guardianB = JsonPath.read(addGuardian(second, "Maria", "Maria.Silva@Test.local", "MOTHER")
                .andReturn().getResponse().getContentAsString(), "$.guardianId");

        org.assertj.core.api.Assertions.assertThat(guardianB).isEqualTo(guardianA);
        addGuardian(first, "Maria", "maria.silva@test.local", "MOTHER").andExpect(status().isConflict());
    }

    @Test
    void duplicateRegistrationNumberIsAConflict() throws Exception {
        createPlayer("João", "Silva", U13_BIRTH_DATE, "FPF-1001");

        call(post("/api/players").content(playerJson("Rui", "Costa", U13_BIRTH_DATE, "FPF-1001")), adminToken)
                .andExpect(status().isConflict());
    }

    @Test
    void adminUpdatesPlayer() throws Exception {
        Long playerId = createPlayer("Joao", "Silva", U13_BIRTH_DATE, null);

        call(put("/api/players/" + playerId).content(playerJson("João", "Silva", U13_BIRTH_DATE, "FPF-2002")), adminToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("João"))
                .andExpect(jsonPath("$.registrationNumber").value("FPF-2002"));
    }

    @Test
    void birthDateMustBeInThePast() throws Exception {
        call(post("/api/players").content(playerJson("Future", "Kid", "2099-01-01", null)), adminToken)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.dateOfBirth").exists());
    }

    @Test
    void otherClubCannotSeeOrUseOurPlayers() throws Exception {
        Long playerId = createPlayer("João", "Silva", U13_BIRTH_DATE, null);
        Long theirSeason = createSeason(otherClubAdminToken, "2026/27");
        Long theirU13 = createAgeGroup(otherClubAdminToken, "U13", 13);
        Long theirTeam = createTeam(otherClubAdminToken, theirSeason, theirU13, "U13 A");

        call(get("/api/players"), otherClubAdminToken).andExpect(jsonPath("$", hasSize(0)));
        call(get("/api/players/" + playerId), otherClubAdminToken).andExpect(status().isNotFound());
        call(post("/api/teams/" + theirTeam + "/players").content("{\"playerId\":" + playerId + "}"), otherClubAdminToken)
                .andExpect(status().isNotFound());
    }

    // --- helpers (everything is created by the club admin) ---

    private Long createPlayer(String firstName, String lastName, String dateOfBirth, String registration)
            throws Exception {
        return createdId(call(post("/api/players")
                .content(playerJson(firstName, lastName, dateOfBirth, registration)), adminToken));
    }

    private ResultActions addGuardian(Long playerId, String firstName, String email, String relationship)
            throws Exception {
        String json = "{\"firstName\":\"" + firstName + "\",\"lastName\":\"Silva\",\"email\":\"" + email
                + "\",\"phone\":\"+351 910 000 000\",\"relationship\":\"" + relationship + "\"}";
        return call(post("/api/players/" + playerId + "/guardians").content(json), adminToken);
    }

    private ResultActions addToSquad(Long team, Long playerId) throws Exception {
        return call(post("/api/teams/" + team + "/players").content("{\"playerId\":" + playerId + "}"), adminToken);
    }

    private static String playerJson(String firstName, String lastName, String dateOfBirth, String registration) {
        String reg = registration == null ? "null" : "\"" + registration + "\"";
        return "{\"firstName\":\"" + firstName + "\",\"lastName\":\"" + lastName + "\",\"dateOfBirth\":\""
                + dateOfBirth + "\",\"position\":\"MIDFIELDER\",\"registrationNumber\":" + reg + "}";
    }
}
