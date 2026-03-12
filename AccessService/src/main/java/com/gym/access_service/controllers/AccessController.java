package com.gym.access_service.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gym.access_service.clients.MemberClient;
import com.gym.access_service.dtos.AccessStatusDTO;

@RestController
@RequestMapping("/api/v0/access")
public class AccessController {

	@Autowired
	private MemberClient memberClient;

	@GetMapping("/test-connection/{id}")
	public ResponseEntity<AccessStatusDTO> test(@PathVariable Long id) {
		AccessStatusDTO response = memberClient.getAccessStatus(id);
		return ResponseEntity.ok(response);
	}
}
