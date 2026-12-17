package com.zlw.eenlightenmentbackend.modules.course.repository;

import com.zlw.eenlightenmentbackend.modules.course.model.entity.CourseResource;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseResourceRepository extends JpaRepository<CourseResource, UUID> {
    List<CourseResource> findByCourseIdOrderBySortOrderAsc(UUID courseId);
    void deleteByCourseId(UUID courseId);
    long countByCourseId(UUID courseId);
}
