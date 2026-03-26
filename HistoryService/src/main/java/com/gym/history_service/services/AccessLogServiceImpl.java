package com.gym.history_service.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.gym.history_service.models.AccessLog;
import com.gym.history_service.repositories.AccessLogRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AccessLogServiceImpl {

	@Autowired
	private AccessLogRepository repository;

	@KafkaListener(topics = "gym-access-events", groupId = "gym-history-group")
	/**
	 * 
	 * @param event: recibido por Kafka del micro2 que se guarda en Mongo
	 * 
	 */
	public void consumeAccessEvent(AccessLog event) {
		log.info("Mensaje recibido desde Kafka: Socio {} - Evento: {}", event.getFullName(), event.getEventType());

		repository.save(event);

		log.info("Evento gaurdado en MongoDB correctamente.");
	}

}
