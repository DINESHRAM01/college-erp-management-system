package com.college.erp.service;

import com.college.erp.dto.EnrollmentRequestDTO;
import com.college.erp.dto.EnrollmentResponseDTO;
import com.college.erp.dto.PageResponse;

import com.college.erp.entity.Enrollment;
import com.college.erp.entity.Student;
import com.college.erp.entity.Course;

import com.college.erp.enums.EnrollmentStatus;

import com.college.erp.repository.EnrollmentRepository;
import com.college.erp.repository.StudentRepository;
import com.college.erp.repository.CourseRepository;

import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.exception.DuplicateResourceException;
import com.college.erp.exception.BusinessValidationException;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            StudentRepository studentRepository,
            CourseRepository courseRepository) {

        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    // ENROLL STUDENT
    @Transactional
    public EnrollmentResponseDTO enrollStudent(
            EnrollmentRequestDTO request) {

        Student student =
                findStudent(request.studentId());

        Course course =
                findCourse(request.courseId());

        validateEligibility(student, course);

        if (enrollmentRepository
                .existsByStudent_IdAndCourse_Id(
                        request.studentId(),
                        request.courseId())) {

            throw new DuplicateResourceException(
                    "Enrollment already exists for this student and course"
            );
        }

        Enrollment enrollment =
                new Enrollment(student, course);

        Enrollment savedEnrollment =
                enrollmentRepository.save(enrollment);

        return mapToResponse(savedEnrollment);
    }

    // GET ALL ENROLLMENTS
    public PageResponse<EnrollmentResponseDTO>
    getAllEnrollments(Pageable pageable) {

        return PageResponse.from(
                enrollmentRepository.findAll(pageable)
                        .map(this::mapToResponse)
        );
    }

    // GET ENROLLMENT BY ID
    public EnrollmentResponseDTO getEnrollmentById(
            Long id) {

        return mapToResponse(findEnrollment(id));
    }

    // GET ENROLLMENTS BY STUDENT
    public PageResponse<EnrollmentResponseDTO>
    getEnrollmentsByStudent(
            Long studentId,
            Pageable pageable) {

        findStudent(studentId);

        return PageResponse.from(
                enrollmentRepository
                        .findByStudent_Id(
                                studentId, pageable)
                        .map(this::mapToResponse)
        );
    }

    // GET ENROLLMENTS BY COURSE
    public PageResponse<EnrollmentResponseDTO>
    getEnrollmentsByCourse(
            Long courseId,
            Pageable pageable) {

        findCourse(courseId);

        return PageResponse.from(
                enrollmentRepository
                        .findByCourse_Id(
                                courseId, pageable)
                        .map(this::mapToResponse)
        );
    }

    // CANCEL ENROLLMENT
    @Transactional
    public EnrollmentResponseDTO cancelEnrollment(
            Long id) {

        Enrollment enrollment = findEnrollment(id);

        if (enrollment.getStatus()
                == EnrollmentStatus.COMPLETED) {

            throw new BusinessValidationException(
                    "Completed enrollment cannot be cancelled"
            );
        }

        enrollment.setStatus(
                EnrollmentStatus.CANCELLED
        );

        return mapToResponse(enrollment);
    }

    // REACTIVATE ENROLLMENT
    @Transactional
    public EnrollmentResponseDTO reactivateEnrollment(
            Long id) {

        Enrollment enrollment = findEnrollment(id);

        if (enrollment.getStatus()
                == EnrollmentStatus.COMPLETED) {

            throw new BusinessValidationException(
                    "Completed enrollment cannot be reactivated"
            );
        }

        if (enrollment.getStatus()
                == EnrollmentStatus.ENROLLED) {

            return mapToResponse(enrollment);
        }

        validateEligibility(
                enrollment.getStudent(),
                enrollment.getCourse()
        );

        enrollment.setStatus(
                EnrollmentStatus.ENROLLED
        );

        return mapToResponse(enrollment);
    }

    // BUSINESS VALIDATION
    private void validateEligibility(
            Student student,
            Course course) {

        if (!student.getDepartment().getId()
                .equals(course.getDepartment().getId())) {

            throw new BusinessValidationException(
                    "Student and course must belong to the same department"
            );
        }

        int courseYear =
                (course.getSemester() + 1) / 2;

        if (!student.getYear().equals(courseYear)) {

            throw new BusinessValidationException(
                    "Course semester does not match student's academic year"
            );
        }
    }

    // FIND STUDENT
    private Student findStudent(Long id) {

        return studentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student not found with ID: " + id
                        )
                );
    }

    // FIND COURSE
    private Course findCourse(Long id) {

        return courseRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found with ID: " + id
                        )
                );
    }

    // FIND ENROLLMENT
    private Enrollment findEnrollment(Long id) {

        return enrollmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Enrollment not found with ID: " + id
                        )
                );
    }

    // ENTITY TO DTO MAPPING
    private EnrollmentResponseDTO mapToResponse(
            Enrollment enrollment) {

        Student student = enrollment.getStudent();
        Course course = enrollment.getCourse();

        return new EnrollmentResponseDTO(
                enrollment.getId(),

                student.getId(),
                student.getName(),
                student.getRegisterNumber(),

                course.getId(),
                course.getName(),
                course.getCode(),

                enrollment.getEnrollmentDate(),
                enrollment.getStatus()
        );
    }
}