package com.gym.access_service.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
	void testEventEntry() {
		// GIVEN: Respuesta del Micro 1
		Long id = 1L;
		AccessStatusDTO mockStatus = new AccessStatusDTO();
		mockStatus.setMemberId(id);
		mockStatus.setFullName("Pepe Botella");
		mockStatus.setStatus("ACTIVE");
		mockStatus.setCanAccess(true);

		// WHEN
		when(memberClient.getAccessStatus(id)).thenReturn(mockStatus);

		// Captor para obtener el evento que se enviará a Kafka, puesto que la función
		// devuelve un void
		ArgumentCaptor<AccessEventDTO> capturador = ArgumentCaptor.forClass(AccessEventDTO.class);

		AccessEventDTO resultado = accessService.eventEntry(id);

		// THEN: Verificamos que se envió a Kafka el topic y el objeto correcto
		verify(kafkaTemplate).send(eq("gym-access-events"), capturador.capture());

		AccessEventDTO eventoEnviado = capturador.getValue();

		assertEquals("ENTRY", eventoEnviado.getEventType());
		assertEquals("Pepe Botella", eventoEnviado.getFullName());
		assertTrue(eventoEnviado.isCanAccess());
		assertNotNull(eventoEnviado.getTimestamp());

		// Comprobacion de que lo que devuelve el método (resultado)
		// es lo mismo que lo que se envía a Kafka (eventoEnviado)
		assertEquals(resultado, eventoEnviado);
	}

	@Test
	void testEventExit() {
		// GIVEN: Respuesta del Micro 1
		Long id = 1L;
		AccessStatusDTO mockStatus = new AccessStatusDTO();
		mockStatus.setMemberId(id);
		mockStatus.setFullName("Pepe Botella");
		mockStatus.setStatus("INACTIVE");
		mockStatus.setCanAccess(false);

		// WHEN
		when(memberClient.getAccessStatus(id)).thenReturn(mockStatus);

		// Captor para obtener el evento que se enviará a Kafka, puesto que la función
		// devuelve un void
		ArgumentCaptor<AccessEventDTO> capturador = ArgumentCaptor.forClass(AccessEventDTO.class);

		AccessEventDTO resultado = accessService.eventExit(id);

		// THEN: Verificamos que se envió a Kafka el topic y el objeto correcto
		verify(kafkaTemplate).send(eq("gym-access-events"), capturador.capture());

		AccessEventDTO eventoEnviado = capturador.getValue();

		assertEquals("EXIT", eventoEnviado.getEventType());
		assertEquals("Pepe Botella", eventoEnviado.getFullName());
		assertTrue(eventoEnviado.isCanAccess()); // Se le permite salir (cambia de false a true)
		assertNotNull(eventoEnviado.getTimestamp());

		// Verificamos que el objeto devuelto y el enviado son el mismo
		assertEquals(resultado, eventoEnviado);
	}

}
