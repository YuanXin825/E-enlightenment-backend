package com.zlw.eenlightenmentbackend.modules.course.repository;

import com.zlw.eenlightenmentbackend.modules.course.model.entity.Course;
import com.zlw.eenlightenmentbackend.modules.course.model.enums.CourseStatus;

import java.util.List;
import java.util.UUID;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, UUID> {
    List<Course> findByStatusOrderBySortOrderAscCreatedAtDesc(CourseStatus status);
    Optional<Course> findByIdAndStatus(UUID id, CourseStatus status);
}
