package com.gym.analytics_history_service.scheduled_tasks;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.gym.analytics_history_service.models.AccessLog;
import com.gym.analytics_history_service.repositories.AccessLogRepository;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class Crons {

	@Autowired
	AccessLogRepository repository;

	// @Scheduled(fixedRate = 10000)
	@Scheduled(cron = "0 45 21 * * *")
	public void checkLogs() {
		log.info("Iniciando revisión automática de usuarios sin salida...");

		List<AccessLog> logsToday = repository.findByTimestampBetween(LocalDateTime.now().withHour(8),
				LocalDateTime.now().withHour(22).withMinute(16));
		Map<Long, AccessLog> mpUsuarioLog = new HashMap<>();
		for (AccessLog log : logsToday) {
			mpUsuarioLog.put(log.getMemberId(), log);
		}
		for (AccessLog lastLog : mpUsuarioLog.values()) {
			if (lastLog.getEventType().equals("ENTRY")) {
				log.info("Usuario sin salida: " + lastLog.getFullName());
				AccessLog eventExit = AccessLog.builder().fullName(lastLog.getFullName()).eventType("EXIT sin torno")
						.canAccess(lastLog.isCanAccess()).memberId(lastLog.getMemberId())
						.timestamp(lastLog.getTimestamp().withHour(22)).statusAtMoment(lastLog.getStatusAtMoment())
						.build();
				repository.save(eventExit);
				log.info("Evento de salida guardado en Mongo");
			} else {
				log.info("Todos los usuarios de hoy tienen eventro de entrada y de salida");
			}
		}
	}

}
