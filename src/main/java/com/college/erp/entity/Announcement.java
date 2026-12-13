package com.college.erp.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "announcements")
public class Announcement {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "announcement_seq"
    )
    @SequenceGenerator(
            name = "announcement_seq",
            sequenceName = "announcement_sequence",
            allocationSize = 1
    )
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 2000)
    private String message;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    public Announcement() {
    }

    public Announcement(
            String title,
            String message,
            User createdBy) {

        this.title = title;
        this.message = message;
        this.createdBy = createdBy;
    }

    @PrePersist
    private void initializeCreatedAt() {

        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public User getCreatedBy() {
        return createdBy;
    }
}