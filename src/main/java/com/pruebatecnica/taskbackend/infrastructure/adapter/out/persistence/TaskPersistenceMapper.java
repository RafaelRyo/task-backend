package com.pruebatecnica.taskbackend.infrastructure.adapter.out.persistence;

import com.pruebatecnica.taskbackend.domain.model.Task;
import org.springframework.stereotype.Component;

/** Traduce entre el modelo de dominio (Task) y la entidad JPA (TaskJpaEntity). Mantiene el
 *  dominio completamente ajeno a Hibernate/JPA. */
@Component
public class TaskPersistenceMapper {

    public TaskJpaEntity toEntity(Task task) {
        return new TaskJpaEntity(
            task.getId(),
            task.getTitle(),
            task.getDescription(),
            task.getStatus(),
            task.getCreatedAt(),
            task.getUpdatedAt()
        );
    }

    public Task toDomain(TaskJpaEntity entity) {
        return Task.reconstruct(
            entity.getId(),
            entity.getTitle(),
            entity.getDescription(),
            entity.getStatus(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}
