package com.gym.history_service.services;

import static org.mockito.Mockito.verify;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gym.history_service.models.AccessLog;
import com.gym.history_service.repositories.AccessLogRepository;

@ExtendWith(MockitoExtension.class)
public class AccessLogServiceImplTest {

	@Mock
	private AccessLogRepository repository; // Simulación MongoDB

	@InjectMocks
	private AccessLogServiceImpl service;

	@Test
	void testConsumeAccessEvent() {
		// GIVEN: Creamos un evento de log falso
		AccessLog mockLog = new AccessLog();
		mockLog.setMemberId(1L);
		mockLog.setFullName("Pepe Botella");
		mockLog.setEventType("ENTRY");
		mockLog.setStatusAtMoment("ACTIVE");
		mockLog.setTimestamp(LocalDateTime.now());
		mockLog.setCanAccess(true);

		// WHEN: Ejecutamos el método que tiene el @KafkaListener
		service.consumeAccessEvent(mockLog);

		// THEN: Verificamos que el repositorio de MongoDB intentó guardar el log
		verify(repository).save(mockLog);

	}

}
