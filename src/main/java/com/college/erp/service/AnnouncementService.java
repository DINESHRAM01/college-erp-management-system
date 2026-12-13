package com.college.erp.service;

import com.college.erp.dto.*;
import com.college.erp.entity.Announcement;
import com.college.erp.entity.User;
import com.college.erp.enums.Role;
import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.repository.AnnouncementRepository;
import com.college.erp.repository.UserRepository;
import com.college.erp.security.CurrentUser;
import com.college.erp.security.CurrentUserService;
import com.college.erp.util.SecurePageable;

import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional(readOnly = true)
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    public AnnouncementService(
            AnnouncementRepository announcementRepository,
            UserRepository userRepository,
            CurrentUserService currentUserService) {

        this.announcementRepository = announcementRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
    }

    // CREATE ANNOUNCEMENT

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public AnnouncementResponseDTO createAnnouncement(
            AnnouncementRequestDTO request) {

        CurrentUser currentUser = requireAdmin();

        User admin = userRepository
                .findById(currentUser.userId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Admin account not found"
                        )
                );

        Announcement announcement = new Announcement(
                request.title(),
                request.message(),
                admin
        );

        return mapToResponse(
                announcementRepository.save(announcement)
        );
    }

    // VIEW ALL ANNOUNCEMENTS

    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public PageResponse<AnnouncementResponseDTO>
    getAllAnnouncements(Pageable pageable) {

        currentUserService.getCurrentUser();

        Pageable safePageable = SecurePageable.sanitize(
                pageable,
                Set.of("id", "title", "createdAt")
        );

        return PageResponse.from(
                announcementRepository
                        .findAll(safePageable)
                        .map(this::mapToResponse)
        );
    }

    // VIEW SINGLE ANNOUNCEMENT

    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public AnnouncementResponseDTO getAnnouncementById(
            Long id) {

        currentUserService.getCurrentUser();

        return mapToResponse(findAnnouncement(id));
    }

    // UPDATE ANNOUNCEMENT

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public AnnouncementResponseDTO updateAnnouncement(
            Long id,
            AnnouncementRequestDTO request) {

        requireAdmin();

        Announcement announcement = findAnnouncement(id);

        announcement.setTitle(request.title());
        announcement.setMessage(request.message());

        return mapToResponse(announcement);
    }

    // DELETE ANNOUNCEMENT

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteAnnouncement(Long id) {

        requireAdmin();

        announcementRepository.delete(
                findAnnouncement(id)
        );
    }

    private CurrentUser requireAdmin() {

        CurrentUser user =
                currentUserService.getCurrentUser();

        if (user.role() != Role.ADMIN) {

            throw new AccessDeniedException(
                    "Admin access required"
            );
        }

        return user;
    }

    private Announcement findAnnouncement(Long id) {

        return announcementRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Announcement not found"
                        )
                );
    }

    private AnnouncementResponseDTO mapToResponse(
            Announcement announcement) {

        return new AnnouncementResponseDTO(
                announcement.getId(),
                announcement.getTitle(),
                announcement.getMessage(),
                announcement.getCreatedAt(),
                "Admin"
        );
    }
}