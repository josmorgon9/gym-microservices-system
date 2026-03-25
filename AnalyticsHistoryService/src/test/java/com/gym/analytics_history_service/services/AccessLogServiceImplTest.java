package com.gym.analytics_history_service.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gym.analytics_history_service.dtos.HourPersonsDTO;
import com.gym.analytics_history_service.models.AccessLog;
import com.gym.analytics_history_service.repositories.AccessLogRepository;

@ExtendWith(MockitoExtension.class)
public class AccessLogServiceImplTest {

	@Mock
	private AccessLogRepository repository;

	@InjectMocks
	private AccessLogServiceImpl service;

	@Test
	void testGetPeakHours() {
		// GIVEN: Creamos los logs con Builder
		AccessLog log1 = AccessLog.builder().timestamp(LocalDateTime.of(2025, 1, 1, 10, 30)).eventType("ENTRY").build();

		AccessLog log2 = AccessLog.builder().timestamp(LocalDateTime.of(2025, 1, 1, 10, 45)).eventType("ENTRY").build();

		AccessLog log3 = AccessLog.builder().timestamp(LocalDateTime.of(2025, 1, 1, 11, 15)).eventType("ENTRY").build();

		// WHEN
		when(repository.findByTimestampBetweenAndEventTypeAndStatusAtMomentOrderByTimestampAsc(any(), any(), any(),
				any())).thenReturn(List.of(log1, log2, log3));

		List<HourPersonsDTO> resultado = service.getPeakHours(LocalDate.now(), LocalDate.now(), "ENTRY", "ACTIVE");

		// THEN
		assertEquals(2L, resultado.get(10).getPersons(), "A las 10:00 debe haber 2 personas");
		assertEquals(1L, resultado.get(11).getPersons(), "A las 11:00 debe haber 1 persona");
		assertEquals(0L, resultado.get(12).getPersons(), "A las 12:00 debe haber 0 personas");
	}

	@Test
	void testGetCurrentPersons() {
		// GIVEN

		// Socio 1: Se queda dentro
		AccessLog e1 = AccessLog.builder().memberId(1L).eventType("ENTRY").build();

		// Socio 2: Entra y sale (no cuenta)
		AccessLog e2 = AccessLog.builder().memberId(2L).eventType("ENTRY").build();
		AccessLog s2 = AccessLog.builder().memberId(2L).eventType("EXIT").build();

		// Socio 3: Entra
		AccessLog e3 = AccessLog.builder().memberId(3L).eventType("ENTRY").build();

		// WHEN
		when(repository.findByTimestampBetweenOrderByTimestampAsc(any(), any())).thenReturn(List.of(e1, e2, s2, e3));

		String resultado = service.getCurrentPersons();

		// THEN: 1 y 3 están dentro = 2 personas.
		assertTrue(resultado.contains("2 personas"));
	}

}
