package com.course.controller;

import com.course.dto.ApiResponse;
import com.course.model.Selection;
import com.course.service.SelectionService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/selections")
public class SelectionController {

    private final SelectionService selectionService;

    public SelectionController(SelectionService selectionService) {
        this.selectionService = selectionService;
    }

    /** 获取所有选课记录（管理员） */
    @GetMapping
    public ApiResponse<List<Selection>> listAll() {
        return ApiResponse.success(selectionService.listAll());
    }

    /** 获取某学生的选课列表 */
    @GetMapping("/student/{studentId}")
    public ApiResponse<List<Selection>> listByStudent(@PathVariable Long studentId) {
        return ApiResponse.success(selectionService.listByStudent(studentId));
    }

    /** 获取某课程的选课学生列表 */
    @GetMapping("/course/{courseId}")
    public ApiResponse<List<Selection>> listByCourse(@PathVariable Long courseId) {
        return ApiResponse.success(selectionService.listByCourse(courseId));
    }

    /** 学生选课 */
    @PostMapping("/select")
    public ApiResponse<Selection> selectCourse(@RequestParam Long studentId, @RequestParam Long courseId) {
        try {
            Selection selection = selectionService.selectCourse(studentId, courseId);
            return ApiResponse.success("选课成功", selection);
        } catch (RuntimeException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    /** 学生退课 */
    @PostMapping("/drop")
    public ApiResponse<Void> dropCourse(@RequestParam Long studentId, @RequestParam Long courseId) {
        try {
            selectionService.dropCourse(studentId, courseId);
            return ApiResponse.success("退课成功", null);
        } catch (RuntimeException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    /** 教师录入成绩 */
    @PutMapping("/{id}/grade")
    public ApiResponse<Selection> updateGrade(
            @PathVariable Long id,
            @RequestParam Long teacherId,
            @RequestBody Map<String, Object> body) {
        try {
            BigDecimal grade = body.get("grade") != null
                    ? new BigDecimal(body.get("grade").toString())
                    : null;
            Selection selection = selectionService.updateGrade(id, grade, teacherId);
            return ApiResponse.success("成绩录入成功", selection);
        } catch (RuntimeException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    /** 获取学生已选学分 */
    @GetMapping("/credits/{studentId}")
    public ApiResponse<Map<String, Object>> getCredits(@PathVariable Long studentId) {
        int credits = selectionService.getTotalCredits(studentId);
        Map<String, Object> data = new HashMap<>();
        data.put("studentId", studentId);
        data.put("totalCredits", credits);
        return ApiResponse.success(data);
    }

    /** 获取课程的学生列表（教师用） */
    @GetMapping("/course/{courseId}/students")
    public ApiResponse<List<Selection>> getCourseStudents(@PathVariable Long courseId) {
        return ApiResponse.success(selectionService.getCourseStudents(courseId));
    }
}
