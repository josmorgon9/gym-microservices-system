package com.gym.member_service.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gym.member_service.models.Member;
import com.gym.member_service.models.MemberStatus;

public interface MemberRepository extends JpaRepository<Member, Long> {

	boolean existsByEmail(String email);

	boolean existsByPhone(String phone);

	List<Member> findByStatus(MemberStatus status);

	@Query("SELECT m FROM Member m WHERE " + "(:fn IS NULL OR LOWER(m.firstName) LIKE LOWER(:fn)) AND "
			+ "(:lna IS NULL OR LOWER(m.lastName) LIKE LOWER(:lna)) AND " + "(:bd IS NULL OR m.birthDate = :bd) AND "
			+ "(:em IS NULL OR LOWER(m.email) = LOWER(:em)) AND " + "(:ph IS NULL OR m.phone = :ph) AND "
			+ "(:ad IS NULL OR LOWER(m.address) LIKE LOWER(:ad)) AND " + "(:ub IS NULL OR m.updatedBy = :ub)")
	List<Member> findByParams(@Param("fn") String firstName, @Param("lna") String lastName,
			@Param("bd") LocalDate birthDate, @Param("em") String email, @Param("ph") String phone,
			@Param("ad") String address, @Param("ub") String updatedBy);
}
