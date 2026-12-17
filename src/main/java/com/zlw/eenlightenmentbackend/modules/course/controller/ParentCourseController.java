package com.zlw.eenlightenmentbackend.modules.course.controller;

import com.zlw.eenlightenmentbackend.modules.course.model.dto.CourseWriteRequest;
import com.zlw.eenlightenmentbackend.modules.course.model.vo.ParentCourseResponse;
import com.zlw.eenlightenmentbackend.modules.course.service.CourseService;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/parent")
public class ParentCourseController {
    private final CourseService courseService;

    public ParentCourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping("/subjects")
    public List<CourseService.SubjectResponse> subjects() {
        return courseService.listSubjects();
    }

    @GetMapping("/courses")
    public List<ParentCourseResponse> courses() {
        return courseService.listForParent();
    }

    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public ParentCourseResponse create(@Valid @RequestBody CourseWriteRequest request) {
        return courseService.create(request);
    }

    @PutMapping("/courses/{id}")
    public ParentCourseResponse update(@PathVariable UUID id, @Valid @RequestBody CourseWriteRequest request) {
        return courseService.update(id, request);
    }

    @PostMapping("/courses/{id}/publish")
    public ParentCourseResponse publish(@PathVariable UUID id) {
        return courseService.publish(id);
    }

    @PostMapping("/courses/{id}/archive")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(@PathVariable UUID id) {
        courseService.archive(id);
    }
}
