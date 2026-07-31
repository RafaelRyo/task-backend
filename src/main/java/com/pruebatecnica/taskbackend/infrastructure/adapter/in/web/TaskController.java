package com.pruebatecnica.taskbackend.infrastructure.adapter.in.web;

import com.pruebatecnica.taskbackend.domain.model.Task;
import com.pruebatecnica.taskbackend.domain.port.in.TaskUseCase;
import com.pruebatecnica.taskbackend.infrastructure.adapter.in.web.dto.TaskRequest;
import com.pruebatecnica.taskbackend.infrastructure.adapter.in.web.dto.TaskResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * Adaptador de entrada REST (arquitectura hexagonal): traduce peticiones HTTP a llamadas del
 * caso de uso (TaskUseCase) y las respuestas de dominio a DTOs. No contiene ninguna regla de
 * negocio; toda la logica (incluida la validacion de transicion de estado) vive en
 * TaskService.
 */
@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Tareas", description = "Operaciones CRUD sobre tareas")
public class TaskController {

    private final TaskUseCase taskUseCase;
    private final TaskWebMapper mapper;

    public TaskController(TaskUseCase taskUseCase, TaskWebMapper mapper) {
        this.taskUseCase = taskUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "Listar todas las tareas")
    public ResponseEntity<List<TaskResponse>> getAll() {
        List<TaskResponse> tasks = taskUseCase.listTasks().stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una tarea por id")
    public ResponseEntity<TaskResponse> getById(@PathVariable UUID id) {
        Task task = taskUseCase.getTask(id);
        return ResponseEntity.ok(mapper.toResponse(task));
    }

    @PostMapping
    @Operation(summary = "Crear una tarea nueva")
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody TaskRequest request) {
        Task created = taskUseCase.createTask(request.title(), request.description(), request.status());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(created.getId())
            .toUri();
        return ResponseEntity.created(location).body(mapper.toResponse(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una tarea existente")
    public ResponseEntity<TaskResponse> update(@PathVariable UUID id, @Valid @RequestBody TaskRequest request) {
        Task updated = taskUseCase.updateTask(id, request.title(), request.description(), request.status());
        return ResponseEntity.ok(mapper.toResponse(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una tarea")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        taskUseCase.deleteTask(id);
        return ResponseEntity.ok().build();
    }
}
