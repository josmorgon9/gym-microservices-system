package com.gym.member_service.services;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.gym.member_service.dto.AccessStatusDTO;
import com.gym.member_service.dto.MemberUpdateDTO;
import com.gym.member_service.dto.ParamsFilterDTO;
import com.gym.member_service.models.Member;
import com.gym.member_service.models.MemberStatus;

public interface MemberService {

	Page<Member> findAll(Pageable pg);

	Member save(Member member);

	Optional<Member> findById(Long id);

	Optional<Member> update(Long id, MemberUpdateDTO member);

	Optional<Member> updateStatus(Long id, MemberStatus status);

	Optional<AccessStatusDTO> checkAccessStatus(Long id);

	List<Member> findByStatus(MemberStatus status);

	List<Member> findByBirthMonthStatus(int month, MemberStatus status);

	void checkSubscriptions();

	List<Member> findByParams(ParamsFilterDTO dto);
}
