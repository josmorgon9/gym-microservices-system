package com.gym.member_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gym.member_service.models.Member;

public interface MemberRepository extends JpaRepository<Member, Long> {

	boolean existsByEmail(String email);

	boolean existsByPhone(String phone);

}
