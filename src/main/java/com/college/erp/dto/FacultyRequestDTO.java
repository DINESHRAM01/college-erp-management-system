package com.college.erp.dto;

import com.college.erp.enums.Designation;
import jakarta.validation.constraints.*;

public record FacultyRequestDTO(

        @NotBlank(message = "Faculty name is required")
        @Size(max = 100)
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email address")
        @Size(max = 150)
        String email,

        @NotBlank(message = "Employee code is required")
        @Size(max = 30)
        String employeeCode,

        @NotBlank(message = "Phone number is required")
        @Pattern(
                regexp = "^[6-9][0-9]{9}$",
                message = "Enter a valid 10-digit mobile number"
        )
        String phoneNumber,

        @NotNull(message = "Designation is required")
        Designation designation,

        @NotNull(message = "Department ID is required")
        @Positive(message = "Department ID must be positive")
        Long departmentId

) {
}