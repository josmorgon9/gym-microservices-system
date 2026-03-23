package com.gym.member_service.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Table(name = "MEMBERS", uniqueConstraints = @UniqueConstraint(columnNames = { "EMAIL", "PHONE" }))
@Data
public class Member {

	@Id
	// @JsonIgnore Para que no salga el id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull
	private String firstName;

	@NotNull
	private String lastName;

	@JsonFormat(pattern = "dd-MM-yyyy")
	private LocalDate birthDate;

	@NotNull
	private String email;

	@NotNull
	private String phone;

	private String address;

	@Enumerated(EnumType.STRING)
	@NotNull
	private MemberStatus status;

	@NotNull
	private LocalDateTime createdAt;

	@NotNull
	private LocalDate lastPaymentDate;

	@NotNull
	private LocalDate expirationDate;

	private LocalDateTime updatedAt;

	private String updatedBy;

	@PrePersist
	private void whenCreate() {
		if (this.createdAt == null) {
			this.createdAt = LocalDateTime.now();
		}
		if (this.status == null) {
			this.status = MemberStatus.ACTIVE;
		}
		if (this.lastPaymentDate == null) {
			this.lastPaymentDate = LocalDate.now();
		}
		if (this.expirationDate == null) {
			this.expirationDate = LocalDate.now().plusMonths(1);
		}
	}

	@PreUpdate
	public void whenUpdate() {
		if (this.updatedAt == null) {
			this.updatedAt = LocalDateTime.now();
		}
		if (this.updatedBy == null) {
			this.updatedBy = "GYM_OWNER";
		}
	}

}
