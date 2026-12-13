package com.college.erp.dto;

public record StudentCourseResponseDTO(

        Long courseId,

        String courseName,

        String courseCode,

        Integer credits,

        Integer semester

) {
}