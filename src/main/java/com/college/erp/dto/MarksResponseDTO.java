package com.college.erp.dto;

import com.college.erp.enums.ExamType;

public record MarksResponseDTO(

        Long id,
        Long enrollmentId,
        Long studentId,
        String studentName,
        Long courseId,
        String courseName,
        ExamType examType,
        Integer obtainedMarks,
        Integer maximumMarks,
        double percentage,
        String grade,
        String result

) {
}