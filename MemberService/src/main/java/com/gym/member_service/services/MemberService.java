package com.gym.member_service.services;

import java.util.List;
import java.util.Optional;

import com.gym.member_service.dto.MemberUpdateDTO;
import com.gym.member_service.models.Member;

public interface MemberService {

	List<Member> findAll();

	Member save(Member member);

	Optional<Member> findById(Long id);

	Optional<Member> update(Long id, MemberUpdateDTO member);

	Optional<Member> activate(Long id);

	Optional<Member> deactivate(Long id);

	Optional<Member> markAsDebtor(Long id);
}
