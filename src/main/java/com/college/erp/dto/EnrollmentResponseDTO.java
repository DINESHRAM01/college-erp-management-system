package com.college.erp.dto;

import com.college.erp.enums.EnrollmentStatus;

import java.time.LocalDate;

public record EnrollmentResponseDTO(

        Long id,

        Long studentId,
        String studentName,
        String registerNumber,

        Long courseId,
        String courseName,
        String courseCode,

        LocalDate enrollmentDate,
        EnrollmentStatus status

) {
}