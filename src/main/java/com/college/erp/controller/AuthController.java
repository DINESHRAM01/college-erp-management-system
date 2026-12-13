package com.college.erp.controller;

import com.college.erp.dto.LoginRequestDTO;
import com.college.erp.dto.TokenResponseDTO;
import com.college.erp.dto.CurrentUserResponseDTO;

import com.college.erp.security.CurrentUser;
import com.college.erp.security.CurrentUserService;

import com.college.erp.service.AuthenticationService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationService
            authenticationService;

    private final CurrentUserService
            currentUserService;

    public AuthController(

            AuthenticationService authenticationService,

            CurrentUserService currentUserService) {

        this.authenticationService =
                authenticationService;

        this.currentUserService =
                currentUserService;
    }

    // LOGIN

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(

            @Valid
            @RequestBody LoginRequestDTO request) {

        return ResponseEntity.ok(
                authenticationService.login(request)
        );
    }

    // CURRENT AUTHENTICATED USER

    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponseDTO>
    getCurrentUser() {

        CurrentUser user =
                currentUserService.getCurrentUser();

        CurrentUserResponseDTO response =
                new CurrentUserResponseDTO(

                        user.userId(),

                        user.email(),

                        user.role(),

                        true,

                        user.studentId(),

                        user.facultyId()
                );

        return ResponseEntity.ok(response);
    }
}
