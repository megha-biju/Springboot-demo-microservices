package com.techie.microservices.notification;

import org.springframework.boot.SpringApplication;

import com.demo.microservices.notification.NotificationServiceApplication;

public class TestNotificationServiceApplication {

	public static void main(String[] args) {
		SpringApplication.from(NotificationServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
