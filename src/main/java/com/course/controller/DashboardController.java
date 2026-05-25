package com.course.controller;

import com.course.dto.ApiResponse;
import com.course.model.Course;
import com.course.model.Selection;
import com.course.model.User;
import com.course.repository.CourseRepository;
import com.course.repository.SelectionRepository;
import com.course.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final SelectionRepository selectionRepository;

    public DashboardController(UserRepository userRepository,
                               CourseRepository courseRepository,
                               SelectionRepository selectionRepository) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.selectionRepository = selectionRepository;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> stats() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalStudents", userRepository.countByRole(User.Role.STUDENT));
        data.put("totalTeachers", userRepository.countByRole(User.Role.TEACHER));
        data.put("totalAdmins", userRepository.countByRole(User.Role.ADMIN));
        data.put("totalCourses", courseRepository.count());
        data.put("openCourses", courseRepository.countByStatus(Course.CourseStatus.OPEN));
        data.put("fullCourses", courseRepository.countByStatus(Course.CourseStatus.FULL));
        data.put("closedCourses", courseRepository.countByStatus(Course.CourseStatus.CLOSED));
        data.put("activeSelections", selectionRepository.countByStatus(Selection.SelectionStatus.SELECTED));
        data.put("completedSelections", selectionRepository.countByStatus(Selection.SelectionStatus.COMPLETED));
        return ApiResponse.success(data);
    }
}
