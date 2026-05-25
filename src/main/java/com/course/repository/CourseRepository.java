package com.course.repository;

import com.course.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByTeacherId(Long teacherId);
    List<Course> findByStatus(Course.CourseStatus status);
    List<Course> findByStatusNot(Course.CourseStatus status);
    boolean existsByCode(String code);
    long countByStatus(Course.CourseStatus status);
}
