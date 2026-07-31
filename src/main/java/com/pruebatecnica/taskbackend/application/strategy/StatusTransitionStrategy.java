package com.pruebatecnica.taskbackend.application.strategy;

import com.pruebatecnica.taskbackend.domain.model.TaskStatus;

import java.util.List;

/**
 * Patron Strategy: encapsula la regla de negocio de que transiciones de estado son validas,
 * separada del resto de la logica de aplicacion (TaskService). Espejo intencional de la
 * StatusTransitionStrategy del frontend Angular, para que la misma regla de negocio
 * (pending -> in_progress -> done) este documentada y validada en ambos lados.
 *
 * TaskService la usa para rechazar (400) transiciones invalidas al actualizar una tarea,
 * incluso si el cliente (frontend u otro consumidor de la API) intenta forzarlas.
 */
public interface StatusTransitionStrategy {

    /** Estados a los que se puede pasar directamente desde {@code current}. */
    List<TaskStatus> getNextStatuses(TaskStatus current);

    /** Indica si la transicion de {@code from} a {@code to} esta permitida. Quedarse en el
     *  mismo estado (from == to) siempre se considera valido. */
    boolean canTransition(TaskStatus from, TaskStatus to);
}
