package com.ruipatinha.youthfootball.controller;

import com.ruipatinha.youthfootball.dto.UserRequest;
import com.ruipatinha.youthfootball.dto.UserResponse;
import com.ruipatinha.youthfootball.security.CurrentUser;
import com.ruipatinha.youthfootball.service.UserService;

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
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Staff accounts of the club")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('USER_MANAGE')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "All user accounts of the club")
    public List<UserResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return userService.list(CurrentUser.from(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a staff account (ADMIN, COACH or MEDICAL)")
    public UserResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UserRequest request) {
        return userService.create(CurrentUser.from(jwt), request);
    }
}
