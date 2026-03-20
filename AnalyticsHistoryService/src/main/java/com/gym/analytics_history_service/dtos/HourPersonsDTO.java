package com.gym.analytics_history_service.dtos;

import java.time.LocalTime;

import lombok.Data;

@Data
public class HourPersonsDTO {

	private LocalTime hour;

	private Long persons;

}
