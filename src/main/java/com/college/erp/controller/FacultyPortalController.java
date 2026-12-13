package com.college.erp.controller;

import com.college.erp.dto.*;
import com.college.erp.service.FacultyPortalService;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/faculty/me")
public class FacultyPortalController {

    private final FacultyPortalService facultyPortalService;

    public FacultyPortalController(
            FacultyPortalService facultyPortalService) {

        this.facultyPortalService = facultyPortalService;
    }

    @GetMapping("/profile")
    public FacultyResponseDTO getMyProfile() {

        return facultyPortalService.getMyProfile();
    }

    @GetMapping("/courses")
    public PageResponse<CourseResponseDTO> getMyCourses(
            @PageableDefault(size = 10, sort = "id")
            Pageable pageable) {

        return facultyPortalService.getMyCourses(pageable);
    }

    @GetMapping("/courses/{courseId}/students")
    public PageResponse<EnrollmentResponseDTO> getCourseStudents(
            @PathVariable Long courseId,
            @PageableDefault(size = 10, sort = "id")
            Pageable pageable) {

        return facultyPortalService.getCourseStudents(
                courseId, pageable
        );
    }
}