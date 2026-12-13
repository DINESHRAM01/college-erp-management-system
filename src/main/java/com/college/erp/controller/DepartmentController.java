package com.college.erp.controller;

import com.college.erp.dto.DepartmentRequestDTO;
import com.college.erp.dto.DepartmentResponseDTO;
import com.college.erp.service.DepartmentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService service;

    public DepartmentController(
            DepartmentService service) {

        this.service = service;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<DepartmentResponseDTO>
    createDepartment(
            @Valid @RequestBody
            DepartmentRequestDTO request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.createDepartment(request));
    }

    // GET ALL
    @GetMapping
    public ResponseEntity<List<DepartmentResponseDTO>>
    getAllDepartments() {

        return ResponseEntity.ok(
                service.getAllDepartments()
        );
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<DepartmentResponseDTO>
    getDepartmentById(@PathVariable Long id) {

        return ResponseEntity.ok(
                service.getDepartmentById(id)
        );
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<DepartmentResponseDTO>
    updateDepartment(
            @PathVariable Long id,
            @Valid @RequestBody
            DepartmentRequestDTO request) {

        return ResponseEntity.ok(
                service.updateDepartment(id, request)
        );
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void>
    deleteDepartment(@PathVariable Long id) {

        service.deleteDepartment(id);

        return ResponseEntity.noContent().build();
    }
}