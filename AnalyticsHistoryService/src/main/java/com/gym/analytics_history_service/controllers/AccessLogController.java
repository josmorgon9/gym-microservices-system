package com.gym.analytics_history_service.controllers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gym.analytics_history_service.dtos.HourPersonsDTO;
import com.gym.analytics_history_service.models.AccessLog;
import com.gym.analytics_history_service.services.AccessLogServiceImpl;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v0/access-logs")
@Tag(name = "Analítica e Historial", description = "API para la gestión de logs de acceso y reportes del gimnasio")
public class AccessLogController {

	@Autowired
	AccessLogServiceImpl service;

	@Operation(summary = "Listar logs", description = "Obtiene una lista (Page) de todos los logs de acceso registrados en MongoDB.")
	@GetMapping
	public ResponseEntity<?> list(Pageable pg) {
		Page<AccessLog> page = service.findAllPaged(pg);
		return ResponseEntity.ok(page);

	}

	@Operation(summary = "Consultar logs por abanicos de tiempo", description = "Busca logs a partir de una fecha específica y un rango de minutos hacia adelante.")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Logs encontrados correctamente"),
			@ApiResponse(responseCode = "400", description = "Parámetros de entrada inválidos (minutos negativos)") })
	@GetMapping("/date-minutes")
	public ResponseEntity<?> checkLogsDateHour(@RequestParam LocalDateTime start, @RequestParam int minutes) {

		if (minutes < 0) {
			return ResponseEntity.badRequest().build();
		}

		List<AccessLog> logs = service.findLogsByTime(start, minutes);

		return ResponseEntity.ok(logs);
	}

	@Operation(summary = "Crear nuevo log", description = "Registra un evento de entrada o salida en Mongo.")
	@ApiResponses(value = { @ApiResponse(responseCode = "201", description = "Log creado exitosamente"),
			@ApiResponse(responseCode = "400", description = "Error en el formato del log enviado") })
	@PostMapping
	public ResponseEntity<?> create(@RequestBody AccessLog log) {
		AccessLog newLog = service.save(log);
		return ResponseEntity.status(HttpStatus.CREATED).body(newLog);
	}

	@Operation(summary = "Logs de hoy por estado", description = "Obtiene los accesos del día actual filtrando por ENTRY o EXIT.")
	@ApiResponse(responseCode = "200", description = "Lista de hoy obtenida correctamente")
	@GetMapping("/todayByStatus")
	public ResponseEntity<?> searchLogsTodayStatus(@RequestParam String status) {
		List<AccessLog> logs = service.findLogsByStatusToday(status);
		return ResponseEntity.ok(logs);
	}

	@Operation(summary = "Logs de por tipo de evento", description = "Obtiene los accesos totales filtrando por ENTRY o EXIT.")
	@ApiResponse(responseCode = "200", description = "Lista de hoy obtenida correctamente")
	@ApiResponse(responseCode = "400", description = "Tipo de evento no aceptado, las diferentes opciones son 'ENTRY, EXIT, EXIT sin torno'.")
	@GetMapping("/byEvent")
	public ResponseEntity<?> searchLogsByEvent(@RequestParam String event, Pageable pg) {
		if ("ENTRY".equals(event) || "EXIT".equals(event) || "EXIT sin torno".equals(event)) {
			Page<AccessLog> logs = service.findLogsByEvent(event, pg);
			return ResponseEntity.ok(logs);
		}
		return ResponseEntity.badRequest().build();
	}

	@Operation(summary = "Datos de hora - personas para futura gráfica", description = "Calcula la cantidad de personas que entraron y estan activas por cada hora del día en un rango de fechas.")
	@ApiResponse(responseCode = "200", description = "Análisis de horas generado con éxito")
	@GetMapping("/logsByHour")
	public ResponseEntity<?> logsByHour(@RequestParam LocalDate start, LocalDate end) {
		List<HourPersonsDTO> res = service.getPeakHours(start, end, "ENTRY", "ACTIVE");
		return ResponseEntity.ok(res);
	}

	@Operation(summary = "Consultar aforo actual", description = "Devuelve un mensaje con el número de personas que se encuentran dentro del gimnasio ahora mismo.")
	@ApiResponse(responseCode = "200", description = "Aforo calculado correctamente")
	@GetMapping("/currentPersons")
	public ResponseEntity<?> currentPersons() {
		return ResponseEntity.ok(service.getCurrentPersons());
	}

}
