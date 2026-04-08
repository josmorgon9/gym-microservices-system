package com.gym.access_service.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gym.access_service.clients.MemberClient;
import com.gym.access_service.dtos.AccessEventDTO;
import com.gym.access_service.dtos.AccessStatusDTO;
import com.gym.access_service.services.AccessServiceImpl;

@RestController
@RequestMapping("/api/v0/access")
public class AccessController {

	@Autowired
	private MemberClient memberClient;

	@Autowired
	private AccessServiceImpl service;

	@GetMapping("/test-connection/{id}")
	public ResponseEntity<AccessStatusDTO> test(@PathVariable Long id) {
		AccessStatusDTO response = memberClient.getAccessStatus(id);
		return ResponseEntity.ok(response);
	}

	@PostMapping("/entry/{id}")
	public ResponseEntity<?> entry(@PathVariable Long id) throws Exception {
		AccessEventDTO response = service.eventEntry(id);
		return ResponseEntity.ok(response);
	}

	@PostMapping("/exit/{id}")
	public ResponseEntity<?> exit(@PathVariable Long id) throws Exception {
		AccessEventDTO response = service.eventExit(id);
		return ResponseEntity.ok(response);
	}
}
