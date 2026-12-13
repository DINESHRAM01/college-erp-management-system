package com.college.erp.dto;

import com.college.erp.enums.AttendanceStatus;
import java.time.LocalDate;

public record AttendanceResponseDTO(

        Long id,
        Long enrollmentId,
        Long studentId,
        String studentName,
        Long courseId,
        String courseName,
        LocalDate attendanceDate,
        AttendanceStatus status

) {
}