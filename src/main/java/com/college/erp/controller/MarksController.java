package com.college.erp.controller;

import com.college.erp.dto.*;
import com.college.erp.service.MarksService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/marks")
public class MarksController {

    private final MarksService marksService;

    public MarksController(MarksService marksService) {

        this.marksService = marksService;
    }

    @PostMapping
    public ResponseEntity<MarksResponseDTO> addMarks(
            @Valid @RequestBody MarksRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(marksService.addMarks(request));
    }

    @PatchMapping("/{id}")
    public MarksResponseDTO updateMarks(
            @PathVariable Long id,
            @Valid @RequestBody MarksUpdateDTO request) {

        return marksService.updateMarks(id, request);
    }

    @GetMapping("/course/{courseId}")
    public PageResponse<MarksResponseDTO> getCourseMarks(
            @PathVariable Long courseId,

            @PageableDefault(size = 10, sort = "id")
            Pageable pageable) {

        return marksService.getCourseMarks(
                courseId, pageable
        );
    }

    @GetMapping("/me")
    public PageResponse<MarksResponseDTO> getMyMarks(

            @PageableDefault(size = 10, sort = "id")
            Pageable pageable) {

        return marksService.getMyMarks(pageable);
    }
}