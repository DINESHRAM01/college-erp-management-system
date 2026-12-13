package com.college.erp.service;

import com.college.erp.dto.*;
import com.college.erp.entity.Marks;
import com.college.erp.entity.Enrollment;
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

import java.util.Set;

@Service
@Transactional(readOnly = true)
public class MarksService {

    private final MarksRepository marksRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final CurrentUserService currentUserService;

    public MarksService(
            MarksRepository marksRepository,
            EnrollmentRepository enrollmentRepository,
            CourseRepository courseRepository,
            CurrentUserService currentUserService) {

        this.marksRepository = marksRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.currentUserService = currentUserService;
    }

    // ADD MARKS

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public MarksResponseDTO addMarks(
            MarksRequestDTO request) {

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

        if (enrollment.getStatus()
                != EnrollmentStatus.ENROLLED) {

            throw new BusinessValidationException(
                    "Student is not actively enrolled"
            );
        }

        validateMarks(
                request.obtainedMarks(),
                request.maximumMarks()
        );

        if (marksRepository.existsByEnrollment_IdAndExamType(
                request.enrollmentId(),
                request.examType())) {

            throw new DuplicateResourceException(
                    "Marks already entered for this exam"
            );
        }

        Marks marks = new Marks(
                enrollment,
                request.examType(),
                request.obtainedMarks(),
                request.maximumMarks()
        );

        return mapToResponse(
                marksRepository.save(marks)
        );
    }

    // UPDATE MARKS

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public MarksResponseDTO updateMarks(
            Long id,
            MarksUpdateDTO request) {

        Marks marks = marksRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Marks not found"
                        )
                );

        validateCourseAccess(
                marks.getEnrollment().getCourse().getId()
        );

        validateMarks(
                request.obtainedMarks(),
                request.maximumMarks()
        );

        marks.setObtainedMarks(request.obtainedMarks());
        marks.setMaximumMarks(request.maximumMarks());

        return mapToResponse(marks);
    }

    // VIEW COURSE MARKS

    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public PageResponse<MarksResponseDTO> getCourseMarks(
            Long courseId,
            Pageable pageable) {

        validateCourseAccess(courseId);

        CurrentUser user =
                currentUserService.getCurrentUser();

        Pageable safePageable = sanitize(pageable);

        if (user.role() == Role.ADMIN) {

            return PageResponse.from(
                    marksRepository
                            .findByEnrollment_Course_Id(
                                    courseId,
                                    safePageable
                            )
                            .map(this::mapToResponse)
            );
        }

        return PageResponse.from(
                marksRepository
                        .findByEnrollment_Course_IdAndEnrollment_Course_Faculty_Id(
                                courseId,
                                user.facultyId(),
                                safePageable
                        )
                        .map(this::mapToResponse)
        );
    }

    // STUDENT OWN MARKS

    @PreAuthorize("hasRole('STUDENT')")
    public PageResponse<MarksResponseDTO> getMyMarks(
            Pageable pageable) {

        Long studentId =
                currentUserService.getCurrentStudentId();

        return PageResponse.from(
                marksRepository
                        .findByEnrollment_Student_Id(
                                studentId,
                                sanitize(pageable)
                        )
                        .map(this::mapToResponse)
        );
    }

    // MARKS VALIDATION

    private void validateMarks(
            Integer obtained,
            Integer maximum) {

        if (obtained == null || maximum == null
                || obtained < 0
                || maximum < 1
                || maximum > 100
                || obtained > maximum) {

            throw new BusinessValidationException(
                    "Invalid obtained or maximum marks"
            );
        }
    }

    // COURSE OWNERSHIP VALIDATION

    private void validateCourseAccess(Long courseId) {

        CurrentUser user =
                currentUserService.getCurrentUser();

        if (user.role() == Role.ADMIN) {

            if (!courseRepository.existsById(courseId)) {

                throw new ResourceNotFoundException(
                        "Course not found"
                );
            }

            return;
        }

        if (user.role() != Role.FACULTY
                || user.facultyId() == null
                || !courseRepository.existsByIdAndFaculty_Id(
                courseId, user.facultyId())) {

            throw new AccessDeniedException(
                    "Course is not assigned to you"
            );
        }
    }

    // GRADE CALCULATION

    private String calculateGrade(double percentage) {

        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";

        return "F";
    }

    private Pageable sanitize(Pageable pageable) {

        return SecurePageable.sanitize(
                pageable,
                Set.of(
                        "id",
                        "examType",
                        "obtainedMarks",
                        "maximumMarks"
                )
        );
    }

    // ENTITY TO DTO

    private MarksResponseDTO mapToResponse(Marks marks) {

        Enrollment enrollment = marks.getEnrollment();

        double percentage =
                marks.getObtainedMarks() * 100.0
                        / marks.getMaximumMarks();

        String grade = calculateGrade(percentage);

        String result = percentage >= 50
                ? "PASS"
                : "FAIL";

        return new MarksResponseDTO(
                marks.getId(),
                enrollment.getId(),
                enrollment.getStudent().getId(),
                enrollment.getStudent().getName(),
                enrollment.getCourse().getId(),
                enrollment.getCourse().getName(),
                marks.getExamType(),
                marks.getObtainedMarks(),
                marks.getMaximumMarks(),
                Math.round(percentage * 100.0) / 100.0,
                grade,
                result
        );
    }
}