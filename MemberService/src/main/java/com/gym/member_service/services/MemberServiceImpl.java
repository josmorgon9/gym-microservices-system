package com.gym.member_service.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.gym.member_service.dto.AccessStatusDTO;
import com.gym.member_service.dto.MemberUpdateDTO;
import com.gym.member_service.models.Member;
import com.gym.member_service.models.MemberStatus;
import com.gym.member_service.repositories.MemberRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MemberServiceImpl implements MemberService {

	@Autowired
	private MemberRepository repository;

	@Override
	public Page<Member> findAll(Pageable pg) {
		Page<Member> members = repository.findAll(pg);
		return members;
	}

	@Override
	public Member save(Member member) {
		// Para no crear el id hasta validar el atributo único
		if (repository.existsByEmail(member.getEmail())) {
			throw new IllegalArgumentException("El Email " + member.getEmail() + " ya existe en la base de datos.");
		}

		if (repository.existsByPhone(member.getPhone())) {
			throw new IllegalArgumentException("El teléfono " + member.getPhone() + " ya existe en la base de datos.");
		}

		return repository.save(member);
	}

	@Override
	public Optional<Member> findById(Long id) {
		return repository.findById(id);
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

	// Unir las 2 funciones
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

	@Override
	public Optional<Member> updateStatus(Long id, MemberStatus status) {
		Optional<Member> optMem = repository.findById(id);

		if (optMem.isPresent()) {
			Member memberDb = optMem.get();
			memberDb.setStatus(status);
			Member updatedMember = repository.save(memberDb);
			return Optional.of(updatedMember);
		}

		return optMem;
	}
	
	@Override
	public Optional<Member> renewSubscription(Long id) {
		Optional<Member> optMem = repository.findById(id);
		if (optMem.isPresent()) {
			Member memberDb = optMem.get();
			memberDb.setStatus(MemberStatus.ACTIVE);
			memberDb.setLastPaymentDate(LocalDate.now());
			memberDb.setExpirationDate(LocalDate.now().plusMonths(1));
			Member updatedMember = repository.save(memberDb);
			return Optional.of(updatedMember);
		}
		return Optional.empty();
	}

	@Override
	public Optional<AccessStatusDTO> checkAccessStatus(Long id) {
		Optional<Member> optMem = repository.findById(id);
		if (optMem.isPresent()) {
			Member member = optMem.get();

			boolean active = MemberStatus.ACTIVE.equals(member.getStatus());

			String message = active ? "Acceso concedido" : "Acceso denegado: El socio no está activo";

			AccessStatusDTO response = new AccessStatusDTO(member.getId(),
					member.getFirstName() + " " + member.getLastName(), active, member.getStatus().name(), message);

			return Optional.of(response);
		}

		return Optional.empty();
	}

	@Override
	public List<Member> findByStatus(MemberStatus status) {
		return repository.findByStatus(status);
	}

	@Override
	public List<Member> findByFullName(String firstName, String lastName) {
		List<Member> allMembers = (List<Member>) repository.findAll();
		List<Member> filteredMembers = new ArrayList<>();

		for (Member m : allMembers) {
			if ((firstName == null || m.getFirstName().toLowerCase().contains(firstName.toLowerCase()))
					&& (lastName == null || m.getLastName().toLowerCase().contains(lastName.toLowerCase()))) {
				filteredMembers.add(m);
			}
		}
		return filteredMembers;
	}

	public List<Member> findByBirthMonth(int month) {

		List<Member> allMembers = (List<Member>) repository.findAll();
		List<Member> filteredMembers = new ArrayList<>();

		for (Member m : allMembers) {
			if (m.getBirthDate() != null && m.getBirthDate().getMonthValue() == month) {
				filteredMembers.add(m);
			}
		}
		return filteredMembers;
	}



	// @Scheduled(fixedRate = 10000)
	// Interesa hacer un paquete solo de crons
	@Scheduled(cron = "0 45 7 * * *")
	public void checkSubscriptions() {
		log.info("Iniciando revisión automática de pagos...");

		List<Member> allMembers = (List<Member>) repository.findAll();
		LocalDate today = LocalDate.now();

		for (Member m : allMembers) {
			if (m.getStatus() == MemberStatus.ACTIVE) {
				if (m.getExpirationDate() != null && today.isAfter(m.getExpirationDate())) {
					m.setStatus(MemberStatus.DEBTOR);
					repository.save(m);
					log.info("Socio marcado como deudor: " + m.getFirstName() + " " + m.getLastName());
				}
			}
		}
	}

	@Override
	public Optional<Member> findByParams(String firstName, String lastName, LocalDate birthDate, String email,
			String phone, String address, MemberStatus status, LocalDateTime createdAt, LocalDate lastPaymentDate,
			LocalDate expirationDate) { // objeto busqueda como parametros y devolver una lista de miembros

		List<Member> allMembers = (List<Member>) repository.findAll();

		for (Member m : allMembers) {
			if ((firstName == null
					|| (m.getFirstName() != null && m.getFirstName().toLowerCase().contains(firstName.toLowerCase())))
					&& (lastName == null || (m.getLastName() != null
							&& m.getLastName().toLowerCase().contains(lastName.toLowerCase())))
					&& (birthDate == null || birthDate.equals(m.getBirthDate()))
					&& (email == null || (m.getEmail() != null && m.getEmail().equalsIgnoreCase(email)))
					&& (phone == null || phone.equals(m.getPhone()))
					&& (address == null
							|| (m.getAddress() != null && m.getAddress().toLowerCase().contains(address.toLowerCase())))
					&& (status == null || status.equals(m.getStatus()))
					&& (createdAt == null || createdAt.equals(m.getCreatedAt()))
					&& (lastPaymentDate == null || lastPaymentDate.equals(m.getLastPaymentDate()))
					&& (expirationDate == null || expirationDate.equals(m.getExpirationDate()))) {

				return Optional.of(m);
			}
		}

		return Optional.empty();
	}

}
