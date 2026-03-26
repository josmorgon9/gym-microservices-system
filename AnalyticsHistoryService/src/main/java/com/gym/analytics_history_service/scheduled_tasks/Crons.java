package com.gym.analytics_history_service.scheduled_tasks;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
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

	@Autowired
	private MessageSource messageSource;

	// @Scheduled(fixedRate = 10000)
	@Scheduled(cron = "0 45 21 * * *")
	// Cron que genera un evento de salida en caso de que un usario no lo tenga
	public void checkCorrectExit() {
		log.info("Iniciando revisión automática de usuarios sin salida...");

		LocalDateTime now = LocalDateTime.now();

		List<AccessLog> logsToday = repository.findByTimestampBetweenOrderByTimestampAsc(now.withHour(8),
				now.withHour(22).withMinute(16));
		Map<Long, AccessLog> mpUsuarioLog = new HashMap<>();
		for (AccessLog log : logsToday) {
			mpUsuarioLog.put(log.getMemberId(), log);
		}
		for (AccessLog lastLog : mpUsuarioLog.values()) {
			if ("ENTRY".equals(lastLog.getEventType())) {
				log.info("Usuario sin salida: " + lastLog.getFullName());
				AccessLog eventExit = AccessLog.builder().fullName(lastLog.getFullName()).eventType("EXIT sin torno")
						.canAccess(lastLog.isCanAccess()).memberId(lastLog.getMemberId())
						.timestamp(lastLog.getTimestamp().withHour(22)).statusAtMoment(lastLog.getStatusAtMoment())
						.build();
				repository.save(eventExit);
				log.info("Evento de salida guardado en Mongo");
			} else {
				log.info("El usuario tiene eventro de entrada y de salida");
			}
		}
	}

	// @Scheduled(fixedRate = 10000)
	// @Scheduled(cron = "0 30 10 * * *")
	// Cron que enviaría un sms/email en caso de que un usuario no haya ido al
	// gimnasio 7 días o más
	public void checkLastDate() {
		log.info("Iniciando revisión automática de última visita...");
		LocalDateTime now = LocalDateTime.now();
		List<AccessLog> logs2weeks = repository.findByTimestampBetweenAndEventTypeAndStatusAtMomentOrderByTimestampAsc(
				now.withHour(8).minusDays(14), now.withHour(22).withMinute(16), "EXIT", "ACTIVE");
		Map<Long, AccessLog> mpUsuarioLog = new HashMap<>();

		for (AccessLog log : logs2weeks) {
			mpUsuarioLog.put(log.getMemberId(), log);
		}

		for (AccessLog lastLog : mpUsuarioLog.values()) {
			LocalDate lastDay = lastLog.getTimestamp().toLocalDate();
			if (lastDay.until(LocalDate.now()).getDays() >= 7) {
				// Traduccion
				String mensaje = messageSource.getMessage("usuario.ausente", new Object[] { lastLog.getFullName() },
						Locale.ROOT);

				log.info(mensaje);
			}
		}
	}

}
