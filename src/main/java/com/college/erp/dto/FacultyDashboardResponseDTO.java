package com.college.erp.dto;

public record FacultyDashboardResponseDTO(

        FacultyResponseDTO profile,

        long assignedCourses,

        long activeEnrollments,

        long uniqueStudents

) {
}