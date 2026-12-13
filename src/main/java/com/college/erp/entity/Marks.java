package com.college.erp.entity;

import com.college.erp.enums.ExamType;
import jakarta.persistence.*;

@Entity
@Table(
        name = "marks",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_enrollment_exam",
                        columnNames = {
                                "enrollment_id",
                                "exam_type"
                        }
                )
        }
)
public class Marks {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "marks_seq"
    )
    @SequenceGenerator(
            name = "marks_seq",
            sequenceName = "marks_sequence",
            allocationSize = 1
    )
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enrollment_id", nullable = false)
    private Enrollment enrollment;

    @Enumerated(EnumType.STRING)
    @Column(name = "exam_type", nullable = false, length = 20)
    private ExamType examType;

    @Column(nullable = false)
    private Integer obtainedMarks;

    @Column(nullable = false)
    private Integer maximumMarks;

    public Marks() {
    }

    public Marks(
            Enrollment enrollment,
            ExamType examType,
            Integer obtainedMarks,
            Integer maximumMarks) {

        this.enrollment = enrollment;
        this.examType = examType;
        this.obtainedMarks = obtainedMarks;
        this.maximumMarks = maximumMarks;
    }

    public Long getId() {
        return id;
    }

    public Enrollment getEnrollment() {
        return enrollment;
    }

    public ExamType getExamType() {
        return examType;
    }

    public Integer getObtainedMarks() {
        return obtainedMarks;
    }

    public Integer getMaximumMarks() {
        return maximumMarks;
    }

    public void setObtainedMarks(Integer obtainedMarks) {
        this.obtainedMarks = obtainedMarks;
    }

    public void setMaximumMarks(Integer maximumMarks) {
        this.maximumMarks = maximumMarks;
    }
}