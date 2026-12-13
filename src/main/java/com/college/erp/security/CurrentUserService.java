package com.college.erp.security;

import com.college.erp.entity.User;
import com.college.erp.enums.Role;
import com.college.erp.repository.UserRepository;

import org.springframework.security.access.AccessDeniedException;

import org.springframework.security.authentication
        .AnonymousAuthenticationToken;

import org.springframework.security.authentication
        .AuthenticationCredentialsNotFoundException;

import org.springframework.security.core.Authentication;

import org.springframework.security.core.context
        .SecurityContextHolder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(
            UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    // GET CURRENT AUTHENTICATION

    public Authentication getAuthentication() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof
                AnonymousAuthenticationToken) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Authentication is required"
            );
        }

        return authentication;
    }

    // GET CURRENT USER EMAIL

    public String getCurrentEmail() {

        return getAuthentication().getName();
    }

    // GET CURRENT USER INFORMATION

    public CurrentUser getCurrentUser() {

        Authentication authentication =
                getAuthentication();

        User user = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "User account is unavailable"
                        )
                );

        if (!user.isEnabled()) {

            throw new AccessDeniedException(
                    "User account is disabled"
            );
        }

        boolean matchingRole =
                authentication.getAuthorities()
                        .stream()
                        .anyMatch(authority ->
                                authority.getAuthority()
                                        .equals(
                                                "ROLE_"
                                                        + user.getRole().name()
                                        )
                        );

        if (!matchingRole) {

            throw new AccessDeniedException(
                    "Account permissions have changed"
            );
        }

        Long studentId =
                user.getStudent() != null
                        ? user.getStudent().getId()
                        : null;

        Long facultyId =
                user.getFaculty() != null
                        ? user.getFaculty().getId()
                        : null;

        return new CurrentUser(

                user.getId(),

                user.getEmail(),

                user.getRole(),

                studentId,

                facultyId
        );
    }

    // GET CURRENT ROLE

    public Role getCurrentRole() {

        return getCurrentUser().role();
    }

    // GET CURRENT STUDENT ID

    public Long getCurrentStudentId() {

        CurrentUser user = getCurrentUser();

        if (user.role() != Role.STUDENT
                || user.studentId() == null) {

            throw new AccessDeniedException(
                    "Student account is required"
            );
        }

        return user.studentId();
    }

    // GET CURRENT FACULTY ID

    public Long getCurrentFacultyId() {

        CurrentUser user = getCurrentUser();

        if (user.role() != Role.FACULTY
                || user.facultyId() == null) {

            throw new AccessDeniedException(
                    "Faculty account is required"
            );
        }

        return user.facultyId();
    }

    // CHECK ADMIN

    public boolean isAdmin() {

        return getCurrentUser().role() == Role.ADMIN;
    }
}