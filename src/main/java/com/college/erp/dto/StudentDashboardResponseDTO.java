package com.college.erp.dto;

public record StudentDashboardResponseDTO(

        StudentResponseDTO profile,

        long totalEnrollments,

        long activeCourses,

        long completedCourses,

        long cancelledEnrollments

) {
}