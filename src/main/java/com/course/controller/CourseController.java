package com.course.controller;

import com.course.dto.ApiResponse;
import com.course.model.Course;
import com.course.service.CourseService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ApiResponse<List<Course>> list(
            @RequestParam(required = false) Boolean open,
            @RequestParam(required = false) Long teacherId) {
        if (teacherId != null) {
            return ApiResponse.success(courseService.listByTeacher(teacherId));
        }
        if (Boolean.TRUE.equals(open)) {
            return ApiResponse.success(courseService.listOpen());
        }
        return ApiResponse.success(courseService.listAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<Course> get(@PathVariable Long id) {
        return ApiResponse.success(courseService.getById(id));
    }

    @PostMapping
    public ApiResponse<Course> create(@RequestBody Course course) {
        try {
            return ApiResponse.success("创建成功", courseService.create(course));
        } catch (RuntimeException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ApiResponse<Course> update(@PathVariable Long id, @RequestBody Course course) {
        try {
            return ApiResponse.success("更新成功", courseService.update(id, course));
        } catch (RuntimeException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        try {
            courseService.delete(id);
            return ApiResponse.success("删除成功", null);
        } catch (RuntimeException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }
}
