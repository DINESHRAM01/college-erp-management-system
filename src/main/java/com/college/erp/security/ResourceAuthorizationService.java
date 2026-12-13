package com.college.erp.security;

import com.college.erp.enums.Role;
import com.college.erp.repository.CourseRepository;

import org.springframework.stereotype.Service;

import java.util.Objects;

@Service("resourceAuthorization")
public class ResourceAuthorizationService {

    private final CurrentUserService currentUserService;

    private final CourseRepository courseRepository;

    public ResourceAuthorizationService(
            CurrentUserService currentUserService,
            CourseRepository courseRepository) {

        this.currentUserService = currentUserService;
        this.courseRepository = courseRepository;
    }

    // ADMIN AUTHORIZATION

    public boolean isAdmin() {

        return currentUserService.getCurrentUser()
                .role() == Role.ADMIN;
    }

    // STUDENT PROFILE AUTHORIZATION

    public boolean canAccessStudent(Long studentId) {

        CurrentUser user =
                currentUserService.getCurrentUser();

        if (user.role() == Role.ADMIN) {
            return true;
        }

        return user.role() == Role.STUDENT
                && user.studentId() != null
                && Objects.equals(
                user.studentId(),
                studentId
        );
    }

    // FACULTY PROFILE AUTHORIZATION

    public boolean canAccessFaculty(Long facultyId) {

        CurrentUser user =
                currentUserService.getCurrentUser();

        if (user.role() == Role.ADMIN) {
            return true;
        }

        return user.role() == Role.FACULTY
                && user.facultyId() != null
                && Objects.equals(
                user.facultyId(),
                facultyId
        );
    }

    // COURSE OWNERSHIP AUTHORIZATION

    public boolean canAccessCourse(Long courseId) {

        CurrentUser user =
                currentUserService.getCurrentUser();

        if (user.role() == Role.ADMIN) {
            return true;
        }

        if (user.role() != Role.FACULTY
                || user.facultyId() == null) {

            return false;
        }

        return courseRepository
                .existsByIdAndFaculty_Id(
                        courseId,
                        user.facultyId()
                );
    }
}