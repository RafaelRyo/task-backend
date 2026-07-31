package com.pruebatecnica.taskbackend.application.exception;

import com.pruebatecnica.taskbackend.domain.model.TaskStatus;

/** Se lanza cuando se intenta actualizar una tarea con un cambio de estado que
 *  StatusTransitionStrategy no permite (por ejemplo, pending -> done directo, saltandose
 *  in_progress). Mapeada a 400 en GlobalExceptionHandler. */
public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(TaskStatus from, TaskStatus to) {
        super("No se puede cambiar el estado de '" + from.getValue() + "' a '" + to.getValue()
            + "'. Respeta el flujo pending -> in_progress -> done.");
    }
}
