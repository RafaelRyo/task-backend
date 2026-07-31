package com.pruebatecnica.taskbackend.infrastructure.adapter.out.persistence;

import com.pruebatecnica.taskbackend.domain.model.TaskStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidad JPA (adaptador de persistencia). Vive solo en infrastructure: el dominio (Task) no
 * sabe que esta clase existe. El id lo genera el dominio (UUID.randomUUID() en Task.create()),
 * no Hibernate, para que la identidad de la entidad se decida en la capa de negocio.
 *
 * Usa Lombok (@Getter, @NoArgsConstructor, @AllArgsConstructor) porque esta clase es, a
 * proposito, un simple contenedor de datos hacia la tabla "tasks" sin ninguna logica de
 * negocio (esa vive en el dominio, Task.java) -- es exactamente el tipo de clase donde
 * Lombok elimina boilerplate sin esconder nada importante.
 */
@Entity
@Table(name = "tasks")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class TaskJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;
}
