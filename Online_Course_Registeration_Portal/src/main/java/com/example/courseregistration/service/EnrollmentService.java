package com.example.courseregistration.service;

import com.example.courseregistration.model.Course;
import com.example.courseregistration.model.Enrollment;
import com.example.courseregistration.model.Student;
import com.example.courseregistration.repository.EnrollmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class EnrollmentService {
    
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    
    @Transactional
    public Enrollment enrollStudent(Student student, Course course) {
        // Check if already enrolled (and not dropped)
        Optional<Enrollment> existing = enrollmentRepository.findByStudentIdAndCourseId(student.getId(), course.getId());
        if(existing.isPresent()) {
            Enrollment e = existing.get();
            // If it was dropped, we can re-enroll
            if(e.getIsDropped()) {
                e.setIsDropped(false);
                e.setIsCompleted(false);
                return enrollmentRepository.save(e);
            }
            return null; // Already enrolled
        }
        
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setIsCompleted(false);
        enrollment.setIsDropped(false);
        return enrollmentRepository.save(enrollment);
    }
    
    @Transactional
    public boolean dropCourse(Long studentId, Long courseId) {
        Optional<Enrollment> enrollment = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId);
        if(enrollment.isPresent()) {
            Enrollment e = enrollment.get();
            // Mark as dropped - DO NOT DELETE the course!
            e.setIsDropped(true);
            e.setIsCompleted(false);
            enrollmentRepository.save(e);
            return true;
        }
        return false;
    }
    
    @Transactional
    public boolean markComplete(Long studentId, Long courseId) {
        Optional<Enrollment> enrollment = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId);
        if(enrollment.isPresent()) {
            Enrollment e = enrollment.get();
            e.setIsCompleted(true);
            // When completed, it's not dropped
            e.setIsDropped(false);
            enrollmentRepository.save(e);
            return true;
        }
        return false;
    }
    
    @Transactional(readOnly = true)
    public List<Enrollment> getEnrollmentsByStudent(Long studentId) {
        // Return only active enrollments (not dropped)
        return enrollmentRepository.findActiveEnrollmentsByStudentId(studentId);
    }
    
    @Transactional(readOnly = true)
    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public List<Long> getEnrolledCourseIds(Long studentId) {
        // Return only active enrollments (not dropped)
        return enrollmentRepository.findActiveCourseIdsByStudentId(studentId);
    }
    
    @Transactional(readOnly = true)
    public Long getEnrollmentCount() {
        return enrollmentRepository.count();
    }
    
    @Transactional(readOnly = true)
    public boolean isEnrolled(Long studentId, Long courseId) {
        Optional<Enrollment> enrollment = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId);
        // Check if enrolled and not dropped
        return enrollment.isPresent() && !enrollment.get().getIsDropped();
    }
    
    // Get ALL enrollments (including dropped) for a student
    @Transactional(readOnly = true)
    public List<Enrollment> getAllEnrollmentsByStudent(Long studentId) {
        return enrollmentRepository.findAllEnrollmentsByStudentId(studentId);
    }
}