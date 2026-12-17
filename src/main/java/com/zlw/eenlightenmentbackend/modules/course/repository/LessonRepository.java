package com.zlw.eenlightenmentbackend.modules.course.repository;

import com.zlw.eenlightenmentbackend.modules.course.model.entity.Lesson;
import com.zlw.eenlightenmentbackend.modules.course.model.enums.CourseStatus;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LessonRepository extends JpaRepository<Lesson, UUID> {
    @Query("select count(lesson) from Lesson lesson where lesson.course.id = :courseId and lesson.status = :status")
    long countForCourseAndStatus(@Param("courseId") UUID courseId, @Param("status") CourseStatus status);

    @Query("select coalesce(sum(lesson.durationMinutes), 0) from Lesson lesson where lesson.course.id = :courseId and lesson.status = :status")
    long totalMinutesForCourseAndStatus(@Param("courseId") UUID courseId, @Param("status") CourseStatus status);
}
