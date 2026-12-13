package com.college.erp.dto;

import jakarta.validation.constraints.*;

public record MarksUpdateDTO(

        @NotNull
        @Min(0)
        Integer obtainedMarks,

        @NotNull
        @Min(1)
        @Max(100)
        Integer maximumMarks

) {
}