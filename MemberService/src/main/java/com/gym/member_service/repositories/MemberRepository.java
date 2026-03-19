package com.gym.member_service.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gym.member_service.models.Member;
import com.gym.member_service.models.MemberStatus;

public interface MemberRepository extends JpaRepository<Member, Long> {

	boolean existsByEmail(String email);

	boolean existsByPhone(String phone);
	
	List<Member> findByStatus(MemberStatus status);

}
