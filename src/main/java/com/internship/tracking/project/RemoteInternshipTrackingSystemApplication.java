package com.internship.tracking.project;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RemoteInternshipTrackingSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(RemoteInternshipTrackingSystemApplication.class, args);
	}

}
