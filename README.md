# Gestor de Tareas — Backend (Spring Boot)

> README en construcción — se completa al cerrar todas las partes del backend (arquitectura, decisiones técnicas, instalación, etc.), igual que se hizo con el frontend.

## Cómo levantarlo (desde Ubuntu/WSL2)

```bash
docker compose up -d
./mvnw spring-boot:run
```

## Notas de desarrollo / Troubleshooting

### Conectar DBeaver (o cualquier cliente en Windows) a Postgres cuando falla por "Connection reset"

Si el driver PostgreSQL de DBeaver (o cualquier cliente en Windows) falla con `Connection reset` al conectar contra `127.0.0.1:5432` (problema conocido del reenvío de puertos entre Windows y WSL2), usa la IP interna de la VM de WSL2 en vez de `127.0.0.1`/`localhost`.

Para obtenerla, desde la terminal de Ubuntu (WSL2):

```bash
hostname -I | awk '{print $1}'
```

Esa IP cambia cada vez que reinicias WSL2 (`wsl --shutdown`) o el propio Windows, así que hay que volver a consultarla si la conexión deja de funcionar después de un reinicio.
