package com.course.service;

import com.course.model.Course;
import com.course.repository.CourseRepository;
import com.course.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public CourseService(CourseRepository courseRepository, UserRepository userRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    public List<Course> listAll() {
        return courseRepository.findAll();
    }

    public List<Course> listOpen() {
        return courseRepository.findByStatusNot(Course.CourseStatus.CLOSED);
    }

    public List<Course> listByTeacher(Long teacherId) {
        return courseRepository.findByTeacherId(teacherId);
    }

    public Course getById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("课程不存在"));
    }

    public Course create(Course course) {
        if (course.getCode() != null && courseRepository.existsByCode(course.getCode())) {
            throw new RuntimeException("课程编号已存在");
        }
        if (!userRepository.existsById(course.getTeacherId())) {
            throw new RuntimeException("教师不存在");
        }
        if (course.getEnrolled() == null) course.setEnrolled(0);
        if (course.getStatus() == null) course.setStatus(Course.CourseStatus.OPEN);
        return courseRepository.save(course);
    }

    public Course update(Long id, Course updated) {
        Course existing = getById(id);
        existing.setName(updated.getName());
        existing.setCode(updated.getCode());
        existing.setTeacherId(updated.getTeacherId());
        existing.setCredits(updated.getCredits());
        existing.setCapacity(updated.getCapacity());
        existing.setSemester(updated.getSemester());
        existing.setClassroom(updated.getClassroom());
        existing.setSchedule(updated.getSchedule());
        existing.setDescription(updated.getDescription());
        return courseRepository.save(existing);
    }

    public void delete(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new RuntimeException("课程不存在");
        }
        courseRepository.deleteById(id);
    }
}
