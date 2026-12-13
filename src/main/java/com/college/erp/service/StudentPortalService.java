package com.college.erp.service;

import com.college.erp.dto.*;
import com.college.erp.entity.Course;
import com.college.erp.entity.Enrollment;
import com.college.erp.enums.EnrollmentStatus;
import com.college.erp.repository.EnrollmentRepository;
import com.college.erp.security.CurrentUserService;
import com.college.erp.util.SecurePageable;

import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasRole('STUDENT')")
public class StudentPortalService {

    private final CurrentUserService currentUserService;

    private final StudentService studentService;

    private final EnrollmentRepository enrollmentRepository;

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of(
                    "id",
                    "enrollmentDate",
                    "status",
                    "course.name",
                    "course.code"
            );

    public StudentPortalService(

            CurrentUserService currentUserService,

            StudentService studentService,

            EnrollmentRepository enrollmentRepository) {

        this.currentUserService = currentUserService;

        this.studentService = studentService;

        this.enrollmentRepository = enrollmentRepository;
    }

    // GET OWN PROFILE

    public StudentResponseDTO getMyProfile() {

        Long studentId =
                currentUserService.getCurrentStudentId();

        return studentService.getStudentById(studentId);
    }

    // GET OWN ENROLLMENTS

    public PageResponse<EnrollmentResponseDTO>
    getMyEnrollments(Pageable pageable) {

        Long studentId =
                currentUserService.getCurrentStudentId();

        Pageable securePageable =
                SecurePageable.sanitize(
                        pageable,
                        ALLOWED_SORT_FIELDS
                );

        return PageResponse.from(

                enrollmentRepository
                        .findByStudent_Id(
                                studentId,
                                securePageable
                        )
                        .map(this::mapToEnrollmentResponse)
        );
    }

    // GET CURRENTLY ENROLLED COURSES

    public PageResponse<StudentCourseResponseDTO>
    getMyCourses(Pageable pageable) {

        Long studentId =
                currentUserService.getCurrentStudentId();

        Pageable securePageable =
                SecurePageable.sanitize(
                        pageable,
                        ALLOWED_SORT_FIELDS
                );

        return PageResponse.from(

                enrollmentRepository
                        .findByStudent_IdAndStatus(

                                studentId,

                                EnrollmentStatus.ENROLLED,

                                securePageable
                        )
                        .map(enrollment ->
                                mapToCourseResponse(
                                        enrollment.getCourse()
                                )
                        )
        );
    }

    // GET STUDENT DASHBOARD

    public StudentDashboardResponseDTO getMyDashboard() {

        Long studentId =
                currentUserService.getCurrentStudentId();

        StudentResponseDTO profile =
                studentService.getStudentById(studentId);

        long totalEnrollments =
                enrollmentRepository
                        .countByStudent_Id(studentId);

        long activeCourses =
                enrollmentRepository
                        .countByStudent_IdAndStatus(

                                studentId,

                                EnrollmentStatus.ENROLLED
                        );

        long completedCourses =
                enrollmentRepository
                        .countByStudent_IdAndStatus(

                                studentId,

                                EnrollmentStatus.COMPLETED
                        );

        long cancelledEnrollments =
                enrollmentRepository
                        .countByStudent_IdAndStatus(

                                studentId,

                                EnrollmentStatus.CANCELLED
                        );

        return new StudentDashboardResponseDTO(

                profile,

                totalEnrollments,

                activeCourses,

                completedCourses,

                cancelledEnrollments
        );
    }

    // MAP ENROLLMENT ENTITY TO DTO

    private EnrollmentResponseDTO mapToEnrollmentResponse(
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

    // MAP COURSE ENTITY TO DTO

    private StudentCourseResponseDTO mapToCourseResponse(
            Course course) {

        return new StudentCourseResponseDTO(

                course.getId(),

                course.getName(),

                course.getCode(),

                course.getCredits(),

                course.getSemester()
        );
    }
}