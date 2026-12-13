package com.college.erp.entity;

import com.college.erp.enums.EnrollmentStatus;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(
        name = "enrollments",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_student_course",
                        columnNames = {
                                "student_id",
                                "course_id"
                        }
                )
        }
)
public class Enrollment {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "enrollment_seq"
    )
    @SequenceGenerator(
            name = "enrollment_seq",
            sequenceName = "enrollment_sequence",
            allocationSize = 1
    )
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false, updatable = false)
    private LocalDate enrollmentDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EnrollmentStatus status;

    public Enrollment() {
    }

    public Enrollment(Student student, Course course) {

        this.student = student;
        this.course = course;
    }

    @PrePersist
    private void initializeEnrollment() {

        if (enrollmentDate == null) {
            enrollmentDate = LocalDate.now();
        }

        if (status == null) {
            status = EnrollmentStatus.ENROLLED;
        }
    }

    public Long getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public Course getCourse() {
        return course;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrollmentStatus status) {
        this.status = status;
    }
}