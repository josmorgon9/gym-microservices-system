package com.gym.access_service.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class AccessStatusDTO {

	private Long memberId;

	private String fullName;

	private boolean canAccess;

	private String status;

	private String message;

}
