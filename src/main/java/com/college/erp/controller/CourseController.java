package com.college.erp.controller;

import com.college.erp.dto.CourseRequestDTO;
import com.college.erp.dto.CourseResponseDTO;
import com.college.erp.dto.PageResponse;

import com.college.erp.service.CourseService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService service;

    public CourseController(CourseService service) {
        this.service = service;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<CourseResponseDTO> createCourse(
            @Valid @RequestBody CourseRequestDTO request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.createCourse(request));
    }

    // GET ALL
    @GetMapping
    public ResponseEntity<PageResponse<CourseResponseDTO>>
    getAllCourses(
            @PageableDefault(size = 10, sort = "id")
            Pageable pageable) {

        return ResponseEntity.ok(
                service.getAllCourses(pageable)
        );
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<CourseResponseDTO> getCourseById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.getCourseById(id)
        );
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<CourseResponseDTO> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody CourseRequestDTO request) {

        return ResponseEntity.ok(
                service.updateCourse(id, request)
        );
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(
            @PathVariable Long id) {

        service.deleteCourse(id);

        return ResponseEntity.noContent().build();
    }

    // SEARCH AND FILTER
    @GetMapping("/search")
    public ResponseEntity<PageResponse<CourseResponseDTO>>
    searchCourses(

            @RequestParam(required = false)
            Long departmentId,

            @RequestParam(required = false)
            Long facultyId,

            @RequestParam(required = false)
            Integer semester,

            @PageableDefault(size = 10, sort = "id")
            Pageable pageable) {

        return ResponseEntity.ok(
                service.searchCourses(
                        departmentId,
                        facultyId,
                        semester,
                        pageable
                )
        );
    }
}