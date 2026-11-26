package com.example.courseregistration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class OnlineCourseRegisterationPortalApplication {

	public static void main(String[] args) {
		SpringApplication.run(OnlineCourseRegisterationPortalApplication.class, args);
		System.out.println("\n========================================");
        System.out.println("🚀 COURSE REGISTRATION PORTAL STARTED!");
        System.out.println("========================================");
        System.out.println("📱 Student Portal: http://localhost:8080");
        System.out.println("👑 Admin Portal: http://localhost:8080/admin");
        System.out.println("========================================\n");
	}

}
