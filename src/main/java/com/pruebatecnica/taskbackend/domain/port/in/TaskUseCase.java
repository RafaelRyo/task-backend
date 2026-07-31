package com.pruebatecnica.taskbackend.domain.port.in;

import com.pruebatecnica.taskbackend.domain.model.Task;
import com.pruebatecnica.taskbackend.domain.model.TaskStatus;

import java.util.List;
import java.util.UUID;

/**
 * Puerto de entrada (arquitectura hexagonal): define los casos de uso de la aplicacion tal
 * como los ve el "mundo exterior" (en este caso, el controlador REST), sin exponer nada de
 * como se implementan ni de como se persisten los datos.
 */
public interface TaskUseCase {

    List<Task> listTasks();

    Task getTask(UUID id);

    Task createTask(String title, String description, TaskStatus status);

    Task updateTask(UUID id, String title, String description, TaskStatus status);

    void deleteTask(UUID id);
}
