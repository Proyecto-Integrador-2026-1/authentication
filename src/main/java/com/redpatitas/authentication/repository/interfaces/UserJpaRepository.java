package com.redpatitas.authentication.repository.interfaces;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.time.Instant;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.redpatitas.authentication.entity.UserEntity;

public interface UserJpaRepository extends JpaRepository<UserEntity, UUID> {

	Optional<UserEntity> findByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCase(String email);

	boolean existsByTelefono(String telefono);

	/**
	 * Consulta no trivial: join usuario-roles, agregación y agrupación (reporte operativo).
	 */
	@Query("select r.name, count(distinct u.id) from UserEntity u join u.roles r group by r.name order by r.name")
	List<Object[]> countUsersGroupedByRole();

	@Modifying
	@Query("update UserEntity u set u.failedLoginAttempts = 0, u.lockedUntil = null, u.updatedAt = CURRENT_TIMESTAMP where u.id = :id")
	void resetFailedLogin(@Param("id") UUID id);

	@Modifying
	@Query("update UserEntity u set u.failedLoginAttempts = :attempts, u.lockedUntil = :lockedUntil, u.updatedAt = CURRENT_TIMESTAMP where u.id = :id")
	void updateFailedLogin(
		@Param("id") UUID id,
		@Param("attempts") int attempts,
		@Param("lockedUntil") Instant lockedUntil);

	@Modifying
	@Query("update UserEntity u set u.lockedUntil = :lockedUntil, u.updatedAt = CURRENT_TIMESTAMP where u.id = :id")
	void updateLockedUntil(@Param("id") UUID id, @Param("lockedUntil") java.time.Instant lockedUntil);

	@Modifying
	@Query("update UserEntity u set u.lockedUntil = null, u.updatedAt = CURRENT_TIMESTAMP where u.id = :id")
	void clearLockedUntil(@Param("id") UUID id);

	@Modifying
	@Query("update UserEntity u set u.enabled = false, u.updatedAt = CURRENT_TIMESTAMP where u.id = :id")
	void deactivate(@Param("id") UUID id);

	@Modifying
	@Query("update UserEntity u set u.enabled = true, u.updatedAt = CURRENT_TIMESTAMP where u.id = :id")
	void activate(@Param("id") UUID id);

	@Query("select count(u) from UserEntity u")
	long countUsers();

	@Query("select count(u) from UserEntity u where u.enabled = false")
	long countDeactivated();

	@Query("select count(u) from UserEntity u where u.lockedUntil > :now and u.enabled = true")
	long countBlocked(@Param("now") Instant now);

	@Query("select count(u) from UserEntity u where u.enabled = true and (u.lockedUntil is null or u.lockedUntil <= :now)")
	long countActive(@Param("now") Instant now);
}
