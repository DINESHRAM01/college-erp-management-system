package com.college.erp.controller;

import com.college.erp.dto.*;
import com.college.erp.service.StudentPortalService;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student/me")
public class StudentPortalController {

    private final StudentPortalService studentPortalService;

    public StudentPortalController(
            StudentPortalService studentPortalService) {

        this.studentPortalService = studentPortalService;
    }

    // GET OWN PROFILE

    @GetMapping("/profile")
    public ResponseEntity<StudentResponseDTO>
    getMyProfile() {

        return ResponseEntity.ok(
                studentPortalService.getMyProfile()
        );
    }

    // GET OWN ENROLLMENTS

    @GetMapping("/enrollments")
    public ResponseEntity<PageResponse<EnrollmentResponseDTO>>
    getMyEnrollments(

            @PageableDefault(
                    size = 10,
                    sort = "id"
            )
            Pageable pageable) {

        return ResponseEntity.ok(
                studentPortalService
                        .getMyEnrollments(pageable)
        );
    }

    // GET OWN COURSES

    @GetMapping("/courses")
    public ResponseEntity<PageResponse<StudentCourseResponseDTO>>
    getMyCourses(

            @PageableDefault(
                    size = 10,
                    sort = "id"
            )
            Pageable pageable) {

        return ResponseEntity.ok(
                studentPortalService
                        .getMyCourses(pageable)
        );
    }

    // GET DASHBOARD

    @GetMapping("/dashboard")
    public ResponseEntity<StudentDashboardResponseDTO>
    getMyDashboard() {

        return ResponseEntity.ok(
                studentPortalService.getMyDashboard()
        );
    }
}