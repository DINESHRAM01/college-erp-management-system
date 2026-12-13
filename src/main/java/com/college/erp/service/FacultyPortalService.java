package com.college.erp.service;

import com.college.erp.dto.*;
import com.college.erp.entity.Course;
import com.college.erp.entity.Enrollment;
import com.college.erp.enums.EnrollmentStatus;
import com.college.erp.repository.CourseRepository;
import com.college.erp.repository.EnrollmentRepository;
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
@PreAuthorize("hasRole('FACULTY')")
public class FacultyPortalService {

    private final CurrentUserService currentUserService;
    private final FacultyService facultyService;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public FacultyPortalService(
            CurrentUserService currentUserService,
            FacultyService facultyService,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository) {

        this.currentUserService = currentUserService;
        this.facultyService = facultyService;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public FacultyResponseDTO getMyProfile() {

        return facultyService.getFacultyById(
                currentUserService.getCurrentFacultyId()
        );
    }

    public PageResponse<CourseResponseDTO> getMyCourses(
            Pageable pageable) {

        Long facultyId =
                currentUserService.getCurrentFacultyId();

        Pageable safePageable = SecurePageable.sanitize(
                pageable,
                Set.of("id", "name", "code", "semester")
        );

        return PageResponse.from(
                courseRepository
                        .findByFaculty_Id(facultyId, safePageable)
                        .map(this::mapCourse)
        );
    }

    public PageResponse<EnrollmentResponseDTO> getCourseStudents(
            Long courseId,
            Pageable pageable) {

        Long facultyId =
                currentUserService.getCurrentFacultyId();

        if (!courseRepository.existsByIdAndFaculty_Id(
                courseId, facultyId)) {

            throw new AccessDeniedException(
                    "Course is not assigned to you"
            );
        }

        Pageable safePageable = SecurePageable.sanitize(
                pageable,
                Set.of("id", "enrollmentDate", "student.name")
        );

        return PageResponse.from(
                enrollmentRepository
                        .findByCourse_IdAndCourse_Faculty_IdAndStatus(
                                courseId,
                                facultyId,
                                EnrollmentStatus.ENROLLED,
                                safePageable
                        )
                        .map(this::mapEnrollment)
        );
    }

    private CourseResponseDTO mapCourse(Course course) {

        return new CourseResponseDTO(
                course.getId(),
                course.getName(),
                course.getCode(),
                course.getCredits(),
                course.getSemester(),
                course.getDepartment().getId(),
                course.getDepartment().getName(),
                course.getDepartment().getCode(),
                course.getFaculty().getId(),
                course.getFaculty().getName()
        );
    }

    private EnrollmentResponseDTO mapEnrollment(
            Enrollment enrollment) {

        return new EnrollmentResponseDTO(
                enrollment.getId(),
                enrollment.getStudent().getId(),
                enrollment.getStudent().getName(),
                enrollment.getStudent().getRegisterNumber(),
                enrollment.getCourse().getId(),
                enrollment.getCourse().getName(),
                enrollment.getCourse().getCode(),
                enrollment.getEnrollmentDate(),
                enrollment.getStatus()
        );
    }
}