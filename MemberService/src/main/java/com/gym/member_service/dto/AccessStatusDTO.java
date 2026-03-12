package com.gym.member_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AccessStatusDTO {

	private Long memberId;

	private String fullName;

	private boolean canAccess;

	private String status;

	private String message;

}
