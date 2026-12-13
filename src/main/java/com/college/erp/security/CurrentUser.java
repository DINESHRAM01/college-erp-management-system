package com.college.erp.security;

import com.college.erp.enums.Role;

public record CurrentUser(

        Long userId,

        String email,

        Role role,

        Long studentId,

        Long facultyId

) {
}