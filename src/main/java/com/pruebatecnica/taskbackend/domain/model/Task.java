package com.pruebatecnica.taskbackend.domain.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidad de dominio. No tiene ninguna anotacion de framework (ni JPA ni Jackson): es POJO
 * puro, a proposito, para que la logica de negocio no dependa de detalles de persistencia o
 * de transporte HTTP (arquitectura hexagonal). El mapeo hacia/desde JPA y hacia/desde los DTOs
 * REST vive en la capa de infraestructura.
 */
public class Task {

    private final UUID id;
    private String title;
    private String description;
    private TaskStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    private Task(UUID id, String title, String description, TaskStatus status,
                 Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** Crea una tarea nueva, generando id y timestamps. */
    public static Task create(String title, String description, TaskStatus status) {
        Instant now = Instant.now();
        return new Task(UUID.randomUUID(), title, description, status, now, now);
    }

    /** Reconstruye una tarea existente (usado por el mapper de persistencia al leer de la BD). */
    public static Task reconstruct(UUID id, String title, String description, TaskStatus status,
                                    Instant createdAt, Instant updatedAt) {
        return new Task(id, title, description, status, createdAt, updatedAt);
    }

    /** Actualiza los datos editables de la tarea y refresca updatedAt. La validacion de la
     *  transicion de estado (si aplica) la hace el llamador (TaskService) usando
     *  StatusTransitionStrategy, antes de invocar este metodo. */
    public void updateDetails(String title, String description, TaskStatus status) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
