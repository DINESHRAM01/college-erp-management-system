package com.college.erp.dto;

import com.college.erp.enums.AttendanceStatus;
import jakarta.validation.constraints.NotNull;

public record AttendanceUpdateDTO(

        @NotNull
        AttendanceStatus status

) {
}