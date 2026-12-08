# Programación Orientada a Objetos (POO)

Prácticas de la asignatura **Programación Orientada a Objetos** (Grado en Ingeniería Informática, Universidad de Jaén), implementadas en **C++14** con **CMake**.

## Prácticas

| Práctica | Carpeta | Clases principales | Descripción |
|----------|---------|--------------------|-------------|
| Práctica 1 | [`practica-1/`](./practica-1/) | `Vehiculo` | Introducción a clases, encapsulación, constructores, destructores y memoria dinámica (`vehiculo.h`, `vehiculo.cpp`). |
| Práctica 3 | [`practica-3/`](./practica-3/) | `Temazo`, `Garito`, `Fecha`, `ParametroNoValido` | Asociación de objetos, gestión de fechas, utilidades (`djutils`) y manejo de excepciones propias (`ParametroNoValido`). |
| Práctica 4 | [`practica-4/`](./practica-4/) | `Piloto`, `StarFighter`, `Droide`, `Informe` | Composición, agregación e informes en un sistema de flota espacial. |

## Compilación

Desde cualquiera de las carpetas de prácticas:

```bash
cmake -S . -B build
cmake --build build
```
