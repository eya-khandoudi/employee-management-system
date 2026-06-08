package com.eya.employeemanagement;

import com.eya.employeemanagement.infrastructure.config.DotenvLoader;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EmployeeManagementApplication {

	public static void main(String[] args) {
		DotenvLoader.loadFromDefaultLocations();
		SpringApplication.run(EmployeeManagementApplication.class, args);
	}

}
