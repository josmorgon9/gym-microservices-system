package com.gym.member_service.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.gym.member_service.dto.AccessStatusDTO;
import com.gym.member_service.dto.MemberUpdateDTO;
import com.gym.member_service.models.Member;
import com.gym.member_service.models.MemberStatus;


public interface MemberService {

	Page<Member> findAll(Pageable pg);

	Member save(Member member);

	Optional<Member> findById(Long id);

	Optional<Member> update(Long id, MemberUpdateDTO member);

	Optional<Member> activate(Long id);

	Optional<Member> deactivate(Long id);

	Optional<Member> markAsDebtor(Long id);
	
	Optional<Member> updateStatus(Long id, MemberStatus status);

	Optional<AccessStatusDTO> checkAccessStatus(Long id);

	List<Member> findByStatus(MemberStatus status);

	List<Member> findByFullName(String firstName, String lastName);

	List<Member> findByBirthMonth(int month);

	Optional<Member> renewSubscription(Long id);

	void checkSubscriptions();

	Optional<Member> findByParams(String firstName, String lastName, LocalDate birthDate, String email, String phone,
			String address, MemberStatus status, LocalDateTime createdAt, LocalDate lastPaymentDate,
			LocalDate expirationDate);
}
