package com.gym.access_service.services;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.gym.access_service.clients.MemberClient;
import com.gym.access_service.dtos.AccessEventDTO;
import com.gym.access_service.dtos.AccessStatusDTO;
import com.gym.access_service.utils.QRCodeGenerator;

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
	 * @throws Exception
	 * 
	 */
	public AccessEventDTO eventEntry(Long id) throws Exception {
		// 1. Preguntamos al Micro 1 (Feign)
		AccessStatusDTO status = memberClient.getAccessStatus(id);

		LocalDateTime now = LocalDateTime.now();

		LocalDateTime expiry = now.plusMinutes(5); // Validez de 5 min

		// Contenido único: ID + Expiración + Token aleatorio
		String qrText = "ENTRY|ID:" + id + "|EXP:" + expiry + "|TOKEN:" + UUID.randomUUID();

		String base64Image = null;

		// Solo creamos el qr de los que están activos
		if (status.isCanAccess()) {
			base64Image = QRCodeGenerator.generateQRBase64(qrText);
		}

		// 2. Creamos el evento
		AccessEventDTO event = AccessEventDTO.builder().memberId(status.getMemberId()).fullName(status.getFullName())
				.eventType("ENTRY").statusAtMoment(status.getStatus()).canAccess(status.isCanAccess()).timestamp(now)
				.expiryTime(expiry).qrContent(qrText).qrImage(base64Image).build();

		// 3. Enviamos a Kafka (aunque se le deniegue el paso, nos interesa el log)
		kafkaTemplate.send(TOPIC, event);

		log.info("Evento de ENTRADA enviado a Kafka para socio {}. ¿Acceso concedido?: {}. Expira el QR: {}", id,
				status.isCanAccess(), expiry);

		return event;
	}

	/**
	 * 
	 * @param id del usuario
	 * @return AccessEventDTO de salida que viaja por Kafka
	 * @throws Exception
	 * 
	 */
	public AccessEventDTO eventExit(Long id) throws Exception {
		// 1. Preguntamos al Micro 1 (Feign)
		AccessStatusDTO status = memberClient.getAccessStatus(id);

		LocalDateTime now = LocalDateTime.now();

		LocalDateTime expiry = now.plusMinutes(5); // Validez de 5 min

		// Contenido único: ID + Expiración + Token aleatorio
		String qrText = "EXIT|ID:" + id + "|EXP:" + expiry + "|TOKEN:" + UUID.randomUUID();

		String base64Image = QRCodeGenerator.generateQRBase64(qrText);

		// 2. Creamos el evento
		AccessEventDTO event = AccessEventDTO.builder().memberId(status.getMemberId()).fullName(status.getFullName())
				.eventType("EXIT").statusAtMoment(status.getStatus()).canAccess(true).timestamp(now).expiryTime(expiry)
				.qrContent(qrText).qrImage(base64Image).build();

		// 3. Enviamos a Kafka
		kafkaTemplate.send(TOPIC, event);
		log.info("Evento de SALIDA enviado a Kafka para socio: {}. Expira el QR: {}", id, expiry);

		return event;
	}
}
