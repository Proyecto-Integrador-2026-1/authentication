package com.redpatitas.authentication.repository.interfaces;

import java.util.Optional;
import java.util.UUID;
import java.time.Instant;

import com.redpatitas.authentication.entity.UserAccount;

public interface UserRepository {

	Optional<UserAccount> findByEmail(String email);

	boolean existsByEmail(String email);

	boolean existsByTelefono(String telefono);

	UUID createUser(String nombre, String apellido, String telefono, String email, String passwordHash, String roleName);

	Optional<UserAccount> findById(UUID id);

	void resetFailedLogin(UUID userId);

	void registerFailedLogin(UUID userId, int newAttemptCount, Instant lockedUntilOrNull);

	// Block user until a specific instant (can be far future for indefinite)
	void blockUser(UUID userId, Instant lockedUntil);

	// Block user indefinitely (until admin unblocks)
	void blockUserIndefinitely(UUID userId);

	// Remove any block (set lockedUntil = null)
	void unblockUser(UUID userId);

	// Activate / deactivate wrappers
	void deactivateUser(UUID userId);

	void activateUser(UUID userId);
	// Metrics
	long countUsers();
	long countDeactivated();
	long countBlocked(Instant now);
	long countActive(Instant now);
}
