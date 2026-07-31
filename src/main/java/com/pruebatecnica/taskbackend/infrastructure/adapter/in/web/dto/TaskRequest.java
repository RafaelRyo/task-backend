package com.pruebatecnica.taskbackend.infrastructure.adapter.in.web.dto;

import com.pruebatecnica.taskbackend.domain.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo de peticion para crear (POST) y actualizar (PUT) una tarea. Las validaciones
 * replican exactamente las reglas obligatorias de la prueba tecnica (title 1-100,
 * description opcional hasta 500, status obligatorio). Si fallan, Spring lanza
 * MethodArgumentNotValidException, capturada en GlobalExceptionHandler -> 400 con detalle
 * por campo.
 *
 * Ejemplo de request:
 * {
 *   "title": "Terminar la prueba tecnica",
 *   "description": "Backend con Spring Boot y arquitectura hexagonal",
 *   "status": "in_progress"
 * }
 */
public record TaskRequest(

    @NotBlank(message = "El titulo es obligatorio")
    @Size(min = 1, max = 100, message = "El titulo debe tener entre 1 y 100 caracteres")
    String title,

    @Size(max = 500, message = "La descripcion no puede superar los 500 caracteres")
    String description,

    @NotNull(message = "El estado es obligatorio")
    TaskStatus status
) {
}
