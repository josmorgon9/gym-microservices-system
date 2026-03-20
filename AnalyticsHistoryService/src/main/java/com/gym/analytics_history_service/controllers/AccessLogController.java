package com.gym.analytics_history_service.controllers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gym.analytics_history_service.dtos.HourPersonsDTO;
import com.gym.analytics_history_service.models.AccessLog;
import com.gym.analytics_history_service.services.AccessLogServiceImpl;

@RestController
@RequestMapping("/api/v0/access-logs")
public class AccessLogController {

	@Autowired
	AccessLogServiceImpl service;

	@GetMapping
	public ResponseEntity<?> list(Pageable pg) {
		Page<AccessLog> page = service.findAllPaged(pg);
		return ResponseEntity.ok(page);

	}

	@GetMapping("/date-minutes")
	public ResponseEntity<?> checkLogsDateHour(@RequestParam LocalDateTime start, @RequestParam int minutes) {

		if (minutes < 0) {
			return ResponseEntity.badRequest().build();
		}

		List<AccessLog> logs = service.findLogsByTime(start, minutes);

		return ResponseEntity.ok(logs);
	}

	@PostMapping
	public ResponseEntity<?> create(@RequestBody AccessLog log) {
		AccessLog newLog = service.save(log);
		return ResponseEntity.status(HttpStatus.CREATED).body(newLog);
	}

	@GetMapping("/todayByStatus")
	public ResponseEntity<?> searchLogsTodayStatus(@RequestParam String status) {
		List<AccessLog> logs = service.findLogsByStatusToday(status);
		return ResponseEntity.ok(logs);
	}

	@GetMapping("/logsByHour")
	public ResponseEntity<?> logsByHour(@RequestParam LocalDate start, LocalDate end) {
		List<HourPersonsDTO> res = service.getPeakHours(start, end);
		return ResponseEntity.ok(res);
	}

	@GetMapping("/currentPersons")
	public ResponseEntity<?> currentPersons() {
		return ResponseEntity.ok(service.getCurrentPersons());
	}

}
