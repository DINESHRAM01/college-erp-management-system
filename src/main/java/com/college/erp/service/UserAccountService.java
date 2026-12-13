package com.college.erp.service;

import com.college.erp.dto.*;
import com.college.erp.entity.User;
import com.college.erp.entity.Student;
import com.college.erp.entity.Faculty;

import com.college.erp.enums.Role;

import com.college.erp.repository.UserRepository;
import com.college.erp.repository.StudentRepository;
import com.college.erp.repository.FacultyRepository;

import com.college.erp.exception.ResourceNotFoundException;
import com.college.erp.exception.DuplicateResourceException;
import com.college.erp.exception.BusinessValidationException;

import org.springframework.data.domain.Pageable;

import org.springframework.security.crypto.password
        .PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.security.access.prepost.PreAuthorize;

@Service
@Transactional(readOnly = true)
public class UserAccountService {

    private final UserRepository userRepository;

    private final StudentRepository studentRepository;

    private final FacultyRepository facultyRepository;

    private final PasswordEncoder passwordEncoder;

    public UserAccountService(
            UserRepository userRepository,
            StudentRepository studentRepository,
            FacultyRepository facultyRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // CREATE STUDENT LOGIN ACCOUNT
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public CurrentUserResponseDTO createStudentAccount(
            StudentAccountRequestDTO request) {

        Student student = studentRepository
                .findById(request.studentId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student not found with ID: "
                                        + request.studentId()
                        )
                );

        if (userRepository.existsByStudent_Id(
                student.getId())) {

            throw new DuplicateResourceException(
                    "Student account already exists"
            );
        }

        String email = normalizeEmail(
                student.getEmail()
        );

        validateEmailAvailability(email);

        validatePassword(request.password());

        User user = new User(
                email,
                passwordEncoder.encode(
                        request.password()
                ),
                Role.STUDENT
        );

        user.setStudent(student);

        User savedUser = userRepository.save(user);

        return mapToResponse(savedUser);
    }

    // CREATE FACULTY LOGIN ACCOUNT
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public CurrentUserResponseDTO createFacultyAccount(
            FacultyAccountRequestDTO request) {

        Faculty faculty = facultyRepository
                .findById(request.facultyId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Faculty not found with ID: "
                                        + request.facultyId()
                        )
                );

        if (userRepository.existsByFaculty_Id(
                faculty.getId())) {

            throw new DuplicateResourceException(
                    "Faculty account already exists"
            );
        }

        String email = normalizeEmail(
                faculty.getEmail()
        );

        validateEmailAvailability(email);

        validatePassword(request.password());

        User user = new User(
                email,
                passwordEncoder.encode(
                        request.password()
                ),
                Role.FACULTY
        );

        user.setFaculty(faculty);

        User savedUser = userRepository.save(user);

        return mapToResponse(savedUser);
    }

    // GET CURRENT USER

    public CurrentUserResponseDTO getCurrentUser(
            String email) {

        User user = userRepository
                .findByEmail(normalizeEmail(email))
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User account not found"
                        )
                );

        return mapToResponse(user);
    }

    // GET ALL USER ACCOUNTS
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<CurrentUserResponseDTO>
    getAllUsers(Pageable pageable) {

        return PageResponse.from(

                userRepository.findAll(pageable)
                        .map(this::mapToResponse)
        );
    }

    // EMAIL VALIDATION

    private void validateEmailAvailability(
            String email) {

        if (userRepository.existsByEmail(email)) {

            throw new DuplicateResourceException(
                    "Login email already exists"
            );
        }
    }

    // BCRYPT PASSWORD LIMIT VALIDATION

    private void validatePassword(String password) {

        if (password.length() < 12
                || password.getBytes(
                StandardCharsets.UTF_8
        ).length > 72) {

            throw new BusinessValidationException(
                    "Password must contain at least "
                            + "12 characters and at most "
                            + "72 UTF-8 bytes"
            );
        }
    }

    // EMAIL NORMALIZATION

    private String normalizeEmail(String email) {

        return email.trim()
                .toLowerCase(Locale.ROOT);
    }

    // DTO MAPPING

    private CurrentUserResponseDTO mapToResponse(
            User user) {

        Long studentId =
                user.getStudent() != null
                        ? user.getStudent().getId()
                        : null;

        Long facultyId =
                user.getFaculty() != null
                        ? user.getFaculty().getId()
                        : null;

        return new CurrentUserResponseDTO(

                user.getId(),

                user.getEmail(),

                user.getRole(),

                user.isEnabled(),

                studentId,

                facultyId
        );
    }
}