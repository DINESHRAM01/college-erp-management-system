package com.college.erp.dto;

public record TokenResponseDTO(

        String accessToken,

        String tokenType,

        long expiresIn

) {
}