package com.college.erp.repository;

import com.college.erp.entity.Faculty;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface FacultyRepository
        extends JpaRepository<Faculty, Long> {

    boolean existsByEmail(String email);

    boolean existsByEmployeeCode(String employeeCode);

    boolean existsByEmailAndIdNot(
            String email, Long id);

    boolean existsByEmployeeCodeAndIdNot(
            String employeeCode, Long id);

    @Override
    @EntityGraph(attributePaths = "department")
    Optional<Faculty> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "department")
    Page<Faculty> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "department")
    Page<Faculty> findByDepartment_Id(
            Long departmentId,
            Pageable pageable);

    @EntityGraph(attributePaths = "department")
    Page<Faculty> findByNameContainingIgnoreCase(
            String name,
            Pageable pageable);
}