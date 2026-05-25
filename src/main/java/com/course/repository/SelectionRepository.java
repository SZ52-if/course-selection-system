package com.course.repository;

import com.course.model.Selection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface SelectionRepository extends JpaRepository<Selection, Long> {
    List<Selection> findByStudentId(Long studentId);
    List<Selection> findByCourseId(Long courseId);
    List<Selection> findByStudentIdAndStatus(Long studentId, Selection.SelectionStatus status);
    Optional<Selection> findByStudentIdAndCourseId(Long studentId, Long courseId);
    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);
    long countByStudentIdAndStatus(Long studentId, Selection.SelectionStatus status);

    @Query("SELECT s FROM Selection s WHERE s.courseId = :courseId AND s.status = :status")
    List<Selection> findActiveByCourseId(@Param("courseId") Long courseId, @Param("status") Selection.SelectionStatus status);

    @Query("SELECT SUM(c.credits) FROM Selection s JOIN Course c ON s.courseId = c.id WHERE s.studentId = :studentId AND s.status = 'SELECTED'")
    Integer sumCreditsByStudentId(@Param("studentId") Long studentId);

    long countByStatus(Selection.SelectionStatus status);
}
