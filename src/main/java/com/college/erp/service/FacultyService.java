package com.college.erp.service;

import com.college.erp.dto.FacultyRequestDTO;
import com.college.erp.dto.FacultyResponseDTO;
import com.college.erp.dto.PageResponse;

import com.college.erp.entity.Faculty;
import com.college.erp.entity.Department;

import com.college.erp.repository.FacultyRepository;
import com.college.erp.repository.DepartmentRepository;
import com.college.erp.repository.CourseRepository;

import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.exception.DuplicateResourceException;
import com.college.erp.exception.BusinessValidationException;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;

@Service
@Transactional(readOnly = true)
@PreAuthorize("@resourceAuthorization.isAdmin()")
public class FacultyService {

    private final FacultyRepository facultyRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;

    // CONSTRUCTOR INJECTION
    public FacultyService(
            FacultyRepository facultyRepository,
            DepartmentRepository departmentRepository,
            CourseRepository courseRepository) {

        this.facultyRepository = facultyRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
    }

    // CREATE FACULTY
    @Transactional
    public FacultyResponseDTO createFaculty(
            FacultyRequestDTO request) {

        if (facultyRepository.existsByEmail(request.email())) {

            throw new DuplicateResourceException(
                    "Faculty email already exists"
            );
        }

        if (facultyRepository.existsByEmployeeCode(
                request.employeeCode())) {

            throw new DuplicateResourceException(
                    "Employee code already exists"
            );
        }

        Department department =
                findDepartment(request.departmentId());

        Faculty faculty = new Faculty(
                request.name(),
                request.email(),
                request.employeeCode(),
                request.phoneNumber(),
                request.designation(),
                department
        );

        Faculty savedFaculty =
                facultyRepository.save(faculty);

        return mapToResponse(savedFaculty);
    }

    // GET ALL FACULTY WITH PAGINATION
    public PageResponse<FacultyResponseDTO> getAllFaculty(
            Pageable pageable) {

        return PageResponse.from(
                facultyRepository.findAll(pageable)
                        .map(this::mapToResponse)
        );
    }

    // GET FACULTY BY ID
    @PreAuthorize(
            "@resourceAuthorization.canAccessFaculty(#id)"
    )
    public FacultyResponseDTO getFacultyById(
            @P("id") Long id) {

        Faculty faculty = findFaculty(id);

        return mapToResponse(faculty);
    }

    // UPDATE FACULTY
    @Transactional
    public FacultyResponseDTO updateFaculty(
            Long id,
            FacultyRequestDTO request) {

        Faculty faculty = findFaculty(id);

        // CHECK DUPLICATE EMAIL
        if (facultyRepository.existsByEmailAndIdNot(
                request.email(), id)) {

            throw new DuplicateResourceException(
                    "Faculty email already exists"
            );
        }

        // CHECK DUPLICATE EMPLOYEE CODE
        if (facultyRepository.existsByEmployeeCodeAndIdNot(
                request.employeeCode(), id)) {

            throw new DuplicateResourceException(
                    "Employee code already exists"
            );
        }

        Department department =
                findDepartment(request.departmentId());

        // VALIDATE DEPARTMENT CHANGE
        if (!faculty.getDepartment().getId()
                .equals(department.getId())
                && courseRepository.existsByFaculty_Id(id)) {

            throw new BusinessValidationException(
                    "Reassign faculty courses before changing department"
            );
        }

        faculty.setName(request.name());
        faculty.setEmail(request.email());
        faculty.setEmployeeCode(request.employeeCode());
        faculty.setPhoneNumber(request.phoneNumber());
        faculty.setDesignation(request.designation());
        faculty.setDepartment(department);

        // Hibernate Dirty Checking
        return mapToResponse(faculty);
    }

    // DELETE FACULTY
    @Transactional
    public void deleteFaculty(Long id) {

        Faculty faculty = findFaculty(id);

        if (courseRepository.existsByFaculty_Id(id)) {

            throw new BusinessValidationException(
                    "Reassign faculty courses before deleting faculty"
            );
        }

        facultyRepository.delete(faculty);
    }

    // GET FACULTY BY DEPARTMENT
    public PageResponse<FacultyResponseDTO> getFacultyByDepartment(
            Long departmentId,
            Pageable pageable) {

        findDepartment(departmentId);

        return PageResponse.from(
                facultyRepository
                        .findByDepartment_Id(
                                departmentId, pageable)
                        .map(this::mapToResponse)
        );
    }

    // SEARCH FACULTY BY NAME
    public PageResponse<FacultyResponseDTO> searchFaculty(
            String name,
            Pageable pageable) {

        return PageResponse.from(
                facultyRepository
                        .findByNameContainingIgnoreCase(
                                name, pageable)
                        .map(this::mapToResponse)
        );
    }

    // FIND FACULTY
    private Faculty findFaculty(Long id) {

        return facultyRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Faculty not found with ID: " + id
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

    // ENTITY TO RESPONSE DTO MAPPING
    private FacultyResponseDTO mapToResponse(Faculty faculty) {

        Department department = faculty.getDepartment();

        return new FacultyResponseDTO(
                faculty.getId(),
                faculty.getName(),
                faculty.getEmail(),
                faculty.getEmployeeCode(),
                faculty.getPhoneNumber(),
                faculty.getDesignation(),
                department.getId(),
                department.getName(),
                department.getCode()
        );
    }
}