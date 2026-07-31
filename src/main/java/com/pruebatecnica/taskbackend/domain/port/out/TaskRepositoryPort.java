package com.pruebatecnica.taskbackend.domain.port.out;

import com.pruebatecnica.taskbackend.domain.model.Task;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida (arquitectura hexagonal): contrato de persistencia que la capa de
 * aplicacion necesita, sin saber nada de JPA, Postgres ni SQL. La implementacion real
 * (adaptador) vive en infrastructure/adapter/out/persistence y se conecta por inyeccion
 * de dependencias (ver TaskRepositoryAdapter).
 */
public interface TaskRepositoryPort {

    List<Task> findAll();

    Optional<Task> findById(UUID id);

    Task save(Task task);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
