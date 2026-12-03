package com.ruipatinha.youthfootball.controller;

import com.ruipatinha.youthfootball.dto.StaffRequest;
import com.ruipatinha.youthfootball.dto.StaffResponse;
import com.ruipatinha.youthfootball.dto.TeamDetailResponse;
import com.ruipatinha.youthfootball.dto.TeamRequest;
import com.ruipatinha.youthfootball.dto.TeamResponse;
import com.ruipatinha.youthfootball.security.CurrentUser;
import com.ruipatinha.youthfootball.service.TeamService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@Tag(name = "Teams", description = "Teams and their staff. Coaches only see their own teams")
@SecurityRequirement(name = "bearerAuth")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('TEAM_READ')")
    @Operation(summary = "Teams the user may see")
    public List<TeamResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return teamService.list(CurrentUser.from(jwt));
    }

    @GetMapping("/{teamId}")
    @PreAuthorize("hasAuthority('TEAM_READ')")
    @Operation(summary = "One team with its staff")
    public TeamDetailResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long teamId) {
        return teamService.get(CurrentUser.from(jwt), teamId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('TEAM_MANAGE')")
    @Operation(summary = "Create a team in a season and age group")
    public TeamResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TeamRequest request) {
        return teamService.create(CurrentUser.from(jwt), request);
    }

    @PostMapping("/{teamId}/staff")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('TEAM_MANAGE')")
    @Operation(summary = "Add a staff member to the team")
    public StaffResponse assignStaff(@AuthenticationPrincipal Jwt jwt,
                                     @PathVariable Long teamId,
                                     @Valid @RequestBody StaffRequest request) {
        return teamService.assignStaff(CurrentUser.from(jwt), teamId, request);
    }

    @DeleteMapping("/{teamId}/staff/{assignmentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('TEAM_MANAGE')")
    @Operation(summary = "Remove a staff member from the team")
    public void removeStaff(@AuthenticationPrincipal Jwt jwt,
                            @PathVariable Long teamId,
                            @PathVariable Long assignmentId) {
        teamService.removeStaff(CurrentUser.from(jwt), teamId, assignmentId);
    }
}
