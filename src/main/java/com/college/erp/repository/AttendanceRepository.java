package com.college.erp.repository;

import com.college.erp.entity.Attendance;
import com.college.erp.enums.AttendanceStatus;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface AttendanceRepository
        extends JpaRepository<Attendance, Long> {

    boolean existsByEnrollment_IdAndAttendanceDate(
            Long enrollmentId,
            LocalDate attendanceDate
    );

    @EntityGraph(attributePaths = {
            "enrollment",
            "enrollment.student",
            "enrollment.course"
    })
    Page<Attendance> findByEnrollment_Student_Id(
            Long studentId,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {
            "enrollment",
            "enrollment.student",
            "enrollment.course"
    })
    Page<Attendance> findByEnrollment_Course_Id(
            Long courseId,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {
            "enrollment",
            "enrollment.student",
            "enrollment.course"
    })
    Page<Attendance> findByEnrollment_Course_IdAndEnrollment_Course_Faculty_Id(
            Long courseId,
            Long facultyId,
            Pageable pageable
    );

    long countByEnrollment_Student_IdAndEnrollment_Course_Id(
            Long studentId,
            Long courseId
    );

    long countByEnrollment_Student_IdAndEnrollment_Course_IdAndStatus(
            Long studentId,
            Long courseId,
            AttendanceStatus status
    );
}