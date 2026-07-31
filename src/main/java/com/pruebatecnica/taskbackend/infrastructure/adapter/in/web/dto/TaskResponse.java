package com.pruebatecnica.taskbackend.infrastructure.adapter.in.web.dto;

import com.pruebatecnica.taskbackend.domain.model.TaskStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * Representacion de una tarea devuelta por la API.
 *
 * Ejemplo de response:
 * {
 *   "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
 *   "title": "Terminar la prueba tecnica",
 *   "description": "Backend con Spring Boot y arquitectura hexagonal",
 *   "status": "in_progress",
 *   "createdAt": "2026-07-30T21:00:00Z",
 *   "updatedAt": "2026-07-30T21:15:00Z"
 * }
 */
public record TaskResponse(
    UUID id,
    String title,
    String description,
    TaskStatus status,
    Instant createdAt,
    Instant updatedAt
) {
}
