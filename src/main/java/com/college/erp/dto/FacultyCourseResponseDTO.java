package com.college.erp.dto;

public record FacultyCourseResponseDTO(

        Long courseId,

        String courseName,

        String courseCode,

        Integer credits,

        Integer semester,

        Long departmentId,

        String departmentName

) {
}