package com.gym.member_service.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gym.member_service.models.Member;
import com.gym.member_service.services.MemberService;

@RestController
@RequestMapping("/api/v0/members")
public class MemberController {

	@Autowired
	MemberService service;

	@GetMapping
	public ResponseEntity<?> list() {
		List<Member> members = service.findAll();
		return ResponseEntity.ok(members);
	}

	@PostMapping
	public ResponseEntity<?> create(@RequestBody Member member) {
		Member newMember = service.save(member);
		return ResponseEntity.status(HttpStatus.CREATED).body(newMember);
	}

}
