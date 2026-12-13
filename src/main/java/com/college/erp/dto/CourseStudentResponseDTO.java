package com.college.erp.dto;

import java.time.LocalDate;

public record CourseStudentResponseDTO(

        Long enrollmentId,

        Long studentId,

        String studentName,

        String registerNumber,

        Integer year,

        LocalDate enrollmentDate

) {
}