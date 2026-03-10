package com.gym.member_service.repositories;

import org.springframework.data.repository.CrudRepository;

import com.gym.member_service.models.Member;

public interface MemberRepository extends CrudRepository<Member, Long>{

}
