package com.college.erp.dto;

import com.college.erp.enums.Role;

public record CurrentUserResponseDTO(

        Long id,

        String email,

        Role role,

        boolean enabled,

        Long studentId,

        Long facultyId

) {
}