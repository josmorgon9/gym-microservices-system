package com.gym.member_service.controllers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gym.member_service.dto.AccessStatusDTO;
import com.gym.member_service.dto.MemberUpdateDTO;
import com.gym.member_service.models.Member;
import com.gym.member_service.models.MemberStatus;
import com.gym.member_service.services.MemberService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v0/members")
@Tag(name = "Controller de Socios", description = "API para la gestión completa de socios, estados y validación de accesos")
public class MemberController {

	@Autowired
	MemberService service;

	@Operation(summary = "Listar todos los socios", description = "Obtiene una lista completa de todos los socios registrados en Oracle.")
	@ApiResponse(responseCode = "200", description = "Lista obtenida con éxito")
	// Dar de x cantidad en x (pej 50)
	@GetMapping
	public ResponseEntity<?> list(Pageable pg) {
		Page<Member> members = service.findAll(pg);
		return ResponseEntity.ok(members);
	}

	@Operation(summary = "Buscar socio por ID", description = "Devuelve los datos de un único socio.")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Socio encontrado"),
			@ApiResponse(responseCode = "404", description = "Socio no encontrado") })
	@GetMapping("/{id}")
	public ResponseEntity<?> findId(@Parameter(description = "ID del socio", example = "1") @PathVariable Long id) {
		Optional<Member> optMember = service.findById(id);
		if (optMember.isPresent()) {
			return ResponseEntity.ok(optMember.get());
		} else {
			return ResponseEntity.notFound().build();
		}

	}

	@Operation(summary = "Actualizar socio", description = "Modifica los datos de un socio existente mediante un DTO.")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Socio actualizado correctamente"),
			@ApiResponse(responseCode = "404", description = "No se pudo actualizar porque el socio no existe") })
	@PutMapping("/{id}")
	public ResponseEntity<?> update(@Parameter(description = "ID del socio a actualizar") @PathVariable Long id,
			@RequestBody MemberUpdateDTO member) {
		Optional<Member> optMemUpd = service.update(id, member);
		if (optMemUpd.isPresent()) {
			return ResponseEntity.ok(optMemUpd);
		} else {
			return ResponseEntity.notFound().build();
		}
	}

	@Operation(summary = "Crear nuevo socio", description = "Registra un nuevo socio en el sistema.")
	@ApiResponse(responseCode = "201", description = "Socio creado con éxito")
	@PostMapping
	public ResponseEntity<?> create(@RequestBody Member member) {
		Member newMember = service.save(member);
		return ResponseEntity.status(HttpStatus.CREATED).body(newMember);
	}

	@Operation(summary = "Activar socio", description = "Cambia el estado del socio a ACTIVE.")
	@PatchMapping("/{id}/set-active")
	public ResponseEntity<?> setActive(@PathVariable Long id) {
		Optional<Member> optMember = service.activate(id);
		if (optMember.isPresent()) {
			return ResponseEntity.ok(optMember.get());
		}
		return ResponseEntity.notFound().build();
	}

	@Operation(summary = "Registrar pago de cuota", description = "Actualiza la fecha de vencimiento a 1 mes desde hoy y activa al socio.")
	@PatchMapping("/{id}/pay")
	public ResponseEntity<?> registerPayment(@PathVariable Long id) {
		Optional<Member> optMember = service.renewSubscription(id);
		if (optMember.isPresent()) {
			return ResponseEntity.ok(optMember.get());
		}
		return ResponseEntity.notFound().build();
	}

	@Operation(summary = "Desactivar socio", description = "Cambia el estado del socio a INACTIVE.")
	@PatchMapping("/{id}/set-inactive")
	public ResponseEntity<?> setInactive(@PathVariable Long id) {
		Optional<Member> optMember = service.deactivate(id);
		if (optMember.isPresent()) {
			return ResponseEntity.ok(optMember.get());
		}
		return ResponseEntity.notFound().build();
	}

	@Operation(summary = "Marcar como deudor", description = "Cambia el estado del socio a DEBTOR.")
	@PatchMapping("/{id}/set-debtor")
	public ResponseEntity<?> setDebtor(@PathVariable Long id) {
		Optional<Member> optMember = service.markAsDebtor(id);
		if (optMember.isPresent()) {
			return ResponseEntity.ok(optMember.get());
		}
		return ResponseEntity.notFound().build();
	}

	@Operation(summary = "Consultar permiso de acceso (tiene el mes pagado)", description = "Endpoint clave para el Microservicio de Accesos. Verifica si el socio puede entrar.")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Estado de acceso verificado"),
			@ApiResponse(responseCode = "404", description = "ID de socio no encontrado") })
	@GetMapping("/{id}/access-status")
	public ResponseEntity<?> getAccessStatus(@PathVariable Long id) {
		Optional<AccessStatusDTO> access = service.checkAccessStatus(id);

		if (access.isPresent()) {
			return ResponseEntity.ok(access.get());
		}

		return ResponseEntity.notFound().build();
	}

	@Operation(summary = "Filtrar por estado", description = "Devuelve una lista de socios filtrada por su estado (ACTIVE, INACTIVE, DEBTOR).")
	@GetMapping("/search-status")
	public ResponseEntity<List<Member>> findByStatus(@RequestParam MemberStatus status) {
		List<Member> filteredList = service.findByStatus(status);

		return ResponseEntity.ok(filteredList);
	}

	@Operation(summary = "Buscador por nombre completo", description = "Filtra socios por nombre y/o apellido de forma flexible.")
	@GetMapping("/search")
	public ResponseEntity<List<Member>> searchByFullName(@RequestParam(required = false) String firstName,
			@RequestParam(required = false) String lastName) {

		List<Member> filteredList = service.findByFullName(firstName, lastName);

		return ResponseEntity.ok(filteredList);
	}

	@Operation(summary = "Buscador de cumpleaños por mes", description = "Obtiene los socios que cumplen años en un mes específico (1-12).")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Búsqueda realizada"),
			@ApiResponse(responseCode = "400", description = "Número de mes inválido (debe ser entre 1 y 12)") })
	@GetMapping("/search-month")
	public ResponseEntity<List<Member>> searchByMonth(@RequestParam int month) {

		if (month < 1 || month > 12) {
			return ResponseEntity.badRequest().build();
		}

		List<Member> filteredList = service.findByBirthMonth(month);

		return ResponseEntity.ok(filteredList);
	}

	@Operation(summary = "Búsqueda de socio por parámetros")
	@GetMapping("/search-params")
	public ResponseEntity<?> search(@RequestParam(required = false) String firstName,
			@RequestParam(required = false) String lastName, @RequestParam(required = false) LocalDate birthDate,
			@RequestParam(required = false) String email, @RequestParam(required = false) String phone,
			@RequestParam(required = false) String address, @RequestParam(required = false) MemberStatus status,
			@RequestParam(required = false) LocalDateTime createdAt,
			@RequestParam(required = false) LocalDate lastPaymentDate,
			@RequestParam(required = false) LocalDate expirationDate) {
		Optional<Member> memberFound = service.findByParams(firstName, lastName, birthDate, email, phone, address,
				status, createdAt, lastPaymentDate, expirationDate);
		if (memberFound.isPresent()) {
			return ResponseEntity.ok(memberFound);
		}
		return ResponseEntity.notFound().build();

	}

	@PatchMapping("/{id}/set-status")
	public ResponseEntity<?> setStatus(@PathVariable Long id, MemberStatus status) {
		Optional<Member> optMember = service.updateStatus(id, status);
		if (optMember.isPresent()) {
			return ResponseEntity.ok(optMember.get());
		}
		return ResponseEntity.notFound().build();
	}

}
