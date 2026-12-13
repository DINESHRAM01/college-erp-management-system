package com.college.erp.dto;

import jakarta.validation.constraints.*;

public record AnnouncementRequestDTO(

        @NotBlank
        @Size(max = 150)
        String title,

        @NotBlank
        @Size(max = 2000)
        String message

) {
}