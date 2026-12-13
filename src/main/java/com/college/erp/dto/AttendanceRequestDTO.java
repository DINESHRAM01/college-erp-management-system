package com.college.erp.dto;

import com.college.erp.enums.AttendanceStatus;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record AttendanceRequestDTO(

        @NotNull
        @Positive
        Long enrollmentId,

        @NotNull
        @PastOrPresent
        LocalDate attendanceDate,

        @NotNull
        AttendanceStatus status

) {
}