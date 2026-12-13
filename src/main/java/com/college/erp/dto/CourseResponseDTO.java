package com.college.erp.dto;

public record CourseResponseDTO(

        Long id,
        String name,
        String code,
        Integer credits,
        Integer semester,

        Long departmentId,
        String departmentName,
        String departmentCode,

        Long facultyId,
        String facultyName

) {
}
