package com.college.erp.service;

import com.college.erp.dto.StudentRequestDTO;
import com.college.erp.dto.StudentResponseDTO;

import com.college.erp.entity.Student;
import com.college.erp.entity.Department;

import com.college.erp.repository.StudentRepository;
import com.college.erp.repository.DepartmentRepository;

import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.exception.DuplicateResourceException;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;

import java.util.List;

@Service
@PreAuthorize("@resourceAuthorization.isAdmin()")
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;

    public StudentService(
            StudentRepository studentRepository,
            DepartmentRepository departmentRepository) {

        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
    }

    // CREATE STUDENT
    @Transactional
    public StudentResponseDTO createStudent(
            StudentRequestDTO request) {

        if (studentRepository.existsByEmail(request.email())) {

            throw new DuplicateResourceException(
                    "Student email already exists"
            );
        }

        if (studentRepository.existsByRegisterNumber(
                request.registerNumber())) {

            throw new DuplicateResourceException(
                    "Register number already exists"
            );
        }

        Department department =
                findDepartment(request.departmentId());

        Student student = new Student(
                request.name(),
                request.email(),
                request.registerNumber(),
                request.year(),
                department
        );

        Student savedStudent =
                studentRepository.save(student);

        return mapToResponse(savedStudent);
    }

    // GET ALL STUDENTS
    public List<StudentResponseDTO> getAllStudents() {

        return studentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET STUDENT BY ID
    @PreAuthorize(
            "@resourceAuthorization.canAccessStudent(#id)"
    )
    public StudentResponseDTO getStudentById(
            @P("id") Long id) {

        Student student = findStudent(id);

        return mapToResponse(student);
    }

    // UPDATE STUDENT
    @Transactional
    public StudentResponseDTO updateStudent(
            Long id,
            StudentRequestDTO request) {

        Student student = findStudent(id);

        if (studentRepository.existsByEmailAndIdNot(
                request.email(), id)) {

            throw new DuplicateResourceException(
                    "Student email already exists"
            );
        }

        if (studentRepository.existsByRegisterNumberAndIdNot(
                request.registerNumber(), id)) {

            throw new DuplicateResourceException(
                    "Register number already exists"
            );
        }

        Department department =
                findDepartment(request.departmentId());

        student.setName(request.name());
        student.setEmail(request.email());
        student.setRegisterNumber(request.registerNumber());
        student.setYear(request.year());
        student.setDepartment(department);

        return mapToResponse(student);
    }

    // DELETE STUDENT
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteStudent(Long id) {

        Student student = findStudent(id);

        studentRepository.delete(student);
    }

    // GET STUDENTS BY DEPARTMENT
    public List<StudentResponseDTO> getStudentsByDepartment(
            Long departmentId) {

        findDepartment(departmentId);

        return studentRepository
                .findByDepartment_Id(departmentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // FIND STUDENT
    private Student findStudent(Long id) {

        return studentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student not found with ID: " + id
                        )
                );
    }

    // FIND DEPARTMENT
    private Department findDepartment(Long id) {

        return departmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Department not found with ID: " + id
                        )
                );
    }

    // ENTITY TO RESPONSE DTO
    private StudentResponseDTO mapToResponse(Student student) {

        Department department = student.getDepartment();

        return new StudentResponseDTO(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getRegisterNumber(),
                student.getYear(),
                department.getId(),
                department.getName(),
                department.getCode()
        );
    }
}