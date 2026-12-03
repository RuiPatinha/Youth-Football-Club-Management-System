package com.ruipatinha.youthfootball.controller;

import com.ruipatinha.youthfootball.dto.SeasonRequest;
import com.ruipatinha.youthfootball.dto.SeasonResponse;
import com.ruipatinha.youthfootball.security.CurrentUser;
import com.ruipatinha.youthfootball.service.SeasonService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/seasons")
@Tag(name = "Seasons", description = "Sporting seasons of the club")
@SecurityRequirement(name = "bearerAuth")
public class SeasonController {

    private final SeasonService seasonService;

    public SeasonController(SeasonService seasonService) {
        this.seasonService = seasonService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CLUB_READ')")
    @Operation(summary = "All seasons of the club, newest first")
    public List<SeasonResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return seasonService.list(CurrentUser.from(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('CLUB_MANAGE')")
    @Operation(summary = "Create a season")
    public SeasonResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody SeasonRequest request) {
        return seasonService.create(CurrentUser.from(jwt), request);
    }
}
