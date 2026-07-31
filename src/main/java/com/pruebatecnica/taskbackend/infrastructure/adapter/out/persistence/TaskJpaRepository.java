package com.pruebatecnica.taskbackend.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/** Repositorio Spring Data; Spring genera la implementacion en tiempo de arranque. Solo lo
 *  usa TaskRepositoryAdapter -- el resto de la app no conoce Spring Data. */
public interface TaskJpaRepository extends JpaRepository<TaskJpaEntity, UUID> {
}
