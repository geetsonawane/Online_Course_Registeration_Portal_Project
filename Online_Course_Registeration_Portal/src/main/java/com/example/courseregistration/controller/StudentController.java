//package com.example.courseregistration.controller;
//
//import com.example.courseregistration.model.Course;
//import com.example.courseregistration.model.Enrollment;
//import com.example.courseregistration.model.Student;
//import com.example.courseregistration.service.CourseService;
//import com.example.courseregistration.service.EnrollmentService;
//import com.example.courseregistration.service.StudentService;
//import jakarta.servlet.http.HttpSession;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//
//@Controller
//public class StudentController {
//    
//    @Autowired
//    private StudentService studentService;
//    
//    @Autowired
//    private CourseService courseService;
//    
//    @Autowired
//    private EnrollmentService enrollmentService;
//    
//    @GetMapping("/")
//    public String home(Model model, HttpSession session) {
//        List<Course> courses = courseService.getAllCourses();
//        model.addAttribute("courses", courses);
//        
//        Student currentStudent = (Student) session.getAttribute("currentStudent");
//        if(currentStudent != null) {
//            List<Long> enrolledCourseIds = enrollmentService.getEnrolledCourseIds(currentStudent.getId());
//            model.addAttribute("registeredCourseIds", enrolledCourseIds);
//            
//            List<Enrollment> myEnrollments = enrollmentService.getEnrollmentsByStudent(currentStudent.getId());
//            model.addAttribute("myEnrollments", myEnrollments);
//        }
//        
//        return "index";
//    }
//    
//    @PostMapping("/api/register")
//    @ResponseBody
//    public Map<String, Object> register(@RequestBody Map<String, String> request) {
//        Map<String, Object> response = new HashMap<>();
//        String name = request.get("name");
//        String email = request.get("email");
//        String password = request.get("password");
//        
//        if(studentService.existsByEmail(email)) {
//            response.put("success", false);
//            response.put("message", "Email already registered!");
//            return response;
//        }
//        
//        Student student = new Student();
//        student.setName(name);
//        student.setEmail(email);
//        student.setPassword(password);
//        studentService.saveStudent(student);
//        
//        response.put("success", true);
//        response.put("message", "Registration successful!");
//        response.put("student", student);
//        return response;
//    }
//    
//    @PostMapping("/api/login")
//    @ResponseBody
//    public Map<String, Object> login(@RequestBody Map<String, String> request, HttpSession session) {
//        Map<String, Object> response = new HashMap<>();
//        String email = request.get("email");
//        String password = request.get("password");
//        
//        Optional<Student> studentOpt = studentService.login(email, password);
//        if(studentOpt.isPresent()) {
//            session.setAttribute("currentStudent", studentOpt.get());
//            response.put("success", true);
//            response.put("message", "Login successful!");
//            response.put("student", studentOpt.get());
//        } else {
//            response.put("success", false);
//            response.put("message", "Invalid email or password!");
//        }
//        return response;
//    }
//    
//    @PostMapping("/api/enroll")
//    @ResponseBody
//    public Map<String, Object> enroll(@RequestBody Map<String, Long> request, HttpSession session) {
//        Map<String, Object> response = new HashMap<>();
//        Student student = (Student) session.getAttribute("currentStudent");
//        Long courseId = request.get("courseId");
//        
//        if(student == null) {
//            response.put("success", false);
//            response.put("message", "Please login first!");
//            return response;
//        }
//        
//        Course course = courseService.getCourseById(courseId);
//        if(course == null) {
//            response.put("success", false);
//            response.put("message", "Course not found!");
//            return response;
//        }
//        
//        // Check if already enrolled
//        if(enrollmentService.isEnrolled(student.getId(), courseId)) {
//            response.put("success", false);
//            response.put("message", "Already enrolled in this course!");
//            return response;
//        }
//        
//        Enrollment enrollment = enrollmentService.enrollStudent(student, course);
//        if(enrollment == null) {
//            response.put("success", false);
//            response.put("message", "Failed to enroll!");
//        } else {
//            response.put("success", true);
//            response.put("message", "Successfully enrolled!");
//            response.put("enrollment", enrollment);
//        }
//        return response;
//    }
//    
//    @PostMapping("/api/drop")
//    @ResponseBody
//    public Map<String, Object> drop(@RequestBody Map<String, Long> request, HttpSession session) {
//        Map<String, Object> response = new HashMap<>();
//        Student student = (Student) session.getAttribute("currentStudent");
//        Long courseId = request.get("courseId");
//        
//        if(student == null) {
//            response.put("success", false);
//            response.put("message", "Please login first!");
//            return response;
//        }
//        
//        boolean dropped = enrollmentService.dropCourse(student.getId(), courseId);
//        if(dropped) {
//            response.put("success", true);
//            response.put("message", "Course dropped successfully!");
//        } else {
//            response.put("success", false);
//            response.put("message", "Failed to drop course!");
//        }
//        return response;
//    }
//    
//    @PostMapping("/api/complete")
//    @ResponseBody
//    public Map<String, Object> complete(@RequestBody Map<String, Long> request, HttpSession session) {
//        Map<String, Object> response = new HashMap<>();
//        Student student = (Student) session.getAttribute("currentStudent");
//        Long courseId = request.get("courseId");
//        
//        if(student == null) {
//            response.put("success", false);
//            response.put("message", "Please login first!");
//            return response;
//        }
//        
//        boolean completed = enrollmentService.markComplete(student.getId(), courseId);
//        if(completed) {
//            response.put("success", true);
//            response.put("message", "Course marked as complete!");
//        } else {
//            response.put("success", false);
//            response.put("message", "Failed to mark as complete!");
//        }
//        return response;
//    }
//    
//    // ========== GET APIs ==========
//    
//    @GetMapping("/api/courses")
//    @ResponseBody
//    public List<Course> getCourses() {
//        return courseService.getAllCourses();
//    }
//    
//    @GetMapping("/api/my-courses")
//    @ResponseBody
//    public List<Enrollment> getMyCourses(HttpSession session) {
//        Student student = (Student) session.getAttribute("currentStudent");
//        if(student != null) {
//            return enrollmentService.getEnrollmentsByStudent(student.getId());
//        }
//        return List.of();
//    }
//    
//    @GetMapping("/api/student-info")
//    @ResponseBody
//    public Student getStudentInfo(HttpSession session) {
//        return (Student) session.getAttribute("currentStudent");
//    }
//    
//    @PostMapping("/api/logout")
//    @ResponseBody
//    public Map<String, Object> logout(HttpSession session) {
//        session.invalidate();
//        Map<String, Object> response = new HashMap<>();
//        response.put("success", true);
//        response.put("message", "Logged out successfully!");
//        return response;
//        
//        
//
//    }
//}




package com.example.courseregistration.controller;

import com.example.courseregistration.model.Course;
import com.example.courseregistration.model.Enrollment;
import com.example.courseregistration.model.Student;
import com.example.courseregistration.service.CourseService;
import com.example.courseregistration.service.EnrollmentService;
import com.example.courseregistration.service.StudentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
public class StudentController {
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private EnrollmentService enrollmentService;
    
    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        List<Course> courses = courseService.getAllCourses();
        model.addAttribute("courses", courses);
        
        Student currentStudent = (Student) session.getAttribute("currentStudent");
        if(currentStudent != null) {
            List<Long> enrolledCourseIds = enrollmentService.getEnrolledCourseIds(currentStudent.getId());
            model.addAttribute("registeredCourseIds", enrolledCourseIds);
            
            List<Enrollment> myEnrollments = enrollmentService.getEnrollmentsByStudent(currentStudent.getId());
            model.addAttribute("myEnrollments", myEnrollments);
        }
        
        return "index";
    }
    
    @PostMapping("/api/register")
    @ResponseBody
    public Map<String, Object> register(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        String name = request.get("name");
        String email = request.get("email");
        String password = request.get("password");
        
        if(studentService.existsByEmail(email)) {
            response.put("success", false);
            response.put("message", "Email already registered!");
            return response;
        }
        
        Student student = new Student();
        student.setName(name);
        student.setEmail(email);
        student.setPassword(password);
        studentService.saveStudent(student);
        
        response.put("success", true);
        response.put("message", "Registration successful!");
        response.put("student", student);
        return response;
    }
    
    @PostMapping("/api/login")
    @ResponseBody
    public Map<String, Object> login(@RequestBody Map<String, String> request, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        String email = request.get("email");
        String password = request.get("password");
        
        Optional<Student> studentOpt = studentService.login(email, password);
        if(studentOpt.isPresent()) {
            session.setAttribute("currentStudent", studentOpt.get());
            response.put("success", true);
            response.put("message", "Login successful!");
            response.put("student", studentOpt.get());
        } else {
            response.put("success", false);
            response.put("message", "Invalid email or password!");
        }
        return response;
    }
    
    @PostMapping("/api/enroll")
    @ResponseBody
    public Map<String, Object> enroll(@RequestBody Map<String, Long> request, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Student student = (Student) session.getAttribute("currentStudent");
        Long courseId = request.get("courseId");
        
        if(student == null) {
            response.put("success", false);
            response.put("message", "Please login first!");
            return response;
        }
        
        Course course = courseService.getCourseById(courseId);
        if(course == null) {
            response.put("success", false);
            response.put("message", "Course not found!");
            return response;
        }
        
        // Check if already enrolled
        if(enrollmentService.isEnrolled(student.getId(), courseId)) {
            response.put("success", false);
            response.put("message", "Already enrolled in this course!");
            return response;
        }
        
        Enrollment enrollment = enrollmentService.enrollStudent(student, course);
        if(enrollment == null) {
            response.put("success", false);
            response.put("message", "Failed to enroll!");
        } else {
            response.put("success", true);
            response.put("message", "Successfully enrolled!");
            response.put("enrollment", enrollment);
        }
        return response;
    }
    
    @PostMapping("/api/drop")
    @ResponseBody
    public Map<String, Object> drop(@RequestBody Map<String, Long> request, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Student student = (Student) session.getAttribute("currentStudent");
        Long courseId = request.get("courseId");
        
        if(student == null) {
            response.put("success", false);
            response.put("message", "Please login first!");
            return response;
        }
        
        boolean dropped = enrollmentService.dropCourse(student.getId(), courseId);
        if(dropped) {
            response.put("success", true);
            response.put("message", "Course dropped successfully!");
        } else {
            response.put("success", false);
            response.put("message", "Failed to drop course!");
        }
        return response;
    }
    
    @PostMapping("/api/complete")
    @ResponseBody
    public Map<String, Object> complete(@RequestBody Map<String, Long> request, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Student student = (Student) session.getAttribute("currentStudent");
        Long courseId = request.get("courseId");
        
        if(student == null) {
            response.put("success", false);
            response.put("message", "Please login first!");
            return response;
        }
        
        boolean completed = enrollmentService.markComplete(student.getId(), courseId);
        if(completed) {
            response.put("success", true);
            response.put("message", "Course marked as complete!");
        } else {
            response.put("success", false);
            response.put("message", "Failed to mark as complete!");
        }
        return response;
    }
    
    // ========== GET APIs ==========
    
    @GetMapping("/api/courses")
    @ResponseBody
    public List<Course> getCourses() {
        return courseService.getAllCourses();
    }
    
    // Get My Courses - Returns only active (not dropped) enrollments
    @GetMapping("/api/my-courses")
    @ResponseBody
    public List<Enrollment> getMyCourses(HttpSession session) {
        Student student = (Student) session.getAttribute("currentStudent");
        if(student != null) {
            // This returns only active (not dropped) enrollments
            return enrollmentService.getEnrollmentsByStudent(student.getId());
        }
        return List.of();
    }
    
    @GetMapping("/api/student-info")
    @ResponseBody
    public Student getStudentInfo(HttpSession session) {
        return (Student) session.getAttribute("currentStudent");
    }
    
    // Get Enrollment Statistics - Includes dropped courses count
    @GetMapping("/api/enrollment-stats")
    @ResponseBody
    public Map<String, Object> getEnrollmentStats(HttpSession session) {
        Map<String, Object> stats = new HashMap<>();
        Student student = (Student) session.getAttribute("currentStudent");
        
        if(student != null) {
            // Get all enrollments (including dropped)
            List<Enrollment> allEnrollments = enrollmentService.getAllEnrollmentsByStudent(student.getId());
            
            long totalEnrolled = allEnrollments.size();
            long completed = allEnrollments.stream().filter(e -> e.getIsCompleted()).count();
            long dropped = allEnrollments.stream().filter(e -> e.getIsDropped()).count();
            long inProgress = totalEnrolled - completed - dropped;
            
            stats.put("totalEnrolled", totalEnrolled);
            stats.put("completed", completed);
            stats.put("dropped", dropped);
            stats.put("inProgress", inProgress);
            
            // Calculate overall progress (based on completed vs total active)
            long activeCourses = totalEnrolled - dropped;
            int progress = activeCourses > 0 ? (int) Math.round((completed * 100.0) / activeCourses) : 0;
            stats.put("progress", progress);
        } else {
            stats.put("totalEnrolled", 0);
            stats.put("completed", 0);
            stats.put("dropped", 0);
            stats.put("inProgress", 0);
            stats.put("progress", 0);
        }
        
        return stats;
    }
    
    @PostMapping("/api/logout")
    @ResponseBody
    public Map<String, Object> logout(HttpSession session) {
        session.invalidate();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Logged out successfully!");
        return response;
    }
}