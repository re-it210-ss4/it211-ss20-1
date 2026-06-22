package com.it211_ss20_01.controller;

import com.it211_ss20_01.dto.AuthResponse;
import com.it211_ss20_01.dto.LoginRequest;
import com.it211_ss20_01.dto.RefreshRequest;
import com.it211_ss20_01.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public AuthResponse login(
            @RequestBody LoginRequest request
    ) {

        return authService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(
            @RequestBody RefreshRequest request
    ) {

        return authService.refresh(request);
    }

    @PostMapping("/logout")
    public String logout() {

        String username =
                org.springframework.security.core
                        .context
                        .SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        return authService.logout(username);
    }
}