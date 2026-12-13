package com.college.erp.controller;

import com.college.erp.dto.StudentRequestDTO;
import com.college.erp.dto.StudentResponseDTO;
import com.college.erp.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<StudentResponseDTO> createStudent(
            @Valid @RequestBody StudentRequestDTO request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.createStudent(request));
    }

    // GET ALL
    @GetMapping
    public ResponseEntity<List<StudentResponseDTO>>
    getAllStudents() {

        return ResponseEntity.ok(
                service.getAllStudents()
        );
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<StudentResponseDTO> getStudentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.getStudentById(id)
        );
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<StudentResponseDTO> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequestDTO request) {

        return ResponseEntity.ok(
                service.updateStudent(id, request)
        );
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(
            @PathVariable Long id) {

        service.deleteStudent(id);

        return ResponseEntity.noContent().build();
    }

    // GET STUDENTS BY DEPARTMENT
    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<StudentResponseDTO>>
    getStudentsByDepartment(
            @PathVariable Long departmentId) {

        return ResponseEntity.ok(
                service.getStudentsByDepartment(departmentId)
        );
    }
}