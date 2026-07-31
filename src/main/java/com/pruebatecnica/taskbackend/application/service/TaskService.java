package com.pruebatecnica.taskbackend.application.service;

import com.pruebatecnica.taskbackend.application.exception.InvalidStatusTransitionException;
import com.pruebatecnica.taskbackend.application.exception.TaskNotFoundException;
import com.pruebatecnica.taskbackend.application.strategy.StatusTransitionStrategy;
import com.pruebatecnica.taskbackend.domain.model.Task;
import com.pruebatecnica.taskbackend.domain.model.TaskStatus;
import com.pruebatecnica.taskbackend.domain.port.in.TaskUseCase;
import com.pruebatecnica.taskbackend.domain.port.out.TaskRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implementacion de los casos de uso. Es la unica clase que orquesta el puerto de
 * persistencia (TaskRepositoryPort) y la regla de transicion de estado
 * (StatusTransitionStrategy). Ni el controlador REST ni el adaptador de persistencia conocen
 * estas reglas de negocio: viven aqui, en el centro de la arquitectura hexagonal.
 *
 * @RequiredArgsConstructor (Lombok) genera el constructor con los dos campos "final" para
 * inyeccion de dependencias -- Spring lo sigue usando igual para inyectar por constructor,
 * solo que ya no lo escribimos a mano.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class TaskService implements TaskUseCase {

    private final TaskRepositoryPort repository;
    private final StatusTransitionStrategy statusTransitionStrategy;

    @Override
    @Transactional(readOnly = true)
    public List<Task> listTasks() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Task getTask(UUID id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    @Override
    public Task createTask(String title, String description, TaskStatus status) {
        Task task = Task.create(title, description, status);
        return repository.save(task);
    }

    @Override
    public Task updateTask(UUID id, String title, String description, TaskStatus status) {
        Task existing = getTask(id);
        if (!statusTransitionStrategy.canTransition(existing.getStatus(), status)) {
            throw new InvalidStatusTransitionException(existing.getStatus(), status);
        }
        existing.updateDetails(title, description, status);
        return repository.save(existing);
    }

    @Override
    public void deleteTask(UUID id) {
        if (!repository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        repository.deleteById(id);
    }
}
