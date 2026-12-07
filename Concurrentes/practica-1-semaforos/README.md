# Práctica 1: Simulación de Gestión de Memoria con Semáforos
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)

## Configuración del repositorio

### Paso 1. Clonar el proyecto desde GitLab

El proyecto base de la práctica está publicado en GitLab en la siguiente dirección:

> **https://gitlab.com/ssccdd/curso2025-26/practicasemaforos**

Para obtener una copia local y trabajar con ella desde IntelliJ IDEA, abre IntelliJ y selecciona **File → New → Project from Version Control**. En el campo **URL**, introduce la dirección del repositorio: `https://gitlab.com/ssccdd/curso2025-26/practicasemaforos.git`. En **Directory**, selecciona la carpeta de tu ordenador donde quieras guardar el proyecto. Pulsa **Clone**. Si GitLab te solicita autenticación, introduce tus credenciales de GitLab. Una vez completada la clonación, IntelliJ abrirá automáticamente el proyecto.

### Paso 2. Verificar las ramas del proyecto

El proyecto contiene dos ramas además de `main`:

- `analisis-diseno` — rama donde trabajarás la solución de análisis y diseño.
- `implementacion` — rama donde trabajarás la solución de implementación.

Para ver las ramas disponibles en IntelliJ, mira la esquina inferior derecha de la ventana, donde aparece el nombre de la rama activa (normalmente `main`). Haz clic sobre el nombre de la rama y verás el desplegable con todas las ramas del proyecto, tanto locales como remotas. Si solo ves `main`, las ramas remotas aparecerán bajo **Remote Branches**; al hacer clic en una de ellas y seleccionar **Checkout**, IntelliJ creará una rama local vinculada a la remota.

### Paso 3. Vincular con tu repositorio personal en el servidor de la asignatura

El proyecto que acabas de clonar proviene del repositorio base de la asignatura en GitLab, donde no tienes permisos de escritura. Para poder subir tu trabajo, necesitas cambiar el repositorio remoto para que apunte a tu repositorio personal en el servidor de la asignatura (`http://suleiman.ujaen.es:8011`). Previamente debes haber creado un proyecto vacío en tu cuenta de `http://suleiman.ujaen.es:8011` para esta práctica.

**Eliminar el remote original.** En IntelliJ, ve a **Git → Manage Remotes** (o, alternativamente, **VCS → Git → Remotes**). Aparecerá una ventana con la lista de repositorios remotos. Verás un remote llamado `origin` que apunta al repositorio de GitLab del que clonaste. Selecciónalo y pulsa el botón **−** (eliminar) para borrarlo. Confirma la eliminación. Esto es necesario para evitar que accidentalmente intentes subir tu trabajo al repositorio base de la asignatura, donde no tienes permisos.

**Añadir tu repositorio personal como nuevo `origin`.** En la misma ventana de **Manage Remotes**, pulsa el botón **+** para añadir un nuevo remote. Como nombre, introduce `origin`. Como URL, introduce la dirección HTTP de tu proyecto personal en el servidor de la asignatura, que tendrá un formato similar a `http://suleiman.ujaen.es:8011/tu-usuario/practicasemaforos.git`. Pulsa **OK** para confirmar. Ahora `origin` apunta a tu repositorio personal, que es donde subirás todo tu trabajo.

**Subir las ramas a tu repositorio personal.** Para enviar por primera vez todo el contenido del proyecto a tu repositorio, usa **Git → Push** (o `Ctrl+Shift+K`). Asegúrate de que se incluyen todas las ramas (`main`, `analisis-diseno`, `implementacion`) y pulsa **Push**. IntelliJ te pedirá tus credenciales del servidor de la asignatura (las mismas que usas para acceder a `http://suleiman.ujaen.es:8011`).

### Flujo de trabajo habitual

A partir de este momento, tu proyecto local está vinculado únicamente a tu repositorio personal en el servidor de la asignatura. El flujo habitual para guardar tu progreso es el siguiente.

Primero, guarda todos los ficheros modificados. Después, abre la ventana de commit con **Git → Commit** (o `Ctrl+K`). Selecciona los ficheros que quieras incluir, escribe un mensaje descriptivo del commit, y pulsa **Commit**. Para enviar los commits a tu repositorio, usa **Git → Push** (o `Ctrl+Shift+K`) y pulsa **Push**.

---

## Descripción del problema

### Contexto

En los sistemas operativos modernos, la gestión de memoria virtual es uno de los subsistemas donde la concurrencia desempeña un papel central. Múltiples procesos compiten por un número limitado de marcos de página físicos, y un componente del sistema operativo —el gestor de memoria— debe atender sus peticiones de forma segura y eficiente.

Esta práctica simula ese escenario utilizando **semáforos** como único mecanismo de sincronización entre los hilos concurrentes. No se permite el uso de `synchronized`, `Lock`, monitores ni ningún otro mecanismo de sincronización.

### Parámetros del sistema

El sistema dispone de **30 marcos de página físicos** que constituyen el recurso compartido principal. Todo proceso que se ejecute en el sistema necesitará marcos de este conjunto finito, y la correcta gestión de su asignación y liberación es el problema central de la práctica.

### Los procesos

Cada proceso simula el comportamiento de un proceso del sistema operativo que necesita memoria para ejecutarse. Su ciclo de vida se divide en tres fases.

**Fase de inicio.** Al crearse, el proceso determina aleatoriamente cuántos marcos lógicos necesitará para su ejecución completa (entre 4 y 8 marcos). No puede comenzar a ejecutarse hasta que el gestor de memoria le asigne sus dos primeros marcos físicos, que corresponden a los marcos lógicos 1 y 2 del proceso. Si no hay marcos físicos disponibles en ese momento, el proceso queda bloqueado hasta que el gestor pueda atender su petición.

**Fase de ejecución.** Una vez iniciado, el proceso realiza un número variable de ciclos de ejecución (entre 8 y 12 ciclos). Cada ciclo simula un tiempo de procesamiento de entre 3 y 5 segundos, y durante cada ciclo el proceso accede a un marco lógico seleccionado aleatoriamente de entre los que necesita. Si ese marco ya está cargado en memoria, el ciclo continúa sin más. Si no lo está, se produce un **fallo de página**: el proceso solicita al gestor de memoria que cargue ese marco y queda bloqueado hasta que la petición se resuelva.

**Fase de finalización.** Cuando el proceso completa su último ciclo de ejecución, libera todos los marcos físicos que tenga asignados, devolviendo su número al total de marcos disponibles del sistema. Antes de terminar, muestra el recuento total de fallos de página que se produjeron durante su ejecución.

### El gestor de memoria

El gestor de memoria es un hilo dedicado que atiende las peticiones de los procesos de forma secuencial, procesando una petición cada vez. Opera como un servidor que extrae peticiones de un buffer compartido y las resuelve según las siguientes reglas.

**Peticiones de inicio.** Cuando un proceso solicita iniciar su ejecución, el gestor intenta asignarle 2 marcos físicos del total disponible. Si hay al menos 2 marcos libres, los asigna y notifica al proceso para que comience a ejecutarse. Si no los hay, el gestor contabiliza un fallo de asignación y vuelve a colocar la petición en el buffer para procesarla más adelante, cuando puedan haberse liberado marcos.

**Peticiones de carga de marco.** Cuando un proceso sufre un fallo de página, el gestor evalúa si puede asignarle un marco físico adicional. La decisión depende de dos condiciones: que haya marcos físicos libres en el sistema y que el proceso no haya alcanzado ya el máximo de **4 marcos** asignados. Si ambas condiciones se cumplen, se asigna un marco nuevo. En caso contrario, el gestor notifica al proceso de que no hay marco adicional disponible, y el proceso debe reemplazar su marco más antiguo por el nuevo (política FIFO), sin consumir un marco físico adicional del sistema. El gestor contabiliza un fallo de asignación en este caso.

**Finalización.** El gestor mantiene un contador de fallos de asignación que muestra al terminar su ejecución.

### El proceso sistema

El proceso sistema es el tercer proceso concurrente de la simulación. Su responsabilidad es orquestar el ciclo de vida completo de la simulación: crear los demás procesos, supervisar su ejecución y garantizar la finalización ordenada de todo el sistema.

Su comportamiento es el siguiente. Al iniciar su ejecución, crea y lanza el gestor de memoria como primer hilo del sistema. A continuación, en un bucle, crea y lanza nuevos procesos a intervalos aleatorios de entre 1 y 3 segundos. La simulación se ejecuta durante un total de **4 minutos**. Transcurrido ese tiempo, el proceso sistema finaliza de forma ordenada todos los procesos que aún estén activos y el propio gestor de memoria.

### Restricciones de diseño

La solución debe cumplir las siguientes restricciones, que deben quedar reflejadas tanto en el documento de análisis y diseño como en la implementación.

**Mecanismo de sincronización.** El único mecanismo permitido son los **semáforos** (`java.util.concurrent.Semaphore` en la implementación). Todas las situaciones de exclusión mutua, señalización y control de capacidad deben resolverse exclusivamente con semáforos.

**Comunicación entre procesos y gestor.** Los procesos se comunican con el gestor de memoria a través de un **buffer de peticiones** compartido con capacidad limitada. Cada petición identifica al proceso que la realiza y el tipo de operación solicitada.

**Respuesta individualizada.** El gestor debe poder notificar a cada proceso de forma individual cuando su petición ha sido resuelta, sin afectar al resto de procesos.

**Protección de datos compartidos.** Todas las variables compartidas entre hilos deben estar protegidas adecuadamente para evitar condiciones de carrera.

---

## Entregas de la práctica

La práctica se divide en dos entregas sucesivas, cada una trabajada en su propia rama del repositorio.

### Parte I — Análisis y diseño

En esta primera entrega, el alumno debe resolver el problema de concurrencia como un ejercicio teórico: identificar las variables compartidas, definir los semáforos necesarios con su justificación, y presentar el pseudocódigo completo de la solución. El trabajo se realiza en la rama `analisis-diseno` del repositorio.

📄 **[Instrucciones completas para el análisis y diseño](docs/analisis-diseno.md)**

### Parte II — Implementación

En esta segunda entrega, disponiendo ya del diseño de referencia proporcionado por el profesor, el alumno implementa la solución en Java. La evaluación se realiza mediante tests JUnit que no se proporcionan al alumno, pero cuyo alcance se describe en detalle en el documento de implementación. El trabajo se realiza en la rama `implementacion` del repositorio.

📄 **[Instrucciones completas para la implementación](docs/implementacion.md)**
