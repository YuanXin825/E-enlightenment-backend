package com.zlw.eenlightenmentbackend.modules.course.model.entity;

import com.zlw.eenlightenmentbackend.modules.course.model.enums.CourseStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "courses")
public class Course {
    @Id
    @UuidGenerator
    private UUID id;

    @Column(nullable = false, length = 120)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @Column(nullable = false, length = 60)
    private String stage;

    @Column(nullable = false, length = 1000)
    private String description = "";

    @Column(nullable = false, length = 32)
    private String icon = "📚";

    @Column(nullable = false, length = 24)
    private String theme = "green";

    @Column(name = "cover_url")
    private String coverUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private CourseStatus status = CourseStatus.DRAFT;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Course() {
    }

    public Course(Subject subject, String title, String stage, String description,
                  String icon, String theme, int sortOrder) {
        this.subject = subject;
        this.title = title;
        this.stage = stage;
        this.description = description == null ? "" : description;
        this.icon = icon;
        this.theme = theme;
        this.sortOrder = sortOrder;
        this.status = CourseStatus.DRAFT;
    }

    public void update(Subject subject, String title, String stage, String description,
                       String icon, String theme, int sortOrder) {
        this.subject = subject;
        this.title = title;
        this.stage = stage;
        this.description = description == null ? "" : description;
        this.icon = icon;
        this.theme = theme;
        this.sortOrder = sortOrder;
    }

    public void publish() {
        if (status == CourseStatus.ARCHIVED) {
            throw new IllegalStateException("归档课程不能直接发布");
        }
        status = CourseStatus.PUBLISHED;
        if (publishedAt == null) publishedAt = Instant.now();
    }

    public void archive() {
        status = CourseStatus.ARCHIVED;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public Subject getSubject() { return subject; }
    public String getStage() { return stage; }
    public String getDescription() { return description; }
    public String getIcon() { return icon; }
    public String getTheme() { return theme; }
    public CourseStatus getStatus() { return status; }
    public int getSortOrder() { return sortOrder; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getPublishedAt() { return publishedAt; }
}
