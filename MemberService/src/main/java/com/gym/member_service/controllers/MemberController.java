package com.gym.member_service.controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gym.member_service.dto.AccessStatusDTO;
import com.gym.member_service.dto.MemberUpdateDTO;
import com.gym.member_service.models.Member;
import com.gym.member_service.models.MemberStatus;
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

	@GetMapping("/{id}")
	public ResponseEntity<?> findId(@PathVariable Long id) {
		Optional<Member> optMember = service.findById(id);
		if (optMember.isPresent()) {
			return ResponseEntity.ok(optMember.get());
		} else {
			return ResponseEntity.notFound().build();
		}

	}

	@PutMapping("/{id}")
	public ResponseEntity<?> update(@PathVariable Long id, @RequestBody MemberUpdateDTO member) {
		Optional<Member> optMemUpd = service.update(id, member);
		if (optMemUpd.isPresent()) {
			return ResponseEntity.ok(optMemUpd);
		} else {
			return ResponseEntity.notFound().build();
		}
	}

	@PostMapping
	public ResponseEntity<?> create(@RequestBody Member member) {
		Member newMember = service.save(member);
		return ResponseEntity.status(HttpStatus.CREATED).body(newMember);
	}

	@PatchMapping("/{id}/set-active")
	public ResponseEntity<?> setActive(@PathVariable Long id) {
		Optional<Member> optMember = service.activate(id);
		if (optMember.isPresent()) {
			return ResponseEntity.ok(optMember.get());
		}
		return ResponseEntity.notFound().build();
	}

	@PatchMapping("/{id}/set-inactive")
	public ResponseEntity<?> setInactive(@PathVariable Long id) {
		Optional<Member> optMember = service.deactivate(id);
		if (optMember.isPresent()) {
			return ResponseEntity.ok(optMember.get());
		}
		return ResponseEntity.notFound().build();
	}

	@PatchMapping("/{id}/set-debtor")
	public ResponseEntity<?> setDebtor(@PathVariable Long id) {
		Optional<Member> optMember = service.markAsDebtor(id);
		if (optMember.isPresent()) {
			return ResponseEntity.ok(optMember.get());
		}
		return ResponseEntity.notFound().build();
	}

	@GetMapping("/{id}/access-status")
	public ResponseEntity<?> getAccessStatus(@PathVariable Long id) {
		Optional<AccessStatusDTO> access = service.checkAccessStatus(id);

		if (access.isPresent()) {
			return ResponseEntity.ok(access.get());
		}

		return ResponseEntity.notFound().build();
	}

	@GetMapping("/search-status")
	public ResponseEntity<List<Member>> findByStatus(@RequestParam MemberStatus status) {
		List<Member> filteredList = service.findByStatus(status);

		return ResponseEntity.ok(filteredList);
	}

	@GetMapping("/search")
	public ResponseEntity<List<Member>> searchByFullName(@RequestParam(required = false) String firstName,
			@RequestParam(required = false) String lastName) {

		List<Member> filteredList = service.findByFullName(firstName, lastName);

		return ResponseEntity.ok(filteredList);
	}

	@GetMapping("/search-month")
	public ResponseEntity<List<Member>> searchByMonth(@RequestParam int month) {

		if (month < 1 || month > 12) {
			return ResponseEntity.badRequest().build();
		}

		List<Member> filteredList = service.findByBirthMonth(month);
		
		return ResponseEntity.ok(filteredList);
	}

}
