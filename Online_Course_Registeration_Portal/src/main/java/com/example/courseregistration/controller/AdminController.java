//package com.example.courseregistration.controller;
//
//import com.example.courseregistration.model.Admin;
//import com.example.courseregistration.model.Course;
//import com.example.courseregistration.model.Enrollment;
//import com.example.courseregistration.model.Student;
//import com.example.courseregistration.repository.AdminRepository;
//import com.example.courseregistration.service.CourseService;
//import com.example.courseregistration.service.EnrollmentService;
//import com.example.courseregistration.service.StudentService;
//import jakarta.servlet.http.HttpSession;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Controller;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//
//@Controller
//@RequestMapping("/admin")
//public class AdminController {
//    
//    @Autowired
//    private AdminRepository adminRepository;
//    
//    @Autowired
//    private CourseService courseService;
//    
//    @Autowired
//    private StudentService studentService;
//    
//    @Autowired
//    private EnrollmentService enrollmentService;
//    
//    @GetMapping
//    public String adminPage() {
//        return "admin";
//    }
//    
//    @PostMapping("/api/login")
//    @ResponseBody
//    public Map<String, Object> login(@RequestBody Map<String, String> request, HttpSession session) {
//        Map<String, Object> response = new HashMap<>();
//        String username = request.get("username");
//        String password = request.get("password");
//        
//        // Create default admin if not exists
//        if(adminRepository.count() == 0) {
//            Admin defaultAdmin = new Admin("admin", "admin123");
//            adminRepository.save(defaultAdmin);
//            System.out.println("✅ Default admin created: admin / admin123");
//        }
//        
//        Optional<Admin> admin = adminRepository.findByUsernameAndPassword(username, password);
//        if(admin.isPresent()) {
//            session.setAttribute("adminLoggedIn", true);
//            session.setAttribute("adminUsername", admin.get().getUsername());
//            response.put("success", true);
//            response.put("message", "Login successful!");
//        } else {
//            response.put("success", false);
//            response.put("message", "Invalid credentials! Use admin / admin123");
//        }
//        return response;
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
//    }
//    
//    @GetMapping("/api/check-auth")
//    @ResponseBody
//    public Map<String, Object> checkAuth(HttpSession session) {
//        Map<String, Object> response = new HashMap<>();
//        Boolean isLoggedIn = session.getAttribute("adminLoggedIn") != null;
//        response.put("loggedIn", isLoggedIn);
//        if(isLoggedIn) {
//            response.put("username", session.getAttribute("adminUsername"));
//        }
//        return response;
//    }
//    
//    // ========== COURSE CRUD APIs ==========
//    
//    // GET all courses (for admin view)
//    @GetMapping("/api/courses")
//    @ResponseBody
//    public List<Course> getCourses(HttpSession session) {
//        if(session.getAttribute("adminLoggedIn") == null) {
//            return List.of();
//        }
//        return courseService.getAllCourses();
//    }
//    
//    // ADD new course
//    @PostMapping("/api/courses")
//    @ResponseBody
//    public Map<String, Object> addCourse(@RequestBody Course course, HttpSession session) {
//        Map<String, Object> response = new HashMap<>();
//        if(session.getAttribute("adminLoggedIn") == null) {
//            response.put("success", false);
//            response.put("message", "Unauthorized!");
//            return response;
//        }
//        
//        Course saved = courseService.saveCourse(course);
//        response.put("success", true);
//        response.put("message", "Course added successfully!");
//        response.put("course", saved);
//        return response;
//    }
//    
//    // UPDATE existing course
//    @PutMapping("/api/courses/{id}")
//    @ResponseBody
//    public Map<String, Object> updateCourse(@PathVariable Long id, @RequestBody Course course, HttpSession session) {
//        Map<String, Object> response = new HashMap<>();
//        if(session.getAttribute("adminLoggedIn") == null) {
//            response.put("success", false);
//            response.put("message", "Unauthorized!");
//            return response;
//        }
//        
//        course.setId(id);
//        Course updated = courseService.saveCourse(course);
//        response.put("success", true);
//        response.put("message", "Course updated successfully!");
//        response.put("course", updated);
//        return response;
//    }
//    
//    // DELETE course
//    @DeleteMapping("/api/courses/{id}")
//    @ResponseBody
//    public Map<String, Object> deleteCourse(@PathVariable Long id, HttpSession session) {
//        Map<String, Object> response = new HashMap<>();
//        if(session.getAttribute("adminLoggedIn") == null) {
//            response.put("success", false);
//            response.put("message", "Unauthorized!");
//            return response;
//        }
//        
//        courseService.deleteCourse(id);
//        response.put("success", true);
//        response.put("message", "Course deleted successfully!");
//        return response;
//    }
//    
//    // ========== STUDENT & ENROLLMENT APIs ==========
//    
//    @GetMapping("/api/students")
//    @ResponseBody
//    public List<Student> getStudents(HttpSession session) {
//        if(session.getAttribute("adminLoggedIn") == null) {
//            return List.of();
//        }
//        return studentService.getAllStudents();
//    }
//    
//    @GetMapping("/api/enrollments")
//    @ResponseBody
//    public List<Enrollment> getEnrollments(HttpSession session) {
//        if(session.getAttribute("adminLoggedIn") == null) {
//            return List.of();
//        }
//        return enrollmentService.getAllEnrollments();
//    }
//    
//    
//    @GetMapping("/api/stats")
//    @ResponseBody
//    public Map<String, Object> getStats(HttpSession session) {
//        Map<String, Object> stats = new HashMap<>();
//        stats.put("totalCourses", courseService.getAllCourses().size());
//        stats.put("totalStudents", studentService.getAllStudents().size());
//        stats.put("totalEnrollments", enrollmentService.getEnrollmentCount());
//        return stats;
//    }
//}



package com.example.courseregistration.controller;

import com.example.courseregistration.model.Admin;
import com.example.courseregistration.model.Course;
import com.example.courseregistration.model.Enrollment;
import com.example.courseregistration.model.Student;
import com.example.courseregistration.repository.AdminRepository;
import com.example.courseregistration.service.CourseService;
import com.example.courseregistration.service.EnrollmentService;
import com.example.courseregistration.service.StudentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private EnrollmentService enrollmentService;
    
    @GetMapping
    public String adminPage() {
        return "admin";
    }
    
    @PostMapping("/api/login")
    @ResponseBody
    public Map<String, Object> login(@RequestBody Map<String, String> request, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        String username = request.get("username");
        String password = request.get("password");
        
        // Create default admin if not exists
        if(adminRepository.count() == 0) {
            Admin defaultAdmin = new Admin("admin", "admin123");
            adminRepository.save(defaultAdmin);
            System.out.println("✅ Default admin created: admin / admin123");
        }
        
        Optional<Admin> admin = adminRepository.findByUsernameAndPassword(username, password);
        if(admin.isPresent()) {
            session.setAttribute("adminLoggedIn", true);
            session.setAttribute("adminUsername", admin.get().getUsername());
            response.put("success", true);
            response.put("message", "Login successful!");
        } else {
            response.put("success", false);
            response.put("message", "Invalid credentials! Use admin / admin123");
        }
        return response;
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
    
    @GetMapping("/api/check-auth")
    @ResponseBody
    public Map<String, Object> checkAuth(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Boolean isLoggedIn = session.getAttribute("adminLoggedIn") != null;
        response.put("loggedIn", isLoggedIn);
        if(isLoggedIn) {
            response.put("username", session.getAttribute("adminUsername"));
        }
        return response;
    }
    
    // ========== COURSE CRUD APIs ==========
    
    // GET all courses (for admin view)
    @GetMapping("/api/courses")
    @ResponseBody
    public List<Course> getCourses(HttpSession session) {
        if(session.getAttribute("adminLoggedIn") == null) {
            return List.of();
        }
        return courseService.getAllCourses();
    }
    
    // ADD new course
    @PostMapping("/api/courses")
    @ResponseBody
    public Map<String, Object> addCourse(@RequestBody Course course, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        if(session.getAttribute("adminLoggedIn") == null) {
            response.put("success", false);
            response.put("message", "Unauthorized!");
            return response;
        }
        
        Course saved = courseService.saveCourse(course);
        response.put("success", true);
        response.put("message", "Course added successfully!");
        response.put("course", saved);
        return response;
    }
    
    // UPDATE existing course
    @PutMapping("/api/courses/{id}")
    @ResponseBody
    public Map<String, Object> updateCourse(@PathVariable Long id, @RequestBody Course course, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        if(session.getAttribute("adminLoggedIn") == null) {
            response.put("success", false);
            response.put("message", "Unauthorized!");
            return response;
        }
        
        course.setId(id);
        Course updated = courseService.saveCourse(course);
        response.put("success", true);
        response.put("message", "Course updated successfully!");
        response.put("course", updated);
        return response;
    }
    
    // DELETE course
    @DeleteMapping("/api/courses/{id}")
    @ResponseBody
    public Map<String, Object> deleteCourse(@PathVariable Long id, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        if(session.getAttribute("adminLoggedIn") == null) {
            response.put("success", false);
            response.put("message", "Unauthorized!");
            return response;
        }
        
        courseService.deleteCourse(id);
        response.put("success", true);
        response.put("message", "Course deleted successfully!");
        return response;
    }
    
    // ========== STUDENT & ENROLLMENT APIs ==========
    
    @GetMapping("/api/students")
    @ResponseBody
    public List<Student> getStudents(HttpSession session) {
        if(session.getAttribute("adminLoggedIn") == null) {
            return List.of();
        }
        return studentService.getAllStudents();
    }
    
    @GetMapping("/api/enrollments")
    @ResponseBody
    public List<Enrollment> getEnrollments(HttpSession session) {
        if(session.getAttribute("adminLoggedIn") == null) {
            return List.of();
        }
        return enrollmentService.getAllEnrollments();
    }
    
    // ========== STATISTICS API ==========
    
    @GetMapping("/api/stats")
    @ResponseBody
    public Map<String, Object> getStats(HttpSession session) {
        Map<String, Object> stats = new HashMap<>();
        
        // Get ALL courses from database
        List<Course> allCourses = courseService.getAllCourses();
        stats.put("totalCourses", allCourses.size());
        
        // Get ALL students from database
        List<Student> allStudents = studentService.getAllStudents();
        stats.put("totalStudents", allStudents.size());
        
        // Get ALL enrollments from database
        List<Enrollment> allEnrollments = enrollmentService.getAllEnrollments();
        stats.put("totalEnrollments", allEnrollments.size());
        
        // Debug logging
        System.out.println("=== STATS DEBUG ===");
        System.out.println("Total Courses: " + allCourses.size());
        System.out.println("Total Students: " + allStudents.size());
        System.out.println("Total Enrollments: " + allEnrollments.size());
        
        return stats;
    }
}