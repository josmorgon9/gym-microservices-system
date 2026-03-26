package com.gym.member_service.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.gym.member_service.dto.AccessStatusDTO;
import com.gym.member_service.dto.MemberUpdateDTO;
import com.gym.member_service.dto.ParamsFilterDTO;
import com.gym.member_service.models.Member;
import com.gym.member_service.models.MemberStatus;
import com.gym.member_service.repositories.MemberRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MemberServiceImpl implements MemberService {

	@Autowired
	private MemberRepository repository;

	/**
	 *
	 * @param pageable (page, size, sort)
	 *
	 * @return page<member>
	 *
	 */
	@Override
	public Page<Member> findAll(Pageable pg) {
		Page<Member> members = repository.findAll(pg);
		return members;
	}

	/**
	 * 
	 * @param Member a guardar
	 * 
	 * @throws IllegalArgumentException en caso de que exista en la BD el
	 *                                  email/phone
	 * 
	 * @return member guardado en Oracle
	 * 
	 */
	@Override
	public Member save(Member member) {
		// Para no crear el id hasta validar el atributo único
		List<String> errores = new ArrayList<>();

		// Validar Email
		if (repository.existsByEmail(member.getEmail())) {
			errores.add("El Email '" + member.getEmail() + "' ya existe.");
		}

		// Validar Teléfono
		if (repository.existsByPhone(member.getPhone())) {
			errores.add("El teléfono '" + member.getPhone() + "' ya existe.");
		}

		if (!errores.isEmpty()) {
			String mensaje = errores.stream().collect(Collectors.joining(" | "));
			throw new IllegalArgumentException(mensaje);
		}

		return repository.save(member);
	}

	/**
	 * 
	 * @param Long id
	 * 
	 * @return Optional<Member>
	 * 
	 */

	@Override
	public Optional<Member> findById(Long id) {
		return repository.findById(id);
	}

	/**
	 * 
	 * @param Long            id del miembro a modificar
	 * @param MemberUpdateDTO atributos que se van a modificar
	 * 
	 * @return Optional<Member> miembro modificado
	 * 
	 */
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
			memberDb.setUpdatedAt(LocalDateTime.now());
			memberDb.setUpdatedBy("GYM_OWNER");
			Member updatedMember = repository.save(memberDb);
			return Optional.of(updatedMember);

		}
		return optMember;
	}

	/**
	 * 
	 * @param Long         id: id del miembro a modificar
	 * @param MemberStatus status: status al que va a cambiar el miembro
	 * 
	 * @return Optional<Member> miembro con el status modificado
	 * 
	 */

	@Override
	public Optional<Member> updateStatus(Long id, MemberStatus status) {
		Optional<Member> optMem = repository.findById(id);
		if (optMem.isPresent()) {
			Member memberDb = optMem.get();
			memberDb.setStatus(status);
			if (status.equals(MemberStatus.ACTIVE)) {
				memberDb.setLastPaymentDate(LocalDate.now());
				memberDb.setExpirationDate(LocalDate.now().plusMonths(1));
			}
			memberDb.setUpdatedAt(LocalDateTime.now());
			memberDb.setUpdatedBy("GYM_OWNER");
			Member updatedMember = repository.save(memberDb);
			return Optional.of(updatedMember);
		}
		return optMem;
	}

	/**
	 * 
	 * @param Long id: id del usuario
	 * 
	 * @return Optional<AccessStatusDTO>: DTO que consulta el micro2
	 * 
	 */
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

	/**
	 * 
	 * @param MemberStatus status
	 * 
	 * @return List<Member>: lista de miembros con el estado elegido, si hay muchos
	 *         usuarios quizás es mejor devolver un Page
	 */

	@Override
	public List<Member> findByStatus(MemberStatus status) {
		return repository.findByStatus(status);
	}

	/**
	 * 
	 * @param int     month: Mes a buscar en los usuarios que tienen cumpleaños en
	 *                la BD
	 * @param status: Estado por si no queremos consultar todos
	 * 
	 * @return List<Member>: lista con los miembros que cumplen los requisitos
	 * 
	 */
	@Override
	public List<Member> findByBirthMonthStatus(int month, MemberStatus status) {

		List<Member> allMembersStatus = (List<Member>) repository.findByStatus(status);
		List<Member> filteredMembers = new ArrayList<>();

		for (Member m : allMembersStatus) {
			if (m.getBirthDate() != null && m.getBirthDate().getMonthValue() == month) {
				filteredMembers.add(m);
			}
		}
		return filteredMembers;
	}

	/**
	 * 
	 * Cron que revisa diariamente los usuarios que tienen la mensualidad sin pagar
	 * y los marca como DEBTOR
	 * 
	 */
	// @Scheduled(fixedRate = 10000)
	@Scheduled(cron = "0 45 7 * * *")
	@Override
	public void checkSubscriptions() {
		log.info("Iniciando revisión automática de pagos...");

		List<Member> allMembersActive = (List<Member>) repository.findByStatus(MemberStatus.ACTIVE);
		LocalDate today = LocalDate.now();

		for (Member m : allMembersActive) {
			if (m.getExpirationDate() != null && today.isAfter(m.getExpirationDate())) {
				m.setStatus(MemberStatus.DEBTOR);
				m.setUpdatedAt(LocalDateTime.now());
				m.setUpdatedBy("CRON");
				repository.save(m);
				log.info("Socio marcado como deudor: " + m.getFirstName() + " " + m.getLastName() + " con ID: "
						+ m.getId());
			}
		}
	}

	/**
	 * 
	 * @param ParamsFilterDTO: dto con los atributos interesantes a filtar de un
	 *                         miembro
	 * 
	 * @return List<Member>: lista con los miembros que cumplen los requisitos
	 * 
	 */
	@Override
	public List<Member> findByParams(ParamsFilterDTO dto) {
		return repository.findByParams(
				// Si el nombre no es nulo, pongo los % para el LIKE
				dto.getFirstName() != null ? "%" + dto.getFirstName() + "%" : null,
				dto.getLastName() != null ? "%" + dto.getLastName() + "%" : null, dto.getBirthDate(), dto.getEmail(),
				dto.getPhone(), dto.getAddress() != null ? "%" + dto.getAddress() + "%" : null, dto.getUpdatedBy());
	}

}
