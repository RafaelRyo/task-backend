package com.pruebatecnica.taskbackend.infrastructure.adapter.in.web;

import com.pruebatecnica.taskbackend.domain.model.Task;
import com.pruebatecnica.taskbackend.infrastructure.adapter.in.web.dto.TaskResponse;
import org.springframework.stereotype.Component;

/** Traduce el modelo de dominio (Task) al DTO de salida de la API (TaskResponse). */
@Component
public class TaskWebMapper {

    public TaskResponse toResponse(Task task) {
        return new TaskResponse(
            task.getId(),
            task.getTitle(),
            task.getDescription(),
            task.getStatus(),
            task.getCreatedAt(),
            task.getUpdatedAt()
        );
    }
}
