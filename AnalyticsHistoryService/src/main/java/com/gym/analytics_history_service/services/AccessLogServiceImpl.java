package com.gym.analytics_history_service.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.gym.analytics_history_service.dtos.HourPersonsDTO;
import com.gym.analytics_history_service.models.AccessLog;
import com.gym.analytics_history_service.repositories.AccessLogRepository;

@Service
public class AccessLogServiceImpl {

	@Autowired
	AccessLogRepository repository;

	/**
	 * 
	 * @param pg (page, size, sort)
	 * @return Page de logs
	 * 
	 */
	public Page<AccessLog> findAllPaged(Pageable pg) {
		return repository.findAll(pg);
	}

	/**
	 * 
	 * @param start:   fecha de inicio en la que buscar logs
	 * @param minutes: desde la fecha de inicio para limitar la búsquda
	 * @return List de logs filtrado por las fechas
	 * 
	 */
	public List<AccessLog> findLogsByTime(LocalDateTime start, int minutes) {

		LocalDateTime end = start.plusMinutes(minutes);

		return repository.findByTimestampBetweenOrderByTimestampAsc(start, end);
	}

	/**
	 * 
	 * @param log: para checkear los crons del micro3
	 * @return log creado manualmente
	 * 
	 */
	public AccessLog save(AccessLog log) {
		return repository.save(log);
	}

	/**
	 * 
	 * @param status para filtrar los logs
	 * @return logs del día de hoy
	 * 
	 */
	public List<AccessLog> findLogsByStatusToday(String status) {
		LocalDateTime now = LocalDateTime.now();
		List<AccessLog> logsToday = repository.findByTimestampBetweenAndStatusAtMomentOrderByTimestampAsc(
				now.withHour(7).withMinute(45), now.withHour(22).withMinute(16), status);
		return logsToday;
	}

	/**
	 * 
	 * @param event entre 'ENTRY, EXIT, EXIT sin torno'
	 * @param pg    (page, sort, size)
	 * @return Page de logs
	 * 
	 */
	public Page<AccessLog> findLogsByEvent(String event, Pageable pg) {
		return repository.findByEventType(event, pg);
	}

	/**
	 * 
	 * @param start  fecha inicio
	 * @param end    fecha fin
	 * @param event  entre 'ENTRY, EXIT, EXIT sin torno'
	 * @param status entre 'ACTIVE, INACTIVE, DEBTOR'
	 * @return lista de hora - nº de personas
	 * 
	 */
	public List<HourPersonsDTO> getPeakHours(LocalDate start, LocalDate end, String event, String status) {
		// 1. Cargamos los logs entre las dos fechas, además de solo entradas y de
		// miembros activos para cargar solo lo necesario
		List<AccessLog> logs = repository.findByTimestampBetweenAndEventTypeAndStatusAtMomentOrderByTimestampAsc(
				start.atStartOfDay(), end.atTime(23, 59, 59), event, status);

		// 2. Map: La clave es la hora, el valor es el total de personas
		Map<Integer, Long> counter = new HashMap<>();

		// 3. Bucle FOR: Vamos anotando cada log en el mapa (no están todas las 24
		// horas, solo las que esten en los logs)
		for (AccessLog log : logs) {
			int hora = log.getTimestamp().getHour();

			// getOrDefault busca la hora. Si no existe ponemos el contador a 0, para
			// posteriormente sumar 1
			long totalActual = counter.getOrDefault(hora, 0L);
			// Tenemos en cuenta solo los eventos de entrada, puesto que a la hora de poner
			// más entrenadores nos interesa saber las horas a la que llegan (y hay) más
			// usuarios. La salida es irrelevante. La funcion del repository ya filtra todo,
			// no hace falta if
			counter.put(hora, totalActual + 1);
		}

		// 4. Creamos la lista final de DTOs recorriendo las 24 horas del día
		List<HourPersonsDTO> res = new ArrayList<>();

		for (int i = 0; i < 24; i++) {
			HourPersonsDTO dto = new HourPersonsDTO();

			dto.setHour(LocalTime.of(i, 0));

			// Sacamos el total del counter. Si la hora no tiene logs, ponemos 0 para que no
			// aparezca null
			dto.setPersons(counter.getOrDefault(i, 0L));

			res.add(dto);
		}

		return res;
	}

	/**
	 * 
	 * @return String con el número de personas que hay en ese momento
	 * 
	 */
	public String getCurrentPersons() {
		// Lo normal es que nadie esté 4h o más dentro del gimnasio, procesamos menos
		// logs al limitar las horas

		LocalDateTime now = LocalDateTime.now();

		LocalDateTime before = now.minusHours(4);

		List<AccessLog> recentLogs = repository.findByTimestampBetweenOrderByTimestampAsc(before, now);

		Set<Long> personsInside = new HashSet<>();

		for (AccessLog log : recentLogs) {
			if (log.getEventType().equals("ENTRY")) {
				personsInside.add(log.getMemberId());
			} else if (log.getEventType().equals("EXIT")) {
				personsInside.remove(log.getMemberId());
			}
		}

		return "Actualmente en el gimnasio hay " + personsInside.size() + " personas.";
	}

}
