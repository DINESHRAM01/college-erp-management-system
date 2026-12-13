package com.college.erp.service;

import com.college.erp.dto.CourseRequestDTO;
import com.college.erp.dto.CourseResponseDTO;
import com.college.erp.dto.PageResponse;

import com.college.erp.entity.Course;
import com.college.erp.entity.Department;
import com.college.erp.entity.Faculty;

import com.college.erp.repository.CourseRepository;
import com.college.erp.repository.DepartmentRepository;
import com.college.erp.repository.FacultyRepository;

import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.exception.DuplicateResourceException;
import com.college.erp.exception.BusinessValidationException;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;
    private final DepartmentRepository departmentRepository;
    private final FacultyRepository facultyRepository;

    public CourseService(
            CourseRepository courseRepository,
            DepartmentRepository departmentRepository,
            FacultyRepository facultyRepository) {

        this.courseRepository = courseRepository;
        this.departmentRepository = departmentRepository;
        this.facultyRepository = facultyRepository;
    }

    // CREATE COURSE
    @Transactional
    public CourseResponseDTO createCourse(
            CourseRequestDTO request) {

        if (courseRepository.existsByCode(request.code())) {

            throw new DuplicateResourceException(
                    "Course code already exists"
            );
        }

        Department department =
                findDepartment(request.departmentId());

        Faculty faculty =
                findFaculty(request.facultyId());

        validateFacultyDepartment(department, faculty);

        Course course = new Course(
                request.name(),
                request.code(),
                request.credits(),
                request.semester(),
                department,
                faculty
        );

        return mapToResponse(
                courseRepository.save(course)
        );
    }

    // GET ALL COURSES
    public PageResponse<CourseResponseDTO> getAllCourses(
            Pageable pageable) {

        return PageResponse.from(
                courseRepository.findAll(pageable)
                        .map(this::mapToResponse)
        );
    }

    // GET COURSE BY ID
    public CourseResponseDTO getCourseById(Long id) {

        return mapToResponse(findCourse(id));
    }

    // UPDATE COURSE
    @Transactional
    public CourseResponseDTO updateCourse(
            Long id,
            CourseRequestDTO request) {

        Course course = findCourse(id);

        if (courseRepository.existsByCodeAndIdNot(
                request.code(), id)) {

            throw new DuplicateResourceException(
                    "Course code already exists"
            );
        }

        Department department =
                findDepartment(request.departmentId());

        Faculty faculty =
                findFaculty(request.facultyId());

        validateFacultyDepartment(department, faculty);

        course.setName(request.name());
        course.setCode(request.code());
        course.setCredits(request.credits());
        course.setSemester(request.semester());
        course.setDepartment(department);
        course.setFaculty(faculty);

        return mapToResponse(course);
    }

    // DELETE COURSE
    @Transactional
    public void deleteCourse(Long id) {

        courseRepository.delete(findCourse(id));
    }

    // SEARCH AND FILTER
    public PageResponse<CourseResponseDTO> searchCourses(
            Long departmentId,
            Long facultyId,
            Integer semester,
            Pageable pageable) {

        if (departmentId != null) {
            findDepartment(departmentId);
        }

        if (facultyId != null) {
            findFaculty(facultyId);
        }

        if (semester != null
                && (semester < 1 || semester > 8)) {

            throw new BusinessValidationException(
                    "Semester must be between 1 and 8"
            );
        }

        return PageResponse.from(
                courseRepository.searchCourses(
                        departmentId,
                        facultyId,
                        semester,
                        pageable
                ).map(this::mapToResponse)
        );
    }

    // BUSINESS VALIDATION
    private void validateFacultyDepartment(
            Department department,
            Faculty faculty) {

        if (!department.getId().equals(
                faculty.getDepartment().getId())) {

            throw new BusinessValidationException(
                    "Faculty does not belong to the selected department"
            );
        }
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

    // FIND DEPARTMENT
    private Department findDepartment(Long id) {

        return departmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Department not found with ID: " + id
                        )
                );
    }

    // FIND FACULTY
    private Faculty findFaculty(Long id) {

        return facultyRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Faculty not found with ID: " + id
                        )
                );
    }

    // ENTITY TO DTO
    private CourseResponseDTO mapToResponse(Course course) {

        Department department = course.getDepartment();
        Faculty faculty = course.getFaculty();

        return new CourseResponseDTO(
                course.getId(),
                course.getName(),
                course.getCode(),
                course.getCredits(),
                course.getSemester(),
                department.getId(),
                department.getName(),
                department.getCode(),
                faculty.getId(),
                faculty.getName()
        );
    }
}