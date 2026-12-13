package com.college.erp.repository;

import com.college.erp.entity.Course;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface CourseRepository
        extends JpaRepository<Course, Long> {

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);

    boolean existsByFaculty_Id(Long facultyId);

    @Override
    @EntityGraph(attributePaths = {
            "department", "faculty"
    })
    Optional<Course> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {
            "department", "faculty"
    })
    Page<Course> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {
            "department", "faculty"
    })
    @Query("""
        SELECT c FROM Course c
        WHERE (:departmentId IS NULL
               OR c.department.id = :departmentId)
          AND (:facultyId IS NULL
               OR c.faculty.id = :facultyId)
          AND (:semester IS NULL
               OR c.semester = :semester)
        """)
    Page<Course> searchCourses(
            @Param("departmentId") Long departmentId,
            @Param("facultyId") Long facultyId,
            @Param("semester") Integer semester,
            Pageable pageable
    );
    @EntityGraph(attributePaths = {"department", "faculty"})
    Page<Course> findByFaculty_Id(
            Long facultyId,
            Pageable pageable
    );

    boolean existsByIdAndFaculty_Id(
            Long courseId,
            Long facultyId
    );

    long countByFaculty_Id(Long facultyId);




}