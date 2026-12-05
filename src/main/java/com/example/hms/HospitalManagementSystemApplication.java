package com.example.hms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Project Name : Hospital Management System
 * Module       : Application Bootstrap
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Starts the Spring Boot application and triggers component scanning,
 * auto-configuration and datasource initialization.
 */

@SpringBootApplication
public class HospitalManagementSystemApplication {

	public static void main(String[] args) {

		// Boot the embedded server and the Spring application context
		SpringApplication.run(HospitalManagementSystemApplication.class, args);
	}

}
