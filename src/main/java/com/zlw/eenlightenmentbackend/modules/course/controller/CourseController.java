package com.zlw.eenlightenmentbackend.modules.course.controller;

import com.zlw.eenlightenmentbackend.modules.course.model.vo.CourseCard;
import com.zlw.eenlightenmentbackend.modules.course.model.vo.CourseDetailResponse;
import com.zlw.eenlightenmentbackend.modules.course.service.CourseService;

import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/courses")
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public List<CourseCard> listPublishedCourses() {
        return courseService.listPublishedCourses();
    }

    @GetMapping("/{id}")
    public CourseDetailResponse getPublishedCourse(@org.springframework.web.bind.annotation.PathVariable UUID id) {
        return courseService.getPublishedCourse(id);
    }
}
