package com.college.erp.dto;

import com.college.erp.enums.Designation;

public record FacultyResponseDTO(

        Long id,
        String name,
        String email,
        String employeeCode,
        String phoneNumber,
        Designation designation,
        Long departmentId,
        String departmentName,
        String departmentCode

) {
}