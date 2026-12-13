package com.college.erp.controller;

import com.college.erp.dto.*;
import com.college.erp.service.AttendanceService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(
            AttendanceService attendanceService) {

        this.attendanceService = attendanceService;
    }

    @PostMapping
    public ResponseEntity<AttendanceResponseDTO> markAttendance(
            @Valid @RequestBody AttendanceRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(attendanceService.markAttendance(request));
    }

    @PatchMapping("/{id}")
    public AttendanceResponseDTO updateAttendance(
            @PathVariable Long id,
            @Valid @RequestBody AttendanceUpdateDTO request) {

        return attendanceService.updateAttendance(id, request);
    }

    @GetMapping("/course/{courseId}")
    public PageResponse<AttendanceResponseDTO> getCourseAttendance(
            @PathVariable Long courseId,
            @PageableDefault(size = 10, sort = "id")
            Pageable pageable) {

        return attendanceService.getCourseAttendance(
                courseId, pageable
        );
    }

    @GetMapping("/me")
    public PageResponse<AttendanceResponseDTO> getMyAttendance(
            @PageableDefault(size = 10, sort = "id")
            Pageable pageable) {

        return attendanceService.getMyAttendance(pageable);
    }

    @GetMapping("/me/summary/{courseId}")
    public AttendanceSummaryDTO getMyAttendanceSummary(
            @PathVariable Long courseId) {

        return attendanceService
                .getMyAttendanceSummary(courseId);
    }
}