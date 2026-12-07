# Sistemas Multimedia

Proyecto de la asignatura **Sistemas Multimedia** (Grado en Ingeniería Informática, Universidad de Jaén), desarrollado en **Java 21** con **JavaFX 21** y **Apache Maven**.

## Proyectos

| Proyecto | Carpeta | Tecnologías | Descripción |
|----------|---------|-------------|-------------|
| Proyecto Multimedia | [`proyecto-multimedia/`](./proyecto-multimedia/) | Java 21, JavaFX 21, JavaFX Media, Maven | Juego interactivo multimedia tipo quiz/trivial con modos **Un Jugador** y **Multijugador Local**, banco de preguntas en [`Preguntas/`](./proyecto-multimedia/Preguntas/), recursos de imagen, audio y vídeo en [`Multimedia/`](./proyecto-multimedia/Multimedia/), documentación técnica ([`Documentacion_Proyecto.pdf`](./proyecto-multimedia/Documentacion_Proyecto.pdf)) y vídeo demostrativo ([`Video_Presentacion.mp4`](./proyecto-multimedia/Video_Presentacion.mp4)). |

## Ejecución

Desde la carpeta del proyecto (usando el wrapper de Maven incluido):

```bash
cd proyecto-multimedia
./mvnw clean javafx:run
```

En Windows PowerShell o CMD:

```powershell
cd proyecto-multimedia
.\mvnw.cmd clean javafx:run
```
