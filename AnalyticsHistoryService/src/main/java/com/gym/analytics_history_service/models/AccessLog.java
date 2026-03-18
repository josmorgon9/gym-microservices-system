package com.gym.analytics_history_service.models;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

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

}
