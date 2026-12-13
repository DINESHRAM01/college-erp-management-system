package com.college.erp.dto;

import jakarta.validation.constraints.*;

public record FacultyAccountRequestDTO(

        @NotNull(message = "Faculty ID is required")
        @Positive
        Long facultyId,

        @NotBlank(message = "Password is required")
        @Size(
                min = 12,
                max = 72,
                message = "Password must contain 12 to 72 characters"
        )
        String password

) {
}