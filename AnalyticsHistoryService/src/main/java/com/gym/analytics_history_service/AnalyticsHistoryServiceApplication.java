package com.gym.analytics_history_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AnalyticsHistoryServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(AnalyticsHistoryServiceApplication.class, args);
	}

}
