package com.pruebatecnica.taskbackend.infrastructure.adapter.out.persistence;

import com.pruebatecnica.taskbackend.domain.model.Task;
import com.pruebatecnica.taskbackend.domain.port.out.TaskRepositoryPort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adaptador de salida (arquitectura hexagonal): implementa TaskRepositoryPort usando
 * Spring Data JPA + PostgreSQL. Es la unica clase que sabe que la persistencia es JPA;
 * TaskService solo conoce el puerto (TaskRepositoryPort), inyectado en
 * application.properties/AppConfig implicitamente por Spring al ser el unico bean que
 * implementa la interfaz.
 */
@Repository
public class TaskRepositoryAdapter implements TaskRepositoryPort {

    private final TaskJpaRepository jpaRepository;
    private final TaskPersistenceMapper mapper;

    public TaskRepositoryAdapter(TaskJpaRepository jpaRepository, TaskPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Task> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Task save(Task task) {
        TaskJpaEntity saved = jpaRepository.save(mapper.toEntity(task));
        return mapper.toDomain(saved);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }
}
