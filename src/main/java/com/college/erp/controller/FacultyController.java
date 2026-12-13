package com.college.erp.controller;

import com.college.erp.dto.FacultyRequestDTO;
import com.college.erp.dto.FacultyResponseDTO;
import com.college.erp.dto.PageResponse;
import com.college.erp.service.FacultyService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/faculty")
public class FacultyController {

    private final FacultyService facultyService;

    public FacultyController(FacultyService facultyService) {
        this.facultyService = facultyService;
    }

    // CREATE FACULTY
    @PostMapping
    public ResponseEntity<FacultyResponseDTO> createFaculty(
            @Valid @RequestBody FacultyRequestDTO request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(facultyService.createFaculty(request));
    }

    // GET ALL FACULTY
    @GetMapping
    public ResponseEntity<PageResponse<FacultyResponseDTO>>
    getAllFaculty(
            @PageableDefault(size = 10, sort = "id")
            Pageable pageable) {

        return ResponseEntity.ok(
                facultyService.getAllFaculty(pageable)
        );
    }

    // GET FACULTY BY ID
    @GetMapping("/{id}")
    public ResponseEntity<FacultyResponseDTO> getFacultyById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                facultyService.getFacultyById(id)
        );
    }

    // UPDATE FACULTY
    @PutMapping("/{id}")
    public ResponseEntity<FacultyResponseDTO> updateFaculty(
            @PathVariable Long id,
            @Valid @RequestBody FacultyRequestDTO request) {

        return ResponseEntity.ok(
                facultyService.updateFaculty(id, request)
        );
    }

    // DELETE FACULTY
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFaculty(
            @PathVariable Long id) {

        facultyService.deleteFaculty(id);

        return ResponseEntity.noContent().build();
    }

    // GET FACULTY BY DEPARTMENT
    @GetMapping("/department/{departmentId}")
    public ResponseEntity<PageResponse<FacultyResponseDTO>>
    getFacultyByDepartment(
            @PathVariable Long departmentId,
            @PageableDefault(size = 10, sort = "id")
            Pageable pageable) {

        return ResponseEntity.ok(
                facultyService.getFacultyByDepartment(
                        departmentId, pageable
                )
        );
    }

    // SEARCH FACULTY BY NAME
    @GetMapping("/search")
    public ResponseEntity<PageResponse<FacultyResponseDTO>>
    searchFaculty(
            @RequestParam String name,
            @PageableDefault(size = 10, sort = "id")
            Pageable pageable) {

        return ResponseEntity.ok(
                facultyService.searchFaculty(name, pageable)
        );
    }
}