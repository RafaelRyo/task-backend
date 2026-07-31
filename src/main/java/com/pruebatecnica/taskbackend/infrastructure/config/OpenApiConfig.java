package com.pruebatecnica.taskbackend.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Personaliza el titulo/descripcion que se ve en /swagger-ui.html (springdoc-openapi genera
 *  la especificacion automaticamente a partir de los @Tag/@Operation del controller). */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI taskBackendOpenAPI() {
        return new OpenAPI().info(new Info()
            .title("Task Backend API")
            .version("v1")
            .description("API REST de gestion de tareas - prueba tecnica Full Stack "
                + "(arquitectura hexagonal + patron Strategy para transiciones de estado)"));
    }
}
