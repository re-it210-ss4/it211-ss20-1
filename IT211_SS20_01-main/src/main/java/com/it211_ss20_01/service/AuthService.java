package com.it211_ss20_01.service;

import com.it211_ss20_01.dto.AuthResponse;
import com.it211_ss20_01.dto.LoginRequest;
import com.it211_ss20_01.dto.RefreshRequest;
import com.it211_ss20_01.entity.Employee;
import com.it211_ss20_01.entity.Token;
import com.it211_ss20_01.entity.TokenType;
import com.it211_ss20_01.repository.EmployeeRepository;
import com.it211_ss20_01.repository.TokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;

    private final EmployeeRepository employeeRepository;

    private final TokenRepository tokenRepository;

    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        Employee employee =
                employeeRepository
                        .findByUsername(
                                request.getUsername()
                        )
                        .orElseThrow();

        String accessToken =
                jwtService.generateAccessToken(employee);

        String refreshToken =
                jwtService.generateRefreshToken(employee);

        tokenRepository.save(
                Token.builder()
                        .token(accessToken)
                        .tokenType(TokenType.ACCESS)
                        .expired(false)
                        .revoked(false)
                        .employee(employee)
                        .build()
        );

        tokenRepository.save(
                Token.builder()
                        .token(refreshToken)
                        .tokenType(TokenType.REFRESH)
                        .expired(false)
                        .revoked(false)
                        .employee(employee)
                        .build()
        );

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public AuthResponse refresh(
            RefreshRequest request
    ) {

        Token refreshTokenEntity =
                tokenRepository
                        .findByToken(
                                request.getRefreshToken()
                        )
                        .orElseThrow();

        if (refreshTokenEntity.getRevoked()
                || refreshTokenEntity.getExpired()) {

            throw new RuntimeException(
                    "Refresh token invalid"
            );
        }

        String username =
                jwtService.extractUsername(
                        request.getRefreshToken()
                );

        Employee employee =
                employeeRepository
                        .findByUsername(username)
                        .orElseThrow();

        String newAccessToken =
                jwtService.generateAccessToken(employee);

        tokenRepository.save(
                Token.builder()
                        .token(newAccessToken)
                        .tokenType(TokenType.ACCESS)
                        .expired(false)
                        .revoked(false)
                        .employee(employee)
                        .build()
        );

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(request.getRefreshToken())
                .build();
    }

    public String logout(String username) {

        Employee employee =
                employeeRepository
                        .findByUsername(username)
                        .orElseThrow();

        tokenRepository.findByEmployee(employee)
                .stream()
                .filter(token ->
                        !token.getRevoked()
                                &&
                                !token.getExpired())
                .forEach(token -> {
                    token.setRevoked(true);
                    token.setExpired(true);
                    tokenRepository.save(token);
                });

        SecurityContextHolder.clearContext();

        return "Logout success";
    }
}