package com.ruipatinha.youthfootball.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.ruipatinha.youthfootball.TestcontainersConfiguration;
import com.ruipatinha.youthfootball.entity.AppUser;
import com.ruipatinha.youthfootball.entity.Club;
import com.ruipatinha.youthfootball.repository.AppUserRepository;
import com.ruipatinha.youthfootball.repository.ClubRepository;
import com.ruipatinha.youthfootball.repository.RoleRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.UUID;

/**
 * Base class for HTTP tests against a real PostgreSQL (Testcontainers).
 * Gives each test fresh clubs and users, and small helpers to call the API.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("dev")
abstract class ApiIntegrationTest {

    protected static final String PASSWORD = "Correct-Horse-42";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    private ClubRepository clubRepository;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // --- clubs and users ---

    protected Club createClub() {
        return clubRepository.save(new Club("Club " + UUID.randomUUID()));
    }

    protected AppUser createUser(Club club, String role) {
        String email = role.toLowerCase() + "-" + UUID.randomUUID() + "@test.local";
        AppUser user = new AppUser(club, email, passwordEncoder.encode(PASSWORD), "Test", role);
        user.addRole(roleRepository.findByName(role).orElseThrow());
        return userRepository.save(user);
    }

    protected String login(AppUser user) throws Exception {
        return login(user.getEmail(), PASSWORD);
    }

    protected String login(String email, String password) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.accessToken");
    }

    // --- calling the API ---

    protected ResultActions call(MockHttpServletRequestBuilder request, String token) throws Exception {
        return mockMvc.perform(request
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + token));
    }

    /** Checks for 201 Created and returns the id of what was created. */
    protected static Long createdId(ResultActions result) throws Exception {
        String body = result.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    // --- club setup through the API ---

    protected Long createSeason(String token, String name) throws Exception {
        return createdId(call(post("/api/seasons").content(seasonJson(name, "2026-08-01", "2027-06-30")), token));
    }

    protected Long createAgeGroup(String token, String name, int maxAge) throws Exception {
        String json = "{\"name\":\"" + name + "\",\"maxAge\":" + maxAge + "}";
        return createdId(call(post("/api/age-groups").content(json), token));
    }

    protected Long createTeam(String token, Long seasonId, Long ageGroupId, String name) throws Exception {
        return createdId(call(post("/api/teams").content(teamJson(seasonId, ageGroupId, name)), token));
    }

    protected ResultActions assignStaff(String token, Long teamId, Long userId, String role) throws Exception {
        String json = "{\"userId\":" + userId + ",\"role\":\"" + role + "\"}";
        return call(post("/api/teams/" + teamId + "/staff").content(json), token);
    }

    protected static String seasonJson(String name, String start, String end) {
        return "{\"name\":\"" + name + "\",\"startDate\":\"" + start + "\",\"endDate\":\"" + end + "\"}";
    }

    protected static String teamJson(Long seasonId, Long ageGroupId, String name) {
        return "{\"seasonId\":" + seasonId + ",\"ageGroupId\":" + ageGroupId + ",\"name\":\"" + name + "\"}";
    }
}
