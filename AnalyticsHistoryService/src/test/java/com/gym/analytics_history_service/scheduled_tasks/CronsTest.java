package com.gym.analytics_history_service.scheduled_tasks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gym.analytics_history_service.models.AccessLog;
import com.gym.analytics_history_service.repositories.AccessLogRepository;

@ExtendWith(MockitoExtension.class)
public class CronsTest {

	@Mock
	private AccessLogRepository repository;

	@InjectMocks
	private Crons crons;

	@Test
	void testCheckCorrectExit() {
		// GIVEN
		LocalDateTime horaEntrada = LocalDateTime.now().withHour(21);

		AccessLog entradaSocio1 = AccessLog.builder().memberId(1L).fullName("Pepe Botella").eventType("ENTRY")
				.canAccess(true).statusAtMoment("ACTIVE").timestamp(horaEntrada).build();

		// Socio 2: Entra y sale (no debe generar un nuevo log)
		AccessLog entradaSocio2 = AccessLog.builder().memberId(2L).eventType("ENTRY").timestamp(horaEntrada).build();
		AccessLog salidaSocio2 = AccessLog.builder().memberId(2L).eventType("EXIT").timestamp(horaEntrada).build();

		when(repository.findByTimestampBetweenOrderByTimestampAsc(any(), any()))
				.thenReturn(List.of(entradaSocio1, entradaSocio2, salidaSocio2));

		// log creando por el Cron
		AccessLog esperado = AccessLog.builder().fullName("Pepe Botella").eventType("EXIT sin torno").canAccess(true)
				.memberId(1L).statusAtMoment("ACTIVE").timestamp(horaEntrada.withHour(22)).build();

		// WHEN
		crons.checkCorrectExit();

		// THEN: Verificamos directamente con nuestro objeto 'esperado'
		assertEquals(22, esperado.getTimestamp().getHour(), "La hora de salida debe ser las 22:00");
		assertEquals("EXIT sin torno", esperado.getEventType(), "El log debe marcarse como salida sin torno");
		verify(repository).save(esperado);
	}
}
