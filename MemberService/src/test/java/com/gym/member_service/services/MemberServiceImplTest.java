package com.gym.member_service.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gym.member_service.dto.AccessStatusDTO;
import com.gym.member_service.dto.MemberUpdateDTO;
import com.gym.member_service.models.Member;
import com.gym.member_service.models.MemberStatus;
import com.gym.member_service.repositories.MemberRepository;

@ExtendWith(MockitoExtension.class)
public class MemberServiceImplTest {

	@Mock
	private MemberRepository repository; // Simulación del repositorio

	@InjectMocks
	private MemberServiceImpl service; // Inyecta el mock anterior en el service real

	@Test
	void testSaveUniques() {
		// GIVEN
		Member member = new Member();
		member.setEmail("test@gym.com");
		member.setPhone("12345");

		// WHEN
		when(repository.existsByEmail("test@gym.com")).thenReturn(true);
		when(repository.existsByPhone("12345")).thenReturn(true);

		// THEN
		assertThrows(IllegalArgumentException.class, () -> {
			service.save(member);
		});

		verify(repository, never()).save(any());
	}

	@Test
	void testSaveExito() {
		// GIVEN
		Member member = new Member();
		member.setEmail("test@gym.com");
		member.setPhone("12345");

		// WHEN
		when(repository.existsByEmail(any())).thenReturn(false);
		when(repository.existsByPhone(any())).thenReturn(false);
		when(repository.save(any())).thenReturn(member);

		Member resultado = service.save(member);

		// THEN
		assertNotNull(resultado);
		verify(repository).save(member);
	}

	@Test
	void testUpdateStatus() {
		// GIVEN
		Long id = 1L;
		Member memberDb = new Member();
		memberDb.setId(id);
		memberDb.setStatus(MemberStatus.DEBTOR);

		// WHEN
		when(repository.findById(id)).thenReturn(Optional.of(memberDb));
		when(repository.save(any())).thenAnswer(i -> i.getArgument(0)); // Devuelve el objeto recibido para ver los
																		// cambios del Service

		Optional<Member> result = service.updateStatus(id, MemberStatus.ACTIVE);

		// THEN
		assertTrue(result.isPresent());
		assertEquals(MemberStatus.ACTIVE, result.get().getStatus());
		assertEquals(LocalDate.now(), result.get().getLastPaymentDate());
		assertEquals(LocalDate.now().plusMonths(1), result.get().getExpirationDate());
		assertEquals("GYM_OWNER", result.get().getUpdatedBy());
		verify(repository).save(any());
	}

	@Test
	void testUpdate() {
		// GIVEN
		Long id = 1L;
		Member memberDb = new Member();
		memberDb.setId(id);
		memberDb.setFirstName("Original");
		memberDb.setPhone("123456");
		memberDb.setEmail("og@email.com");

		MemberUpdateDTO dto = new MemberUpdateDTO();
		dto.setFirstName("Modificado"); // Cambio de nombre e email
		dto.setEmail("modificado@email.com");

		// WHEN
		when(repository.findById(id)).thenReturn(Optional.of(memberDb));
		when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

		Optional<Member> result = service.update(id, dto);

		// THEN
		assertTrue(result.isPresent());
		assertEquals("Modificado", result.get().getFirstName());
		assertEquals("modificado@email.com", result.get().getEmail());
		assertEquals("123456", result.get().getPhone()); // El teléfono sigue igual
		assertEquals("GYM_OWNER", result.get().getUpdatedBy());
		assertNotNull(result.get().getUpdatedAt());
	}

	@Test
	void testCheckAccessStatus() {
		// GIVEN
		Long id = 1L;
		Member inactiveMember = new Member();
		inactiveMember.setId(id);
		inactiveMember.setFirstName("Pepe");
		inactiveMember.setLastName("Botella");
		inactiveMember.setStatus(MemberStatus.DEBTOR);

		// WHEN
		when(repository.findById(id)).thenReturn(Optional.of(inactiveMember));

		Optional<AccessStatusDTO> result = service.checkAccessStatus(id);

		// THEN
		assertTrue(result.isPresent());
		assertFalse(result.get().isCanAccess());
		assertTrue(result.get().getMessage().contains("Acceso denegado"));
	}

	@Test
	void testCheckSubscriptions() {
		// GIVEN
		Member expiredMember = new Member();
		expiredMember.setId(1L);
		expiredMember.setFirstName("Juan");
		expiredMember.setStatus(MemberStatus.ACTIVE);
		expiredMember.setExpirationDate(LocalDate.now().minusDays(1)); // AYER (Expirado)

		List<Member> activeMembers = List.of(expiredMember);

		// WHEN
		when(repository.findByStatus(MemberStatus.ACTIVE)).thenReturn(activeMembers);

		service.checkSubscriptions();

		// THEN
		assertEquals(MemberStatus.DEBTOR, expiredMember.getStatus());
		assertEquals("CRON", expiredMember.getUpdatedBy());
		verify(repository).save(expiredMember);
	}

	@Test
	void testFindByBirthMonthStatus() {
		// GIVEN
		int mesBuscado = 5; // Mayo
		MemberStatus status = MemberStatus.ACTIVE;

		// Socio 1: Coincide (Mayo)
		Member m1 = new Member();
		m1.setFirstName("Socio Mayo");
		m1.setBirthDate(LocalDate.of(1990, 5, 22));

		// Socio 2: No coincide (Agosto)
		Member m2 = new Member();
		m2.setFirstName("Socio Agosto");
		m2.setBirthDate(LocalDate.of(1990, 8, 22));

		// Socio 3: Fecha nula
		Member m3 = new Member();
		m3.setFirstName("Socio Sin Fecha");
		m3.setBirthDate(null);

		// WHEN
		// Simulamos que el rep devuelve los 3 socios para ese estado
		when(repository.findByStatus(status)).thenReturn(List.of(m1, m2, m3));

		List<Member> result = service.findByBirthMonthStatus(mesBuscado, status);

		// THEN
		assertEquals(1, result.size());
		assertEquals("Socio Mayo", result.get(0).getFirstName());

		verify(repository).findByStatus(status);
	}

}
