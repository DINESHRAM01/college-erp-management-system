package com.college.erp.dto;

import jakarta.validation.constraints.*;

public record CourseRequestDTO(

        @NotBlank(message = "Course name is required")
        @Size(max = 150)
        String name,

        @NotBlank(message = "Course code is required")
        @Size(max = 20)
        String code,

        @NotNull(message = "Credits are required")
        @Min(value = 1, message = "Minimum credit is 1")
        @Max(value = 6, message = "Maximum credits is 6")
        Integer credits,

        @NotNull(message = "Semester is required")
        @Min(value = 1)
        @Max(value = 8)
        Integer semester,

        @NotNull(message = "Department ID is required")
        @Positive
        Long departmentId,

        @NotNull(message = "Faculty ID is required")
        @Positive
        Long facultyId

) {
}
