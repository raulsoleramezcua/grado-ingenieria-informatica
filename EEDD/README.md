# Estructuras de Datos (EEDD)

Prácticas de la asignatura **Estructuras de Datos** (Grado en Ingeniería Informática, Universidad de Jaén), implementadas en **C++17** con **CMake**. El conjunto de prácticas construye de forma incremental el sistema **VuelaFlight** para la gestión de aeropuertos, aerolíneas, rutas y vuelos sobre datasets CSV.

## Prácticas y material

| Práctica | Carpeta | Estructura de datos | Descripción |
|----------|---------|---------------------|-------------|
| Práctica 1 | [`practica-1-vector-dinamico/`](./practica-1-vector-dinamico/) | Vector dinámico (`VDinamico`) | Implementación de `VDinamico` y modelado inicial de `Aeropuerto` y coordenadas `UTM` cargados desde `aeropuertos.csv`. |
| Práctica 2 | [`practica-2-lista-enlazada/`](./practica-2-lista-enlazada/) | Lista enlazada (`ListaEnlazada`) | Incorporación de `ListaEnlazada`, `Ruta` y el gestor `VuelaFlight` (`aeropuertos_v2.csv`, `rutas_v1.csv`). |
| Práctica 3 | [`practica-3-avl/`](./practica-3-avl/) | Árbol AVL (`AVL`) | Implementación de árbol binario de búsqueda balanceado `AVL` y gestión de `Aerolinea` (`aerolineas_v1.csv`). |
| Práctica 4 | [`practica-4-stl-vuelos/`](./practica-4-stl-vuelos/) | Contenedores STL | Migración a contenedores de la biblioteca estándar (STL) e incorporación de las clases `Vuelo` y `Fecha` (`infovuelos_v1.csv`). |
| Práctica 5 | [`practica-5-tabla-hash/`](./practica-5-tabla-hash/) | Tabla de dispersión (`THashAerop`) | Tabla hash para indexación de aeropuertos (`aeropuertos_v3.csv`) y estudio comparativo de colisiones y factor de carga en [`analisis_Thash.md`](./practica-5-tabla-hash/analisis_Thash.md). |
| Práctica 6 | [`practica-6-malla-regular/`](./practica-6-malla-regular/) | Malla regular (`MallaRegular`) | Indexación espacial mediante `MallaRegular` para consultas geográficas eficientes sobre aeropuertos. |
| Tutoría | [`tutoria-colectiva/`](./tutoria-colectiva/) | Estructuras asociativas y lineales | Enunciado en PDF y resolución escrita del ejercicio propuesto para la tutoría colectiva del 7 de diciembre de 2023. |

## Compilación

Desde cualquiera de las carpetas de prácticas:

```bash
cmake -S . -B build
cmake --build build
```
