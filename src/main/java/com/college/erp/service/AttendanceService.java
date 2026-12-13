package com.college.erp.service;

import com.college.erp.dto.*;
import com.college.erp.entity.Attendance;
import com.college.erp.entity.Enrollment;
import com.college.erp.enums.AttendanceStatus;
import com.college.erp.enums.EnrollmentStatus;
import com.college.erp.enums.Role;
import com.college.erp.exception.*;
import com.college.erp.repository.*;
import com.college.erp.security.CurrentUser;
import com.college.erp.security.CurrentUserService;
import com.college.erp.util.SecurePageable;

import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CurrentUserService currentUserService;
    private final CourseRepository courseRepository;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            EnrollmentRepository enrollmentRepository,
            CurrentUserService currentUserService,
            CourseRepository courseRepository) {

        this.attendanceRepository = attendanceRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.currentUserService = currentUserService;
        this.courseRepository = courseRepository;
    }

    // MARK ATTENDANCE

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public AttendanceResponseDTO markAttendance(
            AttendanceRequestDTO request) {

        Enrollment enrollment = enrollmentRepository
                .findById(request.enrollmentId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Enrollment not found"
                        )
                );

        validateCourseAccess(
                enrollment.getCourse().getId()
        );

        if (enrollment.getStatus() != EnrollmentStatus.ENROLLED) {

            throw new BusinessValidationException(
                    "Student is not actively enrolled"
            );
        }

        if (request.attendanceDate()
                .isBefore(enrollment.getEnrollmentDate())) {

            throw new BusinessValidationException(
                    "Attendance date cannot be before enrollment date"
            );
        }

        if (attendanceRepository
                .existsByEnrollment_IdAndAttendanceDate(
                        request.enrollmentId(),
                        request.attendanceDate())) {

            throw new DuplicateResourceException(
                    "Attendance already marked for this date"
            );
        }

        Attendance attendance = new Attendance(
                enrollment,
                request.attendanceDate(),
                request.status()
        );

        return mapToResponse(
                attendanceRepository.save(attendance)
        );
    }

    // UPDATE ATTENDANCE

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public AttendanceResponseDTO updateAttendance(
            Long id,
            AttendanceUpdateDTO request) {

        Attendance attendance = attendanceRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Attendance not found"
                        )
                );

        validateCourseAccess(
                attendance.getEnrollment()
                        .getCourse()
                        .getId()
        );

        attendance.setStatus(request.status());

        return mapToResponse(attendance);
    }

    // VIEW COURSE ATTENDANCE

    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public PageResponse<AttendanceResponseDTO> getCourseAttendance(
            Long courseId,
            Pageable pageable) {

        validateCourseAccess(courseId);

        Pageable safePageable = sanitize(pageable);

        CurrentUser user = currentUserService.getCurrentUser();

        if (user.role() == Role.ADMIN) {

            return PageResponse.from(
                    attendanceRepository
                            .findByEnrollment_Course_Id(
                                    courseId,
                                    safePageable
                            )
                            .map(this::mapToResponse)
            );
        }

        return PageResponse.from(
                attendanceRepository
                        .findByEnrollment_Course_IdAndEnrollment_Course_Faculty_Id(
                                courseId,
                                user.facultyId(),
                                safePageable
                        )
                        .map(this::mapToResponse)
        );
    }

    // STUDENT OWN ATTENDANCE

    @PreAuthorize("hasRole('STUDENT')")
    public PageResponse<AttendanceResponseDTO> getMyAttendance(
            Pageable pageable) {

        Long studentId =
                currentUserService.getCurrentStudentId();

        return PageResponse.from(
                attendanceRepository
                        .findByEnrollment_Student_Id(
                                studentId,
                                sanitize(pageable)
                        )
                        .map(this::mapToResponse)
        );
    }

    // STUDENT ATTENDANCE PERCENTAGE

    @PreAuthorize("hasRole('STUDENT')")
    public AttendanceSummaryDTO getMyAttendanceSummary(
            Long courseId) {

        Long studentId =
                currentUserService.getCurrentStudentId();

        if (!enrollmentRepository
                .existsByStudent_IdAndCourse_Id(
                        studentId, courseId)) {

            throw new AccessDeniedException(
                    "Course is not available to this student"
            );
        }

        long total = attendanceRepository
                .countByEnrollment_Student_IdAndEnrollment_Course_Id(
                        studentId,
                        courseId
                );

        long present = attendanceRepository
                .countByEnrollment_Student_IdAndEnrollment_Course_IdAndStatus(
                        studentId,
                        courseId,
                        AttendanceStatus.PRESENT
                );

        long absent = total - present;

        double percentage = total == 0
                ? 0.0
                : Math.round((present * 100.0 / total) * 100.0)
                / 100.0;

        return new AttendanceSummaryDTO(
                courseId,
                total,
                present,
                absent,
                percentage
        );
    }

    // COURSE OWNERSHIP VALIDATION

    private void validateCourseAccess(Long courseId) {

        CurrentUser user = currentUserService.getCurrentUser();

        if (user.role() == Role.ADMIN) {

            if (!courseRepository.existsById(courseId)) {

                throw new ResourceNotFoundException(
                        "Course not found"
                );
            }

            return;
        }

        if (user.role() != Role.FACULTY
                || Objects.isNull(user.facultyId())
                || !courseRepository.existsByIdAndFaculty_Id(
                courseId, user.facultyId())) {

            throw new AccessDeniedException(
                    "Course is not assigned to you"
            );
        }
    }

    private Pageable sanitize(Pageable pageable) {

        return SecurePageable.sanitize(
                pageable,
                Set.of("id", "attendanceDate", "status")
        );
    }

    private AttendanceResponseDTO mapToResponse(
            Attendance attendance) {

        Enrollment enrollment = attendance.getEnrollment();

        return new AttendanceResponseDTO(
                attendance.getId(),
                enrollment.getId(),
                enrollment.getStudent().getId(),
                enrollment.getStudent().getName(),
                enrollment.getCourse().getId(),
                enrollment.getCourse().getName(),
                attendance.getAttendanceDate(),
                attendance.getStatus()
        );
    }
}