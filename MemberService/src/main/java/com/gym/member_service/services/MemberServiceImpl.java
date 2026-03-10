package com.gym.member_service.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.gym.member_service.models.Member;
import com.gym.member_service.repositories.MemberRepository;

@Service
public class MemberServiceImpl implements MemberService {

	@Autowired
	private MemberRepository repository;

	@Override
	public List<Member> findAll() {
		List<Member> members = (List<Member>) repository.findAll();
		return members;
	}

	@Override
	public Member save(Member member) {
		return repository.save(member);
	}

	@Override
	public Optional<Member> findById(Long id) {
		// TODO Auto-generated method stub
		return Optional.empty();
	}

	@Override
	public Optional<Member> update(Long id) {
		// TODO Auto-generated method stub
		return Optional.empty();
	}

	@Override
	public Optional<Member> delete(Long id) {
		// TODO Auto-generated method stub
		return Optional.empty();
	}

}
