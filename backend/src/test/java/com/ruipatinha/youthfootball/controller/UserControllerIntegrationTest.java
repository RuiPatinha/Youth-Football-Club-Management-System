package com.ruipatinha.youthfootball.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ruipatinha.youthfootball.entity.Club;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

/** Staff accounts created by the club admin. */
class UserControllerIntegrationTest extends ApiIntegrationTest {

    private static final String NEW_PASSWORD = "Coach-Password-2026";

    private String adminToken;
    private String coachToken;
    private String otherClubAdminToken;

    @BeforeEach
    void createClubAndUsers() throws Exception {
        Club club = createClub();
        adminToken = login(createUser(club, "ADMIN"));
        coachToken = login(createUser(club, "COACH"));
        otherClubAdminToken = login(createUser(createClub(), "ADMIN"));
    }

    @Test
    void adminCreatesCoachWhoCanLogIn() throws Exception {
        String email = uniqueEmail();

        createAccount(email, NEW_PASSWORD, "COACH")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.roles[0]").value("COACH"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());

        String token = login(email, NEW_PASSWORD);
        call(get("/api/auth/me"), token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.permissions").value(hasItem("TEAM_READ")));
    }

    @Test
    void emailMustBeUniqueIgnoringCase() throws Exception {
        String email = uniqueEmail();
        createAccount(email, NEW_PASSWORD, "COACH").andExpect(status().isCreated());

        createAccount(email.toUpperCase(), NEW_PASSWORD, "COACH").andExpect(status().isConflict());
    }

    @Test
    void onlyStaffRolesCanBeCreated() throws Exception {
        createAccount(uniqueEmail(), NEW_PASSWORD, "GUARDIAN").andExpect(status().isBadRequest());
    }

    @Test
    void shortPasswordIsRejected() throws Exception {
        createAccount(uniqueEmail(), "short", "COACH")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void coachCannotManageUsers() throws Exception {
        call(get("/api/users"), coachToken).andExpect(status().isForbidden());
        call(post("/api/users").content(accountJson(uniqueEmail(), NEW_PASSWORD, "ADMIN")), coachToken)
                .andExpect(status().isForbidden());
    }

    @Test
    void adminOnlySeesOwnClubUsers() throws Exception {
        createAccount(uniqueEmail(), NEW_PASSWORD, "MEDICAL").andExpect(status().isCreated());

        // Admin, coach and the new medical account.
        call(get("/api/users"), adminToken).andExpect(jsonPath("$", hasSize(3)));
        call(get("/api/users"), otherClubAdminToken).andExpect(jsonPath("$", hasSize(1)));
    }

    private ResultActions createAccount(String email, String password, String role) throws Exception {
        return call(post("/api/users").content(accountJson(email, password, role)), adminToken);
    }

    private static String accountJson(String email, String password, String role) {
        return "{\"email\":\"" + email + "\",\"firstName\":\"Ana\",\"lastName\":\"Costa\",\"password\":\""
                + password + "\",\"role\":\"" + role + "\"}";
    }

    private static String uniqueEmail() {
        return "staff-" + UUID.randomUUID() + "@test.local";
    }
}
