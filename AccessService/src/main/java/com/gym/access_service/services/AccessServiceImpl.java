package com.gym.access_service.services;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.gym.access_service.clients.MemberClient;
import com.gym.access_service.dtos.AccessEventDTO;
import com.gym.access_service.dtos.AccessStatusDTO;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AccessServiceImpl {

	@Autowired
	private MemberClient memberClient;

	@Autowired
	private KafkaTemplate<String, AccessEventDTO> kafkaTemplate;

	// Topic definido en KafkaTopicConfig
	private static final String TOPIC = "gym-access-events";

	/**
	 * 
	 * @param id del usuario
	 * @return AccessEventDTO de entrada que viaja por Kafka
	 * 
	 */
	public AccessEventDTO eventEntry(Long id) {
		// 1. Preguntamos al Micro 1 (Feign)
		AccessStatusDTO status = memberClient.getAccessStatus(id);

		// 2. Creamos el evento
		AccessEventDTO event = AccessEventDTO.builder().memberId(status.getMemberId()).fullName(status.getFullName())
				.eventType("ENTRY").statusAtMoment(status.getStatus()).canAccess(status.isCanAccess())
				.timestamp(LocalDateTime.now()).build();

		// 3. Enviamos a Kafka (aunque se le deniegue el paso, nos interesa el log)
		kafkaTemplate.send(TOPIC, event);

		log.info("Evento de ENTRADA enviado a Kafka para socio {}. ¿Acceso concedido?: {}", id, status.isCanAccess());

		return event;
	}

	/**
	 * 
	 * @param id del usuario
	 * @return AccessEventDTO de salida que viaja por Kafka
	 * 
	 */
	public AccessEventDTO eventExit(Long id) {
		// 1. Preguntamos al Micro 1 (Feign)
		AccessStatusDTO status = memberClient.getAccessStatus(id);

		// 2. Creamos el evento
		AccessEventDTO event = AccessEventDTO.builder().memberId(status.getMemberId()).fullName(status.getFullName())
				.eventType("EXIT").statusAtMoment(status.getStatus()).canAccess(true) // se puede salir siempre
				.timestamp(LocalDateTime.now()).build();

		// 3. Enviamos a Kafka
		kafkaTemplate.send(TOPIC, event);
		log.info("Evento de SALIDA enviado a Kafka para socio: {}", id);

		return event;
	}
}
