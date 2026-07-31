package com.pruebatecnica.taskbackend.infrastructure.adapter.in.web.dto;

import java.time.Instant;
import java.util.List;

/**
 * Cuerpo de error uniforme para toda la API (400/404/500). "details" trae los mensajes de
 * validacion por campo cuando aplica (400 de Bean Validation); en el resto de los casos es
 * null.
 *
 * Ejemplo (400 por validacion):
 * {
 *   "timestamp": "2026-07-30T21:00:00Z",
 *   "status": 400,
 *   "error": "Bad Request",
 *   "message": "Datos invalidos",
 *   "details": ["title: El titulo es obligatorio"]
 * }
 */
public record ErrorResponse(
    Instant timestamp,
    int status,
    String error,
    String message,
    List<String> details
) {
}
