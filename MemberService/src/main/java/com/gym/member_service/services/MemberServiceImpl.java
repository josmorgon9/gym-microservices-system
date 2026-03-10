package com.gym.member_service.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.gym.member_service.dto.MemberUpdateDTO;
import com.gym.member_service.models.Member;
import com.gym.member_service.models.MemberStatus;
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
		Optional<Member> optMember = repository.findById(id);
		return optMember;
	}

	@Override
	public Optional<Member> update(Long id, MemberUpdateDTO memberDTO) {
		Optional<Member> optMember = repository.findById(id);
		if (optMember.isPresent()) {
			Member memberDb = optMember.get();
			if (memberDTO.getFirstName() != null) {
				memberDb.setFirstName(memberDTO.getFirstName());
			}
			if (memberDTO.getLastName() != null) {
				memberDb.setLastName(memberDTO.getLastName());
			}
			if (memberDTO.getBirthDate() != null) {
				memberDb.setBirthDate(memberDTO.getBirthDate());
			}
			if (memberDTO.getEmail() != null) {
				memberDb.setEmail(memberDTO.getEmail());
			}
			if (memberDTO.getPhone() != null) {
				memberDb.setPhone(memberDTO.getPhone());
			}
			if (memberDTO.getAddress() != null) {
				memberDb.setAddress(memberDTO.getAddress());
			}
			Member updatedMember = repository.save(memberDb);
			return Optional.of(updatedMember);

		}
		return optMember;
	}

	@Override
	public Optional<Member> activate(Long id) {
		Optional<Member> optMem = repository.findById(id);
		if (optMem.isPresent()) {
			Member memberDb = optMem.get();
			memberDb.setStatus(MemberStatus.ACTIVE);
			Member updatedMember = repository.save(memberDb);
			return Optional.of(updatedMember);
		}
		return optMem;
	}

	@Override
	public Optional<Member> deactivate(Long id) {
		Optional<Member> optMem = repository.findById(id);
		if (optMem.isPresent()) {
			Member memberDb = optMem.get();
			memberDb.setStatus(MemberStatus.INACTIVE);
			Member updatedMember = repository.save(memberDb);
			return Optional.of(updatedMember);
		}
		return optMem;
	}

	@Override
	public Optional<Member> markAsDebtor(Long id) {
		Optional<Member> optMem = repository.findById(id);
		if (optMem.isPresent()) {
			Member memberDb = optMem.get();
			memberDb.setStatus(MemberStatus.DEBTOR);
			Member updatedMember = repository.save(memberDb);
			return Optional.of(updatedMember);
		}
		return optMem;
	}

}
