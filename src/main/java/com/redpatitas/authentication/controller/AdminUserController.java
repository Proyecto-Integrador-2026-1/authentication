package com.redpatitas.authentication.controller;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import com.redpatitas.authentication.dto.response.UserMetricsResponse;
import com.redpatitas.authentication.repository.interfaces.UserRepository;

import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;


@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@Tag(name = "Administración de usuarios", description = "Acciones realizadas por el administrador sobre los usuarios")
public class AdminUserController {

    private final UserRepository userRepository;
    @Value("${auth.internal.api-key}")
    private String internalApiKey;


    @GetMapping("/internal/metrics")
    public ResponseEntity<UserMetricsResponse> getUserMetricsInternal(
            @RequestHeader("X-Internal-API-Key") String apiKey) {
        if (!internalApiKey.equals(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Instant now = Instant.now();
        long total = userRepository.countUsers();
        long totalDeactivated = userRepository.countDeactivated();
        long totalBlocked = userRepository.countBlocked(now);
        long totalActive = userRepository.countActive(now);
        return ResponseEntity.ok(new UserMetricsResponse(total, totalActive, totalBlocked, totalDeactivated));
    }

    @PostMapping("/internal/{userId}/block")
    @Transactional
    public ResponseEntity<Void> blockUserInternal(
            @PathVariable UUID userId,
            @RequestHeader("X-Internal-API-Key") String apiKey) {
        if (!internalApiKey.equals(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        // delegate blocking to repository implementation (creates lockedUntil automatically)
        userRepository.blockUserIndefinitely(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/internal/{userId}/unblock")
    @Transactional
    public ResponseEntity<Void> unblockUserInternal(
            @PathVariable UUID userId,
            @RequestHeader("X-Internal-API-Key") String apiKey) {
        if (!internalApiKey.equals(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        userRepository.unblockUser(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/internal/{userId}/deactivate")
    @Transactional
    public ResponseEntity<Void> deactivateUserInternal(
            @PathVariable UUID userId,
            @RequestHeader("X-Internal-API-Key") String apiKey) {
        if (!internalApiKey.equals(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        userRepository.deactivateUser(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/internal/{userId}/activate")
    @Transactional
    public ResponseEntity<Void> activateUserInternal(
            @PathVariable UUID userId,
            @RequestHeader("X-Internal-API-Key") String apiKey) {
        if (!internalApiKey.equals(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        userRepository.activateUser(userId);
        return ResponseEntity.noContent().build();
    }
}
