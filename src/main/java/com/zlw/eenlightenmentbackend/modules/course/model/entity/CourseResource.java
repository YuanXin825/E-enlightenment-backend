package com.zlw.eenlightenmentbackend.modules.course.model.entity;

import com.zlw.eenlightenmentbackend.modules.course.model.enums.VideoProvider;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "course_resources")
public class CourseResource {
    @Id
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false, length = 160)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VideoProvider provider;

    @Column(name = "source_url", nullable = false, columnDefinition = "text")
    private String sourceUrl;

    @Column(name = "embed_url", columnDefinition = "text")
    private String embedUrl;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected CourseResource() {
    }

    public CourseResource(Course course, String title, VideoProvider provider,
                          String sourceUrl, String embedUrl, int sortOrder, Integer durationSeconds) {
        this.course = course;
        this.title = title;
        this.provider = provider;
        this.sourceUrl = sourceUrl;
        this.embedUrl = embedUrl;
        this.sortOrder = sortOrder;
        this.durationSeconds = durationSeconds;
    }

    @PrePersist
    void onCreate() { createdAt = Instant.now(); }

    public UUID getId() { return id; }
    public String getTitle() { return title; }
    public VideoProvider getProvider() { return provider; }
    public String getSourceUrl() { return sourceUrl; }
    public String getEmbedUrl() { return embedUrl; }
    public int getSortOrder() { return sortOrder; }
    public Integer getDurationSeconds() { return durationSeconds; }
}
