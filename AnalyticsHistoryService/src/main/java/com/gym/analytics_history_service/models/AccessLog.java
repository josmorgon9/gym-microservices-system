package com.gym.analytics_history_service.models;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;
import lombok.Data;

@Document
@Data
@Builder
public class AccessLog {

	@Id
	private String id;

	private Long memberId;

	private String fullName;

	private String eventType; // "ENTRY" o "EXIT"

	private LocalDateTime timestamp;

	private String statusAtMoment; // ACTIVE, DEBTOR...

	private boolean canAccess;

	private String qrContent; // Texto del qr

	private String qrImage; // Imagen real en Base64, que nos interesa guardar en Mongo

	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	private LocalDateTime expiryTime; // Timestamp + 5 minutos

}
