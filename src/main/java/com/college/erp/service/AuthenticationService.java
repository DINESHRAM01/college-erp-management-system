package com.college.erp.service;

import com.college.erp.dto.LoginRequestDTO;
import com.college.erp.dto.TokenResponseDTO;
import com.college.erp.security.JwtService;

import org.springframework.security.authentication
        .AuthenticationManager;

import org.springframework.security.authentication
        .UsernamePasswordAuthenticationToken;

import org.springframework.security.authentication
        .BadCredentialsException;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthenticationService {

    private final AuthenticationManager
            authenticationManager;

    private final JwtService jwtService;

    public AuthenticationService(
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.authenticationManager =
                authenticationManager;

        this.jwtService = jwtService;
    }

    public TokenResponseDTO login(
            LoginRequestDTO request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (request.password()
                .getBytes(StandardCharsets.UTF_8)
                .length > 72) {

            throw new BadCredentialsException(
                    "Invalid email or password"
            );
        }

        Authentication authentication =
                authenticationManager.authenticate(

                        new UsernamePasswordAuthenticationToken(
                                email,
                                request.password()
                        )
                );

        String accessToken =
                jwtService.generateToken(authentication);

        return new TokenResponseDTO(
                accessToken,
                "Bearer",
                jwtService.getExpiration()
        );
    }
}