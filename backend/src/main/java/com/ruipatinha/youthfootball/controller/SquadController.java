package com.ruipatinha.youthfootball.controller;

import com.ruipatinha.youthfootball.dto.PlayerResponse;
import com.ruipatinha.youthfootball.dto.SquadRequest;
import com.ruipatinha.youthfootball.security.CurrentUser;
import com.ruipatinha.youthfootball.service.SquadService;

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
@RequestMapping("/api/teams/{teamId}/players")
@Tag(name = "Squads", description = "The players of a team in its season")
@SecurityRequirement(name = "bearerAuth")
public class SquadController {

    private final SquadService squadService;

    public SquadController(SquadService squadService) {
        this.squadService = squadService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('TEAM_READ')")
    @Operation(summary = "The squad of a team the user may see")
    public List<PlayerResponse> list(@AuthenticationPrincipal Jwt jwt, @PathVariable Long teamId) {
        return squadService.list(CurrentUser.from(jwt), teamId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('TEAM_MANAGE')")
    @Operation(summary = "Add a player to the squad (one team per season, age group checked)")
    public PlayerResponse add(@AuthenticationPrincipal Jwt jwt,
                              @PathVariable Long teamId,
                              @Valid @RequestBody SquadRequest request) {
        return squadService.add(CurrentUser.from(jwt), teamId, request);
    }

    @DeleteMapping("/{playerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('TEAM_MANAGE')")
    @Operation(summary = "Remove a player from the squad")
    public void remove(@AuthenticationPrincipal Jwt jwt, @PathVariable Long teamId, @PathVariable Long playerId) {
        squadService.remove(CurrentUser.from(jwt), teamId, playerId);
    }
}
