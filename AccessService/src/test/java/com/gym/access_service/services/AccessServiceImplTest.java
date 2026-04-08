package com.gym.access_service.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import com.gym.access_service.clients.MemberClient;
import com.gym.access_service.dtos.AccessEventDTO;
import com.gym.access_service.dtos.AccessStatusDTO;

@ExtendWith(MockitoExtension.class)
public class AccessServiceImplTest {

	@Mock
	private MemberClient memberClient; // Simulamos llamada al micro1

	@Mock
	private KafkaTemplate<String, AccessEventDTO> kafkaTemplate; // Simulamos Kafka

	@InjectMocks
	private AccessServiceImpl accessService;

	@Test
	void testEventEntry() throws Exception {
		// GIVEN: consulta al micro1
		Long id = 1L;
		AccessStatusDTO mockStatus = new AccessStatusDTO();
		mockStatus.setMemberId(id);
		mockStatus.setFullName("Pepe Botella");
		mockStatus.setStatus("ACTIVE");
		mockStatus.setCanAccess(true);

		// WHEN
		when(memberClient.getAccessStatus(id)).thenReturn(mockStatus);

		// Lo que devulve la función es el mismo objeto que se enviará a Kafka
		AccessEventDTO resultado = accessService.eventEntry(id);

		// THEN
		assertEquals("ENTRY", resultado.getEventType(), "El tipo de evento debe ser entrada");
		assertEquals("Pepe Botella", resultado.getFullName());
		assertTrue(resultado.isCanAccess());
		assertNotNull(resultado.getTimestamp(), "El Service debe generar una fecha");

		// Verificamos el envío a Kafka usando el objeto devuelto por la funcion
		verify(kafkaTemplate).send(eq("gym-access-events"), eq(resultado));
	}

	@Test
	void testEventExit() throws Exception {
		// GIVEN: consulta al micro1
		Long id = 1L;
		AccessStatusDTO mockStatus = new AccessStatusDTO();
		mockStatus.setMemberId(id);
		mockStatus.setFullName("Pepe Botella");
		mockStatus.setStatus("INACTIVE");
		mockStatus.setCanAccess(false); // Viene como false del Micro 1

		// WHEN
		when(memberClient.getAccessStatus(id)).thenReturn(mockStatus);

		AccessEventDTO resultado = accessService.eventExit(id);

		// THEN
		assertEquals("EXIT", resultado.getEventType(), "El tipo de evento debe ser salida");
		assertTrue(resultado.isCanAccess(), "Se permite la salida siempre (de false a true)");
		assertEquals("Pepe Botella", resultado.getFullName());
		assertNotNull(resultado.getTimestamp(), "El Service debe generar una fecha");

		// Verificamos el envío a Kafka usando el objeto devuelto por la funcion
		verify(kafkaTemplate).send(eq("gym-access-events"), eq(resultado));
	}

}
