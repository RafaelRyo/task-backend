package com.pruebatecnica.taskbackend.application.exception;

import java.util.UUID;

/** Se lanza cuando se pide/edita/borra una tarea cuyo id no existe. Mapeada a 404 en
 *  GlobalExceptionHandler. */
public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(UUID id) {
        super("No existe una tarea con id " + id);
    }
}
