package com.course.service;

import com.course.model.Course;
import com.course.model.Selection;
import com.course.model.User;
import com.course.repository.CourseRepository;
import com.course.repository.SelectionRepository;
import com.course.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class SelectionService {

    private final SelectionRepository selectionRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public SelectionService(SelectionRepository selectionRepository,
                            CourseRepository courseRepository,
                            UserRepository userRepository) {
        this.selectionRepository = selectionRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    public List<Selection> listAll() {
        return selectionRepository.findAll();
    }

    public List<Selection> listByStudent(Long studentId) {
        return selectionRepository.findByStudentId(studentId);
    }

    public List<Selection> listByCourse(Long courseId) {
        return selectionRepository.findByCourseId(courseId);
    }

    /**
     * 选课核心业务逻辑：
     * 1. 检查学生是否存在
     * 2. 检查课程是否存在且开放
     * 3. 检查是否已选过该课程
     * 4. 检查课程容量是否已满
     * 5. 检查学分上限
     */
    @Transactional
    public Selection selectCourse(Long studentId, Long courseId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("学生不存在"));
        if (student.getRole() != User.Role.STUDENT) {
            throw new RuntimeException("只有学生可以选课");
        }

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("课程不存在"));
        if (course.getStatus() == Course.CourseStatus.CLOSED) {
            throw new RuntimeException("该课程已关闭选课");
        }

        if (selectionRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new RuntimeException("你已选过该课程，请勿重复选择");
        }

        if (course.getEnrolled() >= course.getCapacity()) {
            course.setStatus(Course.CourseStatus.FULL);
            courseRepository.save(course);
            throw new RuntimeException("该课程容量已满");
        }

        // 检查时间冲突
        if (course.getSchedule() != null && !course.getSchedule().isBlank()) {
            if (hasScheduleConflict(studentId, course.getSchedule())) {
                throw new RuntimeException("该课程上课时间与你已选课程冲突，请检查课表");
            }
        }

        // 检查学分上限
        Integer currentCredits = selectionRepository.sumCreditsByStudentId(studentId);
        if (currentCredits == null) currentCredits = 0;
        if (currentCredits + course.getCredits() > student.getMaxCredits()) {
            throw new RuntimeException(String.format(
                    "选课学分已达上限！当前已选 %d 学分，本课程 %d 学分，上限 %d 学分",
                    currentCredits, course.getCredits(), student.getMaxCredits()));
        }

        // 执行选课
        Selection selection = new Selection();
        selection.setStudentId(studentId);
        selection.setCourseId(courseId);
        selection.setStatus(Selection.SelectionStatus.SELECTED);
        selection = selectionRepository.save(selection);

        // 更新课程已选人数
        course.setEnrolled(course.getEnrolled() + 1);
        if (course.getEnrolled() >= course.getCapacity()) {
            course.setStatus(Course.CourseStatus.FULL);
        }
        courseRepository.save(course);

        return selection;
    }

    /**
     * 退课业务逻辑：
     * 1. 检查选课记录是否存在
     * 2. 检查选课状态
     * 3. 更新课程已选人数
     * 4. 标记选课记录为已退课
     */
    @Transactional
    public void dropCourse(Long studentId, Long courseId) {
        Selection selection = selectionRepository.findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new RuntimeException("未找到该选课记录"));
        if (selection.getStatus() != Selection.SelectionStatus.SELECTED) {
            throw new RuntimeException("该选课记录状态异常，无法退课");
        }

        selection.setStatus(Selection.SelectionStatus.DROPPED);
        selectionRepository.save(selection);

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("课程不存在"));
        course.setEnrolled(Math.max(0, course.getEnrolled() - 1));
        if (course.getStatus() == Course.CourseStatus.FULL) {
            course.setStatus(Course.CourseStatus.OPEN);
        }
        courseRepository.save(course);
    }

    /**
     * 教师录入成绩
     */
    @Transactional
    public Selection updateGrade(Long selectionId, BigDecimal grade, Long teacherId) {
        Selection selection = selectionRepository.findById(selectionId)
                .orElseThrow(() -> new RuntimeException("选课记录不存在"));

        Course course = courseRepository.findById(selection.getCourseId())
                .orElseThrow(() -> new RuntimeException("课程不存在"));
        if (!course.getTeacherId().equals(teacherId)) {
            throw new RuntimeException("只能给自己的课程学生录入成绩");
        }

        if (grade != null && (grade.compareTo(BigDecimal.ZERO) < 0 || grade.compareTo(new BigDecimal("100")) > 0)) {
            throw new RuntimeException("成绩应在0-100之间");
        }

        selection.setGrade(grade);
        if (grade != null) {
            selection.setStatus(Selection.SelectionStatus.COMPLETED);
        }
        return selectionRepository.save(selection);
    }

    /**
     * 获取学生已选学分总数
     */
    public int getTotalCredits(Long studentId) {
        Integer credits = selectionRepository.sumCreditsByStudentId(studentId);
        return credits == null ? 0 : credits;
    }

    /**
     * 获取课程的选课学生列表（含成绩）
     */
    public List<Selection> getCourseStudents(Long courseId) {
        return selectionRepository.findActiveByCourseId(courseId, Selection.SelectionStatus.SELECTED);
    }

    private boolean hasScheduleConflict(Long studentId, String newSchedule) {
        List<Selection> activeSelections = selectionRepository.findByStudentIdAndStatus(studentId, Selection.SelectionStatus.SELECTED);
        int[] newTime = parseSchedule(newSchedule);
        if (newTime == null) return false;

        for (Selection s : activeSelections) {
            Course c = s.getCourse();
            if (c != null && c.getSchedule() != null) {
                int[] existing = parseSchedule(c.getSchedule());
                if (existing != null && existing[0] == newTime[0]) {
                    if (!(newTime[2] < existing[1] || newTime[1] > existing[2])) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private int[] parseSchedule(String schedule) {
        String[] days = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        for (int i = 0; i < days.length; i++) {
            if (schedule.contains(days[i])) {
                String rest = schedule.replace(days[i], "").trim();
                Pattern p = Pattern.compile("(\\d+)-(\\d+)");
                Matcher m = p.matcher(rest);
                if (m.find()) {
                    return new int[]{i + 1, Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2))};
                }
            }
        }
        return null;
    }
}
