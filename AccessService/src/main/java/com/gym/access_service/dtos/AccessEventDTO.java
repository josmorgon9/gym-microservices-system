package com.gym.access_service.dtos;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AccessEventDTO {
	
	private Long memberId;

	private String fullName;

	private String eventType; // "ENTRY" o "EXIT"

	private LocalDateTime timestamp;

	private String statusAtMoment; // ACTIVE, DEBTOR...

	private boolean canAccess;

}
