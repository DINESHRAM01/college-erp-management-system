package com.college.erp.controller;

import com.college.erp.dto.EnrollmentRequestDTO;
import com.college.erp.dto.EnrollmentResponseDTO;
import com.college.erp.dto.PageResponse;

import com.college.erp.service.EnrollmentService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService service;

    public EnrollmentController(
            EnrollmentService service) {

        this.service = service;
    }

    // ENROLL STUDENT
    @PostMapping
    public ResponseEntity<EnrollmentResponseDTO>
    enrollStudent(
            @Valid @RequestBody
            EnrollmentRequestDTO request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.enrollStudent(request));
    }

    // GET ALL ENROLLMENTS
    @GetMapping
    public ResponseEntity<PageResponse<EnrollmentResponseDTO>>
    getAllEnrollments(
            @PageableDefault(
                    size = 10,
                    sort = "id")
            Pageable pageable) {

        return ResponseEntity.ok(
                service.getAllEnrollments(pageable)
        );
    }

    // GET ENROLLMENT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentResponseDTO>
    getEnrollmentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.getEnrollmentById(id)
        );
    }

    // GET STUDENT ENROLLMENTS
    @GetMapping("/student/{studentId}")
    public ResponseEntity<PageResponse<EnrollmentResponseDTO>>
    getEnrollmentsByStudent(

            @PathVariable Long studentId,

            @PageableDefault(
                    size = 10,
                    sort = "id")
            Pageable pageable) {

        return ResponseEntity.ok(
                service.getEnrollmentsByStudent(
                        studentId, pageable)
        );
    }

    // GET COURSE ENROLLMENTS
    @GetMapping("/course/{courseId}")
    public ResponseEntity<PageResponse<EnrollmentResponseDTO>>
    getEnrollmentsByCourse(

            @PathVariable Long courseId,

            @PageableDefault(
                    size = 10,
                    sort = "id")
            Pageable pageable) {

        return ResponseEntity.ok(
                service.getEnrollmentsByCourse(
                        courseId, pageable)
        );
    }

    // CANCEL ENROLLMENT
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<EnrollmentResponseDTO>
    cancelEnrollment(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.cancelEnrollment(id)
        );
    }

    // REACTIVATE ENROLLMENT
    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<EnrollmentResponseDTO>
    reactivateEnrollment(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.reactivateEnrollment(id)
        );
    }
}