package com.pruebatecnica.taskbackend.infrastructure.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pruebatecnica.taskbackend.application.exception.TaskNotFoundException;
import com.pruebatecnica.taskbackend.domain.model.Task;
import com.pruebatecnica.taskbackend.domain.model.TaskStatus;
import com.pruebatecnica.taskbackend.domain.port.in.TaskUseCase;
import com.pruebatecnica.taskbackend.infrastructure.adapter.in.web.dto.TaskRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests del adaptador REST con @WebMvcTest: solo levanta la capa web (controller +
 * GlobalExceptionHandler, detectado automaticamente por ser @RestControllerAdvice), sin
 * base de datos ni contexto Spring completo. TaskUseCase se mockea; TaskWebMapper se importa
 * real porque es logica de mapeo pura, sin dependencias, no aporta nada mockearla.
 */
@WebMvcTest(TaskController.class)
@Import(TaskWebMapper.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskUseCase taskUseCase;

    @Test
    void listarTareas_devuelve200ConLaLista() throws Exception {
        Task task = Task.create("Titulo", "Desc", TaskStatus.PENDING);
        when(taskUseCase.listTasks()).thenReturn(List.of(task));

        mockMvc.perform(get("/api/tasks"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].title").value("Titulo"))
            .andExpect(jsonPath("$[0].status").value("pending"));
    }

    @Test
    void obtenerPorId_cuandoNoExiste_devuelve404() throws Exception {
        UUID id = UUID.randomUUID();
        when(taskUseCase.getTask(id)).thenThrow(new TaskNotFoundException(id));

        mockMvc.perform(get("/api/tasks/{id}", id))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void crearTarea_conDatosValidos_devuelve201() throws Exception {
        Task created = Task.create("Nueva tarea", null, TaskStatus.PENDING);
        when(taskUseCase.createTask(eq("Nueva tarea"), any(), eq(TaskStatus.PENDING))).thenReturn(created);

        TaskRequest request = new TaskRequest("Nueva tarea", null, TaskStatus.PENDING);

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title").value("Nueva tarea"));
    }

    @Test
    void crearTarea_conTituloVacio_devuelve400() throws Exception {
        TaskRequest request = new TaskRequest("", null, TaskStatus.PENDING);

        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void eliminarTarea_devuelve200() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/tasks/{id}", id))
            .andExpect(status().isOk());
    }
}
