package com.college.erp.controller;

import com.college.erp.dto.*;
import com.college.erp.service.AnnouncementService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(
            AnnouncementService announcementService) {

        this.announcementService = announcementService;
    }

    @PostMapping
    public ResponseEntity<AnnouncementResponseDTO>
    createAnnouncement(

            @Valid @RequestBody
            AnnouncementRequestDTO request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        announcementService
                                .createAnnouncement(request)
                );
    }

    @GetMapping
    public PageResponse<AnnouncementResponseDTO>
    getAllAnnouncements(

            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable) {

        return announcementService
                .getAllAnnouncements(pageable);
    }

    @GetMapping("/{id}")
    public AnnouncementResponseDTO getAnnouncementById(
            @PathVariable Long id) {

        return announcementService
                .getAnnouncementById(id);
    }

    @PutMapping("/{id}")
    public AnnouncementResponseDTO updateAnnouncement(
            @PathVariable Long id,

            @Valid @RequestBody
            AnnouncementRequestDTO request) {

        return announcementService
                .updateAnnouncement(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnnouncement(
            @PathVariable Long id) {

        announcementService.deleteAnnouncement(id);

        return ResponseEntity.noContent().build();
    }
}