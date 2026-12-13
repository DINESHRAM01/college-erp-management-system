package com.college.erp.dto;

import jakarta.validation.constraints.*;

public record StudentRequestDTO(

        @NotBlank(message = "Student name is required")
        @Size(max = 100)
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email address")
        @Size(max = 150)
        String email,

        @NotBlank(message = "Register number is required")
        @Size(max = 30)
        String registerNumber,

        @NotNull(message = "Academic year is required")
        @Min(value = 1, message = "Minimum year is 1")
        @Max(value = 4, message = "Maximum year is 4")
        Integer year,

        @NotNull(message = "Department ID is required")
        @Positive(message = "Department ID must be positive")
        Long departmentId

) {
}