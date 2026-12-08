# Diseño de Algoritmos (DALG)

Prácticas de la asignatura **Diseño de Algoritmos** (Grado en Ingeniería Informática, Universidad de Jaén), implementadas en **C** con **CMake** sobre estructuras auxiliares (`ivector`, `fvector`, `imatriz2d`).

## Prácticas

| Práctica | Carpeta | Paradigma algorítmico | Descripción |
|----------|---------|-----------------------|-------------|
| Práctica 1 | [`practica-1-divide-y-venceras/`](./practica-1-divide-y-venceras/) | Divide y Vencerás | Ordenación híbrida combinando ordenación clásica y Divide y Vencerás con umbral configurable (`main.c`). |
| Práctica 2 | [`practica-2-voraces/`](./practica-2-voraces/) | Algoritmos Voraces (*Greedy*) | Dos ejercicios de planificación y selección voraz ([`ejercicio-1/`](./practica-2-voraces/ejercicio-1/) y [`ejercicio-2/`](./practica-2-voraces/ejercicio-2/)). |
| Práctica 3 | [`practica-3-programacion-dinamica/`](./practica-3-programacion-dinamica/) | Programación Dinámica | Resolución tabular de recurrencias y problemas de optimización mediante `fvector` e `imatriz2d`. |
| Práctica 4 | [`practica-4-vuelta-atras/`](./practica-4-vuelta-atras/) | Vuelta Atrás (*Backtracking*) | Búsqueda con poda y comprobación de factibilidad (`factibilidad`) en espacio de soluciones. |

## Compilación

Desde cualquiera de las carpetas que contienen `CMakeLists.txt`:

```bash
cmake -S . -B build
cmake --build build
```
