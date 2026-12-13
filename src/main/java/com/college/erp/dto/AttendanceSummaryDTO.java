package com.college.erp.dto;

public record AttendanceSummaryDTO(

        Long courseId,
        long totalClasses,
        long presentClasses,
        long absentClasses,
        double attendancePercentage

) {
}
