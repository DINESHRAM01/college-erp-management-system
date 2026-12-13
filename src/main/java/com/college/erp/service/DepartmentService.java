package com.college.erp.service;

import com.college.erp.dto.DepartmentRequestDTO;
import com.college.erp.dto.DepartmentResponseDTO;
import com.college.erp.entity.Department;

import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.exception.DuplicateResourceException;

import com.college.erp.repository.DepartmentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DepartmentService {

    private final DepartmentRepository repository;

    public DepartmentService(
            DepartmentRepository repository) {

        this.repository = repository;
    }

    // CREATE
    @Transactional
    public DepartmentResponseDTO createDepartment(
            DepartmentRequestDTO request) {

        if (repository.existsByCode(request.code())) {

            throw new DuplicateResourceException(
                    "Department code already exists: "
                            + request.code()
            );
        }

        if (repository.existsByName(request.name())) {

            throw new DuplicateResourceException(
                    "Department name already exists: "
                            + request.name()
            );
        }

        Department department = new Department(
                request.name(),
                request.code()
        );

        Department saved = repository.save(department);

        return mapToResponse(saved);
    }

    // GET ALL
    public List<DepartmentResponseDTO> getAllDepartments() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET BY ID
    public DepartmentResponseDTO getDepartmentById(Long id) {

        return mapToResponse(findDepartment(id));
    }

    // UPDATE
    @Transactional
    public DepartmentResponseDTO updateDepartment(
            Long id,
            DepartmentRequestDTO request) {

        Department department = findDepartment(id);

        if (!department.getCode().equals(request.code())
                && repository.existsByCode(request.code())) {

            throw new DuplicateResourceException(
                    "Department code already exists: "
                            + request.code()
            );
        }

        if (!department.getName().equals(request.name())
                && repository.existsByName(request.name())) {

            throw new DuplicateResourceException(
                    "Department name already exists: "
                            + request.name()
            );
        }

        department.setName(request.name());
        department.setCode(request.code());

        return mapToResponse(department);
    }

    // DELETE
    @Transactional
    public void deleteDepartment(Long id) {

        Department department = findDepartment(id);

        repository.delete(department);
    }

    // FIND DEPARTMENT
    private Department findDepartment(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Department not found with ID: " + id
                        )
                );
    }

    // ENTITY TO DTO
    private DepartmentResponseDTO mapToResponse(
            Department department) {

        return new DepartmentResponseDTO(
                department.getId(),
                department.getName(),
                department.getCode()
        );
    }
}