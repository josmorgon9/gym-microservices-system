package com.gym.member_service.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class ParamsFilterDTO {

	private String firstName;

	private String lastName;

	@JsonFormat(pattern = "dd-MM-yyyy")
	private LocalDate birthDate;

	private String email;

	private String phone;

	private String address;

	private String updatedBy;

}
