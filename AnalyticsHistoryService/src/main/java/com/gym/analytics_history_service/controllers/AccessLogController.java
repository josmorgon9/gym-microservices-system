package com.gym.analytics_history_service.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gym.analytics_history_service.models.AccessLog;
import com.gym.analytics_history_service.services.AccessLogServiceImpl;

@RestController
@RequestMapping("/api/v0/access-logs")
public class AccessLogController {

	@Autowired
	AccessLogServiceImpl service;

	@GetMapping
	public ResponseEntity<?> list() {
		List<AccessLog> logs = service.findAll();
		return ResponseEntity.ok(logs);

	}

}
