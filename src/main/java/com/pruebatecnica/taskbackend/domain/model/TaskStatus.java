package com.pruebatecnica.taskbackend.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Estado de una tarea. El valor serializado en JSON (pending | in_progress | done) coincide
 * a proposito con el contrato de la prueba tecnica y con el enum TaskStatus del frontend
 * Angular, para que ambos lados hablen exactamente el mismo idioma sin mapeos adicionales.
 */
public enum TaskStatus {

    PENDING("pending"),
    IN_PROGRESS("in_progress"),
    DONE("done");

    private final String value;

    TaskStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static TaskStatus fromValue(String value) {
        for (TaskStatus status : values()) {
            if (status.value.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException(
            "Estado invalido: '" + value + "'. Valores permitidos: pending, in_progress, done");
    }
}
