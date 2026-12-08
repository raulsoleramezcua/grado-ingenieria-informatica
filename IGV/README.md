# Informática Gráfica y Visualización (IGV)

Prácticas y proyecto final de **Informática Gráfica y Visualización** (Grado en Ingeniería Informática, Universidad de Jaén), desarrollados en **C++** con **OpenGL**, **FreeGLUT**, **CMake** y **Conan**.

## Prácticas y proyecto

| Entrega | Carpeta | Contenido |
|---------|---------|-----------|
| Práctica 1 | [`practica-1/`](./practica-1/) | Introducción a OpenGL, ventana gráfica e interfaz (`igvInterfaz`, `pr1.cpp`) con `CMakeLists.txt` y Conan. |
| Práctica 2a | [`practica-2a/`](./practica-2a/) | Escena 3D y transformaciones geométricas (`igvEscena3D`, `igvInterfaz`, `pr2a.cpp`). |
| Práctica 3a | [`practica-3a/`](./practica-3a/) | Cámaras y modelado con mallas de triángulos y primitivas (`igvCamara`, `igvCilindro`, `igvMallaTriangulos`, `igvPunto3D`). |
| Práctica 3b | [`practica-3b/`](./practica-3b/) | Memoria de la práctica ([`Practica-3b.pdf`](./practica-3b/Practica-3b.pdf)). |
| Práctica 4 | [`practica-4/`](./practica-4/) | Iluminación, materiales y carga de texturas PNG con `lodepng` (`igvFuenteLuz`, `igvMaterial`, `igvTextura`, `map.png`). |
| Proyecto Final | [`proyecto-final/`](./proyecto-final/) | Código completo en [`codigo/`](./proyecto-final/codigo/), documentación ([`Documentacion-proyecto-final-IGV.pdf`](./proyecto-final/Documentacion-proyecto-final-IGV.pdf)) y vídeo de prueba ([`Video-de-prueba.mp4`](./proyecto-final/Video-de-prueba.mp4)). |

## Compilación

En las carpetas con `CMakeLists.txt` y `conanfile.py` (`practica-1/`, `practica-4/`, `proyecto-final/codigo/`):

```bash
cmake -S . -B build -DCMAKE_PROJECT_TOP_LEVEL_INCLUDES=conan_provider.cmake
cmake --build build
```
