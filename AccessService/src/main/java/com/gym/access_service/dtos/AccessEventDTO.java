package com.gym.access_service.dtos;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AccessEventDTO {

	private Long memberId;

	private String fullName;

	private String eventType; // "ENTRY" o "EXIT"

	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	private LocalDateTime timestamp;

	private String statusAtMoment; // ACTIVE, DEBTOR...

	private boolean canAccess;

}
