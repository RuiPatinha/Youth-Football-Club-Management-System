package com.ruipatinha.youthfootball.controller;

import com.ruipatinha.youthfootball.dto.AgeGroupRequest;
import com.ruipatinha.youthfootball.dto.AgeGroupResponse;
import com.ruipatinha.youthfootball.security.CurrentUser;
import com.ruipatinha.youthfootball.service.AgeGroupService;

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
@RequestMapping("/api/age-groups")
@Tag(name = "Age groups", description = "Age groups such as U9, U11 and U13")
@SecurityRequirement(name = "bearerAuth")
public class AgeGroupController {

    private final AgeGroupService ageGroupService;

    public AgeGroupController(AgeGroupService ageGroupService) {
        this.ageGroupService = ageGroupService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CLUB_READ')")
    @Operation(summary = "All age groups of the club, youngest first")
    public List<AgeGroupResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return ageGroupService.list(CurrentUser.from(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('CLUB_MANAGE')")
    @Operation(summary = "Create an age group")
    public AgeGroupResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AgeGroupRequest request) {
        return ageGroupService.create(CurrentUser.from(jwt), request);
    }
}
