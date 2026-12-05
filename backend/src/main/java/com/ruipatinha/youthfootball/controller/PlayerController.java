package com.ruipatinha.youthfootball.controller;

import com.ruipatinha.youthfootball.dto.GuardianRequest;
import com.ruipatinha.youthfootball.dto.GuardianResponse;
import com.ruipatinha.youthfootball.dto.PlayerDetailResponse;
import com.ruipatinha.youthfootball.dto.PlayerRequest;
import com.ruipatinha.youthfootball.dto.PlayerResponse;
import com.ruipatinha.youthfootball.security.CurrentUser;
import com.ruipatinha.youthfootball.service.PlayerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/players")
@Tag(name = "Players", description = "Player profiles and guardians. Coaches only see players of their own teams")
@SecurityRequirement(name = "bearerAuth")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PLAYER_READ')")
    @Operation(summary = "Players the user may see")
    public List<PlayerResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return playerService.list(CurrentUser.from(jwt));
    }

    @GetMapping("/{playerId}")
    @PreAuthorize("hasAuthority('PLAYER_READ')")
    @Operation(summary = "One player with guardians and team history")
    public PlayerDetailResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long playerId) {
        return playerService.get(CurrentUser.from(jwt), playerId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('PLAYER_MANAGE')")
    @Operation(summary = "Create a player")
    public PlayerResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PlayerRequest request) {
        return playerService.create(CurrentUser.from(jwt), request);
    }

    @PutMapping("/{playerId}")
    @PreAuthorize("hasAuthority('PLAYER_MANAGE')")
    @Operation(summary = "Update a player")
    public PlayerResponse update(@AuthenticationPrincipal Jwt jwt,
                                 @PathVariable Long playerId,
                                 @Valid @RequestBody PlayerRequest request) {
        return playerService.update(CurrentUser.from(jwt), playerId, request);
    }

    @PostMapping("/{playerId}/guardians")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('PLAYER_MANAGE')")
    @Operation(summary = "Link a guardian to the player (an existing guardian is reused by email)")
    public GuardianResponse addGuardian(@AuthenticationPrincipal Jwt jwt,
                                        @PathVariable Long playerId,
                                        @Valid @RequestBody GuardianRequest request) {
        return playerService.addGuardian(CurrentUser.from(jwt), playerId, request);
    }
}
