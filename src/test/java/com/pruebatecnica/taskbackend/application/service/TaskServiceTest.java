package com.pruebatecnica.taskbackend.application.service;

import com.pruebatecnica.taskbackend.application.exception.InvalidStatusTransitionException;
import com.pruebatecnica.taskbackend.application.exception.TaskNotFoundException;
import com.pruebatecnica.taskbackend.application.strategy.SequentialStatusTransitionStrategy;
import com.pruebatecnica.taskbackend.domain.model.Task;
import com.pruebatecnica.taskbackend.domain.model.TaskStatus;
import com.pruebatecnica.taskbackend.domain.port.out.TaskRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests de la capa de aplicacion, con TaskRepositoryPort mockeado (Mockito) y la
 * SequentialStatusTransitionStrategy real (es logica pura, sin dependencias, no hace falta
 * mockearla) para verificar tambien la regla de transicion de estado end-to-end dentro del
 * servicio.
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepositoryPort repository;

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService(repository, new SequentialStatusTransitionStrategy());
    }

    @Test
    void crearTarea_guardaYDevuelveLaTarea() {
        when(repository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task result = taskService.createTask("Titulo", "Desc", TaskStatus.PENDING);

        assertThat(result.getTitle()).isEqualTo("Titulo");
        assertThat(result.getStatus()).isEqualTo(TaskStatus.PENDING);
        verify(repository).save(any(Task.class));
    }

    @Test
    void obtenerTarea_cuandoNoExiste_lanzaExcepcion() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTask(id)).isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void actualizarTarea_conTransicionValida_funciona() {
        Task existing = Task.create("Titulo", "Desc", TaskStatus.PENDING);
        when(repository.findById(existing.getId())).thenReturn(Optional.of(existing));
        when(repository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task updated = taskService.updateTask(existing.getId(), "Titulo editado", "Desc", TaskStatus.IN_PROGRESS);

        assertThat(updated.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(updated.getTitle()).isEqualTo("Titulo editado");
    }

    @Test
    void actualizarTarea_conTransicionInvalida_lanzaExcepcion() {
        Task existing = Task.create("Titulo", "Desc", TaskStatus.PENDING);
        when(repository.findById(existing.getId())).thenReturn(Optional.of(existing));

        // pending -> done directo no esta permitido por SequentialStatusTransitionStrategy
        assertThatThrownBy(() -> taskService.updateTask(existing.getId(), "Titulo", "Desc", TaskStatus.DONE))
            .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void eliminarTarea_cuandoNoExiste_lanzaExcepcionYNoBorraEnElRepositorio() {
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> taskService.deleteTask(id)).isInstanceOf(TaskNotFoundException.class);

        verify(repository, never()).deleteById(any());
    }

    @Test
    void eliminarTarea_cuandoExiste_borraEnElRepositorio() {
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(true);

        taskService.deleteTask(id);

        verify(repository).deleteById(id);
    }
}
