package com.college.erp.repository;

import com.college.erp.entity.User;
import com.college.erp.enums.Role;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByStudent_Id(Long studentId);

    boolean existsByFaculty_Id(Long facultyId);

    boolean existsByRole(Role role);

    @Override
    @EntityGraph(attributePaths = {
            "student",
            "faculty"
    })
    Page<User> findAll(Pageable pageable);
}