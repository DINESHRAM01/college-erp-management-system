package com.college.erp.dto;

public record StudentResponseDTO(

        Long id,
        String name,
        String email,
        String registerNumber,
        Integer year,
        Long departmentId,
        String departmentName,
        String departmentCode

) {
}