package com.redpatitas.authentication.repository.impl;

import java.util.Optional;
import java.util.UUID;
import java.time.Instant;
import org.springframework.stereotype.Component;

import com.redpatitas.authentication.exception.AuthenticationDomainException;
import com.redpatitas.authentication.entity.RoleEntity;
import com.redpatitas.authentication.entity.UserAccount;
import com.redpatitas.authentication.entity.UserEntity;
import com.redpatitas.authentication.mapper.UserMapper;
import com.redpatitas.authentication.repository.interfaces.RoleJpaRepository;
import com.redpatitas.authentication.repository.interfaces.UserJpaRepository;
import com.redpatitas.authentication.repository.interfaces.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

	private final UserJpaRepository userJpaRepository;
	private final RoleJpaRepository roleJpaRepository;
	private final UserMapper userMapper;
	private static final Instant INDEFINITE_LOCK = Instant.parse("9999-12-31T23:59:59Z");

	@Override
	public Optional<UserAccount> findByEmail(String email) {
		return userJpaRepository.findByEmailIgnoreCase(email).map(userMapper::toDomain);
	}

	@Override
	public boolean existsByEmail(String email) {
		return userJpaRepository.existsByEmailIgnoreCase(email);
	}

	@Override
	public boolean existsByTelefono(String telefono) {
		return userJpaRepository.existsByTelefono(telefono);
	}

	@Override
	public UUID createUser(String nombre, String apellido, String telefono, String email, String passwordHash, String roleName) {
		RoleEntity role = roleJpaRepository.findByName(roleName)
				.orElseThrow(() -> new AuthenticationDomainException("AUTH_ROLE_NOT_FOUND", "Rol no configurado: " + roleName));

		UserEntity user = new UserEntity();
		user.setNombre(nombre);
		user.setApellido(apellido);
		user.setTelefono(telefono);
		user.setEmail(email);
		user.setPasswordHash(passwordHash);
		user.setEnabled(true);
		user.setFailedLoginAttempts(0);
		user.getRoles().add(role);

		return userJpaRepository.save(user).getId();
	}

	@Override
	public Optional<UserAccount> findById(UUID id) {
		return userJpaRepository.findById(id).map(userMapper::toDomain);
	}

	@Override
	public void resetFailedLogin(UUID userId) {
		userJpaRepository.resetFailedLogin(userId);
	}

	@Override
	public void registerFailedLogin(UUID userId, int newAttemptCount, java.time.Instant lockedUntilOrNull) {
		userJpaRepository.updateFailedLogin(userId, newAttemptCount, lockedUntilOrNull);
	}

	@Override
	public void blockUser(UUID userId, java.time.Instant lockedUntil) {
		userJpaRepository.findById(userId).orElseThrow(() -> new AuthenticationDomainException("USER_NOT_FOUND", "Usuario no encontrado"));
		userJpaRepository.updateLockedUntil(userId, lockedUntil);
	}

	@Override
	public void blockUserIndefinitely(UUID userId) {
		userJpaRepository.findById(userId).orElseThrow(() -> new AuthenticationDomainException("USER_NOT_FOUND", "Usuario no encontrado"));
		userJpaRepository.updateLockedUntil(userId, INDEFINITE_LOCK);
	}

	@Override
	public void unblockUser(UUID userId) {
		userJpaRepository.findById(userId).orElseThrow(() -> new AuthenticationDomainException("USER_NOT_FOUND", "Usuario no encontrado"));
		userJpaRepository.clearLockedUntil(userId);
	}

	@Override
	public void deactivateUser(UUID userId) {
		userJpaRepository.findById(userId).orElseThrow(() -> new AuthenticationDomainException("USER_NOT_FOUND", "Usuario no encontrado"));
		userJpaRepository.deactivate(userId);
	}

	@Override
	public void activateUser(UUID userId) {
		userJpaRepository.findById(userId).orElseThrow(() -> new AuthenticationDomainException("USER_NOT_FOUND", "Usuario no encontrado"));
		userJpaRepository.activate(userId);
	}

	@Override
	public long countUsers() {
		return userJpaRepository.countUsers();
	}

	@Override
	public long countDeactivated() {
		return userJpaRepository.countDeactivated();
	}

	@Override
	public long countBlocked(java.time.Instant now) {
		return userJpaRepository.countBlocked(now);
	}

	@Override
	public long countActive(java.time.Instant now) {
		return userJpaRepository.countActive(now);
	}
}
