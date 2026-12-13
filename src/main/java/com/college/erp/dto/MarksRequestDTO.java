package com.college.erp.dto;

import com.college.erp.enums.ExamType;
import jakarta.validation.constraints.*;

public record MarksRequestDTO(

        @NotNull
        @Positive
        Long enrollmentId,

        @NotNull
        ExamType examType,

        @NotNull
        @Min(0)
        Integer obtainedMarks,

        @NotNull
        @Min(1)
        @Max(100)
        Integer maximumMarks

) {
}