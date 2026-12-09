# Proyectos Universitarios — Monorepo

Repositorio monorepo que reúne las prácticas y proyectos de distintas asignaturas del **Grado en Ingeniería Informática** (Universidad de Jaén), organizados de forma limpia y listos para navegar o compilar.

## Asignaturas

| Asignatura | Carpeta | Lenguaje / Stack | Descripción |
|------------|---------|------------------|-------------|
| Programación Concurrente y Distribuida | [`Concurrentes/`](./Concurrentes/) ([README](./Concurrentes/README.md)) | Java 25, Maven, ActiveMQ (JMS), Docker | Sincronización concurrente con semáforos, monitores (Algoritmo del Banquero) y paso de mensajes con JMS. |
| Estructuras de Datos | [`EEDD/`](./EEDD/) ([README](./EEDD/README.md)) | C++17, CMake | Desarrollo incremental del sistema *VuelaFlight* usando vectores dinámicos, listas enlazadas, árboles AVL, STL, tablas hash y mallas regulares. |
| Inteligencia Artificial | [`IA/`](./IA/) ([README](./IA/README.md)) | Java, JADE | Introducción a JADE, algoritmos de búsqueda (BPA y A\*) en MouseRun y jugadores con Minimax y poda Alfa-Beta. |
| Sistemas Multimedia | [`Multimedia/`](./Multimedia/) ([README](./Multimedia/README.md)) | Java 21, JavaFX 21, Maven | Aplicación interactiva multimedia tipo trivial/quiz con soporte de imágenes, audio, vídeo y multijugador local. |
| Arquitectura de Computadores | [`AC/`](./AC/) ([README](./AC/README.md)) | Ensamblador RISC-V | Entregas y prácticas de programación en ensamblador RISC-V junto con sus memorias técnicas. |
| Administración de Bases de Datos | [`Administracion-BBDD/`](./Administracion-BBDD/) ([README](./Administracion-BBDD/README.md)) | Oracle SQL, PL/SQL | Cursores, triggers, usuarios DBA, *database links*, Oracle Data Pump y optimización. |
| Bases de Datos | [`Bases-de-Datos/`](./Bases-de-Datos/) ([README](./Bases-de-Datos/README.md)) | Oracle SQL | DDL, consultas, agregaciones, manipulación DML y vistas. |
| Diseño de Algoritmos | [`DALG/`](./DALG/) ([README](./DALG/README.md)) | C, CMake | Divide y vencerás, algoritmos voraces, programación dinámica y vuelta atrás. |
| Informática Gráfica y Visualización | [`IGV/`](./IGV/) ([README](./IGV/README.md)) | C++, OpenGL, CMake, Conan | Escenas 3D, cámaras, mallas, iluminación, texturas y proyecto final documentado. |
| Interacción Persona-Ordenador | [`IPO/`](./IPO/) ([README](./IPO/README.md)) | Java 22, JavaFX 23, Maven | Aplicación de gestión de citas internacionalizada (español, inglés e italiano). |
| Minería Web | [`Mineria-Web/`](./Mineria-Web/) ([README](./Mineria-Web/README.md)) | Python, Scikit-learn, Pandas, GML | *Crawler* de GitHub, *clustering*/clasificación de noticias y análisis de logs web. |
| Procesamiento de Lenguaje Natural | [`PLN/`](./PLN/) ([README](./PLN/README.md)) | Python, Jupyter, PyTorch, Transformers | Notebooks de procesamiento de texto y proyecto final de análisis de sentimiento con stacking de Transformers. |
| Fundamentos de Arquitectura de Computadores | [`FAC/`](./FAC/) ([README](./FAC/README.md)) | Ensamblador Intel 8085 | Prácticas y ejercicios en ensamblador 8085 (`.sim`). |
| Fundamentos de Programación | [`FP/`](./FP/) ([README](./FP/README.md)) | C++ | Colección progresiva de ejercicios desde lo básico hasta punteros (`01` a `09`). |
| Metaheurísticas | [`Metaheuristicas/`](./Metaheuristicas/) ([README](./Metaheuristicas/README.md)) | Java | Seminario y prácticas sobre TSP (Greedy, Búsqueda Local, Búsqueda Tabú y Algoritmos Genéticos). |
| Programación Orientada a Objetos | [`POO/`](./POO/) ([README](./POO/README.md)) | C++14, CMake | Diseño orientado a objetos, excepciones, asociación y composición de clases. |
| Procesamiento de Imágenes y Vídeo | [`PIV/`](./PIV/) ([README](./PIV/README.md)) | Python, OpenCV, Jupyter | Visión artificial: histogramas, convolución, filtrado en frecuencia, Otsu, Haar Cascades, MNIST y flujo óptico. |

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
- [`AC/`](./AC/)
  - [`entregas/`](./AC/entregas/) — Entregas oficiales de las prácticas 1–5 (`.s` y `.docx`)
  - [`practicas/`](./AC/practicas/) — Colección de ejercicios prácticos 1–5 en RISC-V
- [`Administracion-BBDD/`](./Administracion-BBDD/)
  - [`practica-2/`](./Administracion-BBDD/practica-2/) · [`practica-3/`](./Administracion-BBDD/practica-3/) · [`practica-4/`](./Administracion-BBDD/practica-4/) · [`practica-5/`](./Administracion-BBDD/practica-5/) · [`practica-6/`](./Administracion-BBDD/practica-6/) · [`practica-7/`](./Administracion-BBDD/practica-7/) — PL/SQL, triggers, DBA, database links, Data Pump y optimización
- [`Bases-de-Datos/`](./Bases-de-Datos/)
  - [`practica-1/`](./Bases-de-Datos/practica-1/) · [`practica-2/`](./Bases-de-Datos/practica-2/) · [`practica-3/`](./Bases-de-Datos/practica-3/) · [`practica-4/`](./Bases-de-Datos/practica-4/) · [`practica-5/`](./Bases-de-Datos/practica-5/) — DDL, consultas SQL, DML y vistas
- [`DALG/`](./DALG/)
  - [`practica-1-divide-y-venceras/`](./DALG/practica-1-divide-y-venceras/) — Ordenación con Divide y Vencerás
  - [`practica-2-voraces/`](./DALG/practica-2-voraces/) — Algoritmos voraces
  - [`practica-3-programacion-dinamica/`](./DALG/practica-3-programacion-dinamica/) — Programación dinámica
  - [`practica-4-vuelta-atras/`](./DALG/practica-4-vuelta-atras/) — Vuelta atrás (*backtracking*)
- [`IGV/`](./IGV/)
  - [`practica-1/`](./IGV/practica-1/) · [`practica-2a/`](./IGV/practica-2a/) · [`practica-3a/`](./IGV/practica-3a/) · [`practica-3b/`](./IGV/practica-3b/) · [`practica-4/`](./IGV/practica-4/) — Prácticas de OpenGL / C++
  - [`proyecto-final/`](./IGV/proyecto-final/) — Proyecto final (código, documentación PDF y vídeo)
- [`IPO/`](./IPO/)
  - [`practica-4/`](./IPO/practica-4/) — Gestor de citas internacionalizado en JavaFX
- [`Mineria-Web/`](./Mineria-Web/)
  - [`practica-1/`](./Mineria-Web/practica-1/) · [`practica-2/`](./Mineria-Web/practica-2/) · [`practica-3/`](./Mineria-Web/practica-3/) — *Crawler*, *clustering*/clasificación y análisis de logs en Python
- [`PLN/`](./PLN/)
  - [`practicas/`](./PLN/practicas/) — Notebooks de prácticas 1–4
  - [`proyecto-final/`](./PLN/proyecto-final/) — Pipeline de stacking de Transformers y datos
- [`FAC/`](./FAC/)
  - [`practica-1/`](./FAC/practica-1/) · [`practica-2/`](./FAC/practica-2/) · [`practica-3/`](./FAC/practica-3/) — Prácticas en ensamblador 8085
- [`FP/`](./FP/)
  - [`01-basicos-y-secuenciales/`](./FP/01-basicos-y-secuenciales/) → [`09-punteros/`](./FP/09-punteros/) — 9 bloques de ejercicios ordenados por complejidad
- [`Metaheuristicas/`](./Metaheuristicas/)
  - [`seminario-2/`](./Metaheuristicas/seminario-2/) · [`practica-1/`](./Metaheuristicas/practica-1/) · [`practica-2/`](./Metaheuristicas/practica-2/) — Trayectoria, búsqueda tabú y algoritmos genéticos sobre TSP
- [`POO/`](./POO/)
  - [`practica-1/`](./POO/practica-1/) · [`practica-3/`](./POO/practica-3/) · [`practica-4/`](./POO/practica-4/) — Clases, excepciones, composición y agregación en C++
- [`PIV/`](./PIV/)
  - [`practica-1/`](./PIV/practica-1/) · [`practica-2/`](./PIV/practica-2/) · [`practica-3/`](./PIV/practica-3/) · [`practica-4/`](./PIV/practica-4/) · [`practica-5/`](./PIV/practica-5/) · [`practica-6/`](./PIV/practica-6/) · [`practica-7/`](./PIV/practica-7/) · [`practica-8/`](./PIV/practica-8/) · [`practica-9/`](./PIV/practica-9/) — Prácticas de visión artificial en Python y OpenCV

## Archivos excluidos (`.gitignore`)

El archivo [`.gitignore`](./.gitignore) global en la raíz ignora archivos compilados, temporales, de IDEs y dependencias generadas (`target/`, `out/`, `cmake-build-*/`, `.idea/`, `*.class`, `*.exe`, `*.obj`, `*.rar`, logs de JADE, etc.), manteniendo únicamente los wrappers y librerías locales imprescindibles (`maven-wrapper.jar` y `3-jade.jar`).
