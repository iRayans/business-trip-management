package com.rayandev.businesstrip.controllers;

import com.rayandev.businesstrip.dtos.authDto.LoginRequestDto;
import com.rayandev.businesstrip.dtos.authDto.LoginResponseDto;
import com.rayandev.businesstrip.services.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(
            @Valid @RequestBody LoginRequestDto request) {

        String token = authenticationService.login(
                request.getUsername(),
                request.getPassword()
        );

        LoginResponseDto response =
                new LoginResponseDto(token, "Bearer");

        return ResponseEntity.ok()
                .header("Cache-Control", "no-store")
                .body(response);
    }
}