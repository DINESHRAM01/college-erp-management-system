package com.college.erp.dto;

import java.time.Instant;

public record AnnouncementResponseDTO(

        Long id,
        String title,
        String message,
        Instant createdAt,
        String postedBy

) {
}