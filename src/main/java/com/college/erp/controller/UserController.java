package com.college.erp.controller;

import com.college.erp.dto.*;
import com.college.erp.service.UserAccountService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserAccountService
            userAccountService;

    public UserController(
            UserAccountService userAccountService) {

        this.userAccountService =
                userAccountService;
    }

    @PostMapping("/student")
    public ResponseEntity<CurrentUserResponseDTO>
    createStudentAccount(

            @Valid
            @RequestBody
            StudentAccountRequestDTO request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        userAccountService
                                .createStudentAccount(request)
                );
    }

    @PostMapping("/faculty")
    public ResponseEntity<CurrentUserResponseDTO>
    createFacultyAccount(

            @Valid
            @RequestBody
            FacultyAccountRequestDTO request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        userAccountService
                                .createFacultyAccount(request)
                );
    }

    @GetMapping
    public ResponseEntity<
            PageResponse<CurrentUserResponseDTO>>
    getAllUsers(

            @PageableDefault(
                    size = 10,
                    sort = "id"
            )
            Pageable pageable) {

        return ResponseEntity.ok(
                userAccountService.getAllUsers(pageable)
        );
    }
}