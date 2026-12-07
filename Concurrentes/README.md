# Programación Concurrente y Distribuida

Prácticas de la asignatura **Programación Concurrente y Distribuida** (Grado en Ingeniería Informática, Universidad de Jaén), desarrolladas en **Java 25** con **Apache Maven** y sincronización mediante semáforos, monitores y paso de mensajes con JMS/ActiveMQ.

## Prácticas

| Práctica | Carpeta | Mecanismo principal | Descripción |
|----------|---------|---------------------|-------------|
| Práctica 1 | [`practica-1-semaforos/`](./practica-1-semaforos/) | `java.util.concurrent.Semaphore` | Simulación de gestión de memoria virtual con 30 marcos físicos, fallos de página y reemplazo FIFO usando exclusivamente semáforos. |
| Práctica 2 | [`practica-2-monitores/`](./practica-2-monitores/) | Monitores (`synchronized` / condiciones) | Gestión concurrente de archivos que implementa el Algoritmo del Banquero de Dijkstra para evitar interbloqueos, junto con pruebas unitarias en JUnit 5. |
| Práctica 3 | [`practica-3-paso-de-mensajes/`](./practica-3-paso-de-mensajes/) | Paso de mensajes (JMS / ActiveMQ) | Simulación de un sistema de gestión de E/S con Apache ActiveMQ Classic, serialización JSON (Jackson), `docker-compose.yml` y tests con JUnit 5 y Mockito. |

## Compilación y pruebas

Dentro de la carpeta de cada práctica:

```bash
mvn test
```

Para la Práctica 3, si se requiere el bróker local de ActiveMQ:

```bash
cd practica-3-paso-de-mensajes
docker compose up -d
mvn test
```

Cada carpeta conserva su propio [`README.md`](./practica-3-paso-de-mensajes/README.md) y su directorio `docs/` con el análisis, diseño y especificaciones detalladas.
