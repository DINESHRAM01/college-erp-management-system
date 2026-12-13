package com.college.erp.repository;

import com.college.erp.entity.Marks;
import com.college.erp.enums.ExamType;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MarksRepository
        extends JpaRepository<Marks, Long> {

    boolean existsByEnrollment_IdAndExamType(
            Long enrollmentId,
            ExamType examType
    );

    @EntityGraph(attributePaths = {
            "enrollment",
            "enrollment.student",
            "enrollment.course"
    })
    Page<Marks> findByEnrollment_Student_Id(
            Long studentId,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {
            "enrollment",
            "enrollment.student",
            "enrollment.course"
    })
    Page<Marks> findByEnrollment_Course_Id(
            Long courseId,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {
            "enrollment",
            "enrollment.student",
            "enrollment.course"
    })
    Page<Marks> findByEnrollment_Course_IdAndEnrollment_Course_Faculty_Id(
            Long courseId,
            Long facultyId,
            Pageable pageable
    );
}