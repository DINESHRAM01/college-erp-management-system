package com.college.erp.repository;

import com.college.erp.entity.Enrollment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.college.erp.enums.EnrollmentStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;

import com.college.erp.enums.EnrollmentStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.college.erp.enums.EnrollmentStatus;

import java.util.Optional;

public interface EnrollmentRepository
        extends JpaRepository<Enrollment, Long> {

    boolean existsByStudent_IdAndCourse_Id(
            Long studentId,
            Long courseId
    );

    @Override
    @EntityGraph(attributePaths = {
            "student", "course"
    })
    Optional<Enrollment> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {
            "student", "course"
    })
    Page<Enrollment> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {
            "student", "course"
    })
    Page<Enrollment> findByStudent_Id(
            Long studentId,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {
            "student", "course"
    })
    Page<Enrollment> findByCourse_Id(
            Long courseId,
            Pageable pageable
    );
    @EntityGraph(attributePaths = {"student", "course"})
    Page<Enrollment> findByStudent_IdAndStatus(
            Long studentId,
            EnrollmentStatus status,
            Pageable pageable
    );

    long countByStudent_Id(Long studentId);

    long countByStudent_IdAndStatus(
            Long studentId,
            EnrollmentStatus status
    );

    @EntityGraph(attributePaths = {"student", "course"})
    Page<Enrollment> findByCourse_IdAndCourse_Faculty_IdAndStatus(
            Long courseId,
            Long facultyId,
            EnrollmentStatus status,
            Pageable pageable
    );

    long countByCourse_Faculty_IdAndStatus(
            Long facultyId,
            EnrollmentStatus status
    );

    @Query("""
    SELECT COUNT(DISTINCT e.student.id)
    FROM Enrollment e
    WHERE e.course.faculty.id = :facultyId
      AND e.status = :status
    """)
    long countDistinctStudentsByFacultyAndStatus(
            @Param("facultyId") Long facultyId,
            @Param("status") EnrollmentStatus status
    );

}