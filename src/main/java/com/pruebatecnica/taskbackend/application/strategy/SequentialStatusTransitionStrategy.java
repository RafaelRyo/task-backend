package com.pruebatecnica.taskbackend.application.strategy;

import com.pruebatecnica.taskbackend.domain.model.TaskStatus;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Implementacion por defecto: fuerza el flujo secuencial pedido en la prueba tecnica
 * (pending -> in_progress -> done). "done" es un estado final. Se puede sustituir por otra
 * estrategia (por ejemplo, una que permita cualquier transicion) cambiando unicamente el
 * bean que Spring inyecta como StatusTransitionStrategy, sin tocar TaskService.
 */
@Component
public class SequentialStatusTransitionStrategy implements StatusTransitionStrategy {

    private static final List<TaskStatus> ORDER =
        List.of(TaskStatus.PENDING, TaskStatus.IN_PROGRESS, TaskStatus.DONE);

    @Override
    public List<TaskStatus> getNextStatuses(TaskStatus current) {
        int index = ORDER.indexOf(current);
        if (index < 0 || index == ORDER.size() - 1) {
            return List.of();
        }
        return List.of(ORDER.get(index + 1));
    }

    @Override
    public boolean canTransition(TaskStatus from, TaskStatus to) {
        if (from == to) {
            return true;
        }
        return getNextStatuses(from).contains(to);
    }
}
