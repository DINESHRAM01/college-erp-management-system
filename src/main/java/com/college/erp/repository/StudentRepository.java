package com.college.erp.repository;

import com.college.erp.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.Optional;

public interface StudentRepository
        extends JpaRepository<Student, Long> {

    boolean existsByEmail(String email);

    boolean existsByRegisterNumber(String registerNumber);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByRegisterNumberAndIdNot(
            String registerNumber, Long id);

    @Override
    @EntityGraph(attributePaths = "department")
    List<Student> findAll();

    @Override
    @EntityGraph(attributePaths = "department")
    Optional<Student> findById(Long id);

    @EntityGraph(attributePaths = "department")
    List<Student> findByDepartment_Id(Long departmentId);
}