package com.example.courseregistration.repository;

import com.example.courseregistration.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    
    List<Enrollment> findByStudentId(Long studentId);
    
    List<Enrollment> findByCourseId(Long courseId);
    
    @Query("SELECT e FROM Enrollment e WHERE e.student.id = :studentId AND e.course.id = :courseId")
    Optional<Enrollment> findByStudentIdAndCourseId(@Param("studentId") Long studentId, @Param("courseId") Long courseId);
    
    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.course.id = :courseId")
    Long countEnrollmentsByCourseId(@Param("courseId") Long courseId);
    
    // Get only active (not dropped) course IDs
    @Query("SELECT e.course.id FROM Enrollment e WHERE e.student.id = :studentId AND e.isDropped = false")
    List<Long> findActiveCourseIdsByStudentId(@Param("studentId") Long studentId);
    
    // Get only active (not dropped) enrollments
    @Query("SELECT e FROM Enrollment e WHERE e.student.id = :studentId AND e.isDropped = false")
    List<Enrollment> findActiveEnrollmentsByStudentId(@Param("studentId") Long studentId);
    
    // Get ALL enrollments including dropped (for stats)
    @Query("SELECT e FROM Enrollment e WHERE e.student.id = :studentId")
    List<Enrollment> findAllEnrollmentsByStudentId(@Param("studentId") Long studentId);
}