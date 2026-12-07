# Proyectos Universitarios — Monorepo

Repositorio monorepo que reúne las prácticas y proyectos de distintas asignaturas del **Grado en Ingeniería Informática** (Universidad de Jaén), organizados de forma limpia y listos para navegar o compilar.

## Asignaturas

| Asignatura | Carpeta | Lenguaje / Stack | Descripción |
|------------|---------|------------------|-------------|
| Programación Concurrente y Distribuida | [`Concurrentes/`](./Concurrentes/) ([README](./Concurrentes/README.md)) | Java 25, Maven, ActiveMQ (JMS), Docker | Sincronización concurrente con semáforos, monitores (Algoritmo del Banquero) y paso de mensajes con JMS. |
| Estructuras de Datos | [`EEDD/`](./EEDD/) ([README](./EEDD/README.md)) | C++17, CMake | Desarrollo incremental del sistema *VuelaFlight* usando vectores dinámicos, listas enlazadas, árboles AVL, STL, tablas hash y mallas regulares. |
| Inteligencia Artificial | [`IA/`](./IA/) ([README](./IA/README.md)) | Java, JADE | Introducción a JADE, algoritmos de búsqueda (BPA y A\*) en MouseRun y jugadores con Minimax y poda Alfa-Beta. |
| Sistemas Multimedia | [`Multimedia/`](./Multimedia/) ([README](./Multimedia/README.md)) | Java 21, JavaFX 21, Maven | Aplicación interactiva multimedia tipo trivial/quiz con soporte de imágenes, audio, vídeo y multijugador local. |

## Índice de carpetas y prácticas

- [`Concurrentes/`](./Concurrentes/)
  - [`practica-1-semaforos/`](./Concurrentes/practica-1-semaforos/) — Gestión de memoria virtual con semáforos
  - [`practica-2-monitores/`](./Concurrentes/practica-2-monitores/) — Algoritmo del Banquero con monitores
  - [`practica-3-paso-de-mensajes/`](./Concurrentes/practica-3-paso-de-mensajes/) — Sistema de gestión de E/S con JMS y ActiveMQ
- [`EEDD/`](./EEDD/)
  - [`practica-1-vector-dinamico/`](./EEDD/practica-1-vector-dinamico/) — Vector dinámico (`VDinamico`)
  - [`practica-2-lista-enlazada/`](./EEDD/practica-2-lista-enlazada/) — Lista enlazada (`ListaEnlazada`)
  - [`practica-3-avl/`](./EEDD/practica-3-avl/) — Árbol AVL (`AVL`)
  - [`practica-4-stl-vuelos/`](./EEDD/practica-4-stl-vuelos/) — Contenedores STL y gestión de vuelos
  - [`practica-5-tabla-hash/`](./EEDD/practica-5-tabla-hash/) — Tabla hash (`THashAerop`) y análisis de colisiones
  - [`practica-6-malla-regular/`](./EEDD/practica-6-malla-regular/) — Malla regular (`MallaRegular`)
  - [`tutoria-colectiva/`](./EEDD/tutoria-colectiva/) — Ejercicio propuesto de tutoría colectiva
- [`IA/`](./IA/)
  - [`practica-1-java-y-jade/`](./IA/practica-1-java-y-jade/) — [Parte 1 (Java)](./IA/practica-1-java-y-jade/parte-1-java/) y [Parte 2 (JADE)](./IA/practica-1-java-y-jade/parte-2-jade/)
  - [`practica-2-busqueda/`](./IA/practica-2-busqueda/) — Búsqueda en espacios de estados (BPA y A\*)
  - [`practica-3-juegos-adversario/`](./IA/practica-3-juegos-adversario/) — Minimax y poda Alfa-Beta
- [`Multimedia/`](./Multimedia/)
  - [`proyecto-multimedia/`](./Multimedia/proyecto-multimedia/) — Juego multimedia interactivo en JavaFX

## Archivos excluidos (`.gitignore`)

El archivo [`.gitignore`](./.gitignore) global en la raíz ignora archivos compilados, temporales, de IDEs y dependencias generadas (`target/`, `out/`, `cmake-build-*/`, `.idea/`, `*.class`, `*.exe`, `*.obj`, `*.rar`, logs de JADE, etc.), manteniendo únicamente los wrappers y librerías locales imprescindibles (`maven-wrapper.jar` y `3-jade.jar`).
