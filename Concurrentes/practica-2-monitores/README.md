# Práctica 2: Gestión Concurrente de Archivos (Algoritmo del Banquero con Monitores)

> **Asignatura:** Programación Concurrente y Distribuida — Grado en Ingeniería Informática (UJA)  
> **Mecanismo de sincronización:** Monitores

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)


---

## Configuración del repositorio

### Paso 1. Clonar el proyecto desde GitLab

El proyecto base de la práctica está publicado en GitLab en la siguiente dirección:

> **https://gitlab.com/ssccdd/curso2025-26/practicamonitores**

Para obtener una copia local y trabajar con ella desde IntelliJ IDEA, abre IntelliJ y selecciona **File → New → Project from Version Control**. En el campo **URL**, introduce la dirección del repositorio: `https://gitlab.com/ssccdd/curso2025-26/practicamonitores.git`. En **Directory**, selecciona la carpeta de tu ordenador donde quieras guardar el proyecto. Pulsa **Clone**. Si GitLab te solicita autenticación, introduce tus credenciales de GitLab. Una vez completada la clonación, IntelliJ abrirá automáticamente el proyecto.

### Paso 2. Verificar las ramas del proyecto

El proyecto contiene dos ramas además de `main`:

- `analisis-diseno` — rama donde trabajarás la solución de análisis y diseño.
- `implementacion` — rama donde trabajarás la solución de implementación.

Para ver las ramas disponibles en IntelliJ, mira la esquina inferior derecha de la ventana, donde aparece el nombre de la rama activa (normalmente `main`). Haz clic sobre el nombre de la rama y verás el desplegable con todas las ramas del proyecto, tanto locales como remotas. Si solo ves `main`, las ramas remotas aparecerán bajo **Remote Branches**; al hacer clic en una de ellas y seleccionar **Checkout**, IntelliJ creará una rama local vinculada a la remota.

### Paso 3. Vincular con tu repositorio personal en el servidor de la asignatura

El proyecto que acabas de clonar proviene del repositorio base de la asignatura en GitLab, donde no tienes permisos de escritura. Para poder subir tu trabajo, necesitas cambiar el repositorio remoto para que apunte a tu repositorio personal en el servidor de la asignatura (`http://suleiman.ujaen.es:8011`). Previamente debes haber creado un proyecto vacío en tu cuenta de `http://suleiman.ujaen.es:8011` para esta práctica.

**Eliminar el remote original.** En IntelliJ, ve a **Git → Manage Remotes** (o, alternativamente, **VCS → Git → Remotes**). Aparecerá una ventana con la lista de repositorios remotos. Verás un remote llamado `origin` que apunta al repositorio de GitLab del que clonaste. Selecciónalo y pulsa el botón **−** (eliminar) para borrarlo. Confirma la eliminación.

**Añadir tu repositorio personal como nuevo `origin`.** En la misma ventana de **Manage Remotes**, pulsa el botón **+** para añadir un nuevo remote. Como nombre, introduce `origin`. Como URL, introduce la dirección HTTP de tu proyecto personal en el servidor de la asignatura, que tendrá un formato similar a `http://suleiman.ujaen.es:8011/tu-usuario/practicamonitores.git`. Pulsa **OK** para confirmar.

**Subir las ramas a tu repositorio personal.** Para enviar por primera vez todo el contenido del proyecto a tu repositorio, usa **Git → Push** (o `Ctrl+Shift+K`). Asegúrate de que se incluyen todas las ramas (`main`, `analisis-diseno`, `implementacion`) y pulsa **Push**.

### Flujo de trabajo habitual

A partir de este momento, tu proyecto local está vinculado únicamente a tu repositorio personal en el servidor de la asignatura. El flujo habitual para guardar tu progreso es el siguiente.

Primero, guarda todos los ficheros modificados. Después, abre la ventana de commit con **Git → Commit** (o `Ctrl+K`). Selecciona los ficheros que quieras incluir, escribe un mensaje descriptivo del commit, y pulsa **Commit**. Para enviar los commits a tu repositorio, usa **Git → Push** (o `Ctrl+Shift+K`) y pulsa **Push**.

---

## Descripción del problema

### Contexto

Los sistemas de archivos de alto rendimiento deben gestionar el acceso concurrente a recursos compartidos sin caer en interbloqueos (*deadlocks*). Un sistema de archivos que permita que múltiples procesos accedan simultáneamente a secciones del mismo archivo grande puede llegar a un estado en el que cada proceso espera un recurso que retiene otro proceso, bloqueando el sistema indefinidamente.

Esta práctica simula ese escenario utilizando **monitores** como único mecanismo de sincronización. El componente central es un **Gestor de Archivos** que implementa el **Algoritmo del Banquero** de Dijkstra para garantizar que el sistema nunca alcance un estado inseguro. El **monitor de recursos** proporciona la infraestructura de sincronización necesaria (exclusión mutua y variables de condición) para que los procesos y el Gestor interactúen de forma correcta en un entorno concurrente, pero no toma decisiones sobre la gestión de recursos: todas las decisiones de admisión, evaluación de seguridad y asignación son responsabilidad exclusiva del Gestor.

### Parámetros del sistema

El sistema gestiona un archivo dividido en **secciones**. Cada sección tiene un número máximo de accesos simultáneos que pueden concederse. Estos parámetros son **configurables**: la interfaz `Constantes` define los valores del escenario por defecto, pero los tests pueden emplear configuraciones diferentes para verificar el comportamiento del sistema en distintas situaciones.

**Escenario por defecto (3 secciones):**

| Sección | Capacidad total |
|---------|----------------|
| S₀      | 10 accesos      |
| S₁      | 5 accesos       |
| S₂      | 7 accesos       |

Estos valores se representan mediante el **vector de recursos totales** `Total = {10, 5, 7}`. El vector `Disponible` refleja en cada instante cuántos accesos quedan libres en cada sección. Al inicio, antes de que ningún proceso se haya registrado, `Disponible = Total`.

### Los procesos

Cada proceso simula un cliente que accede concurrentemente al sistema de archivos. Al crearse, un proceso declara dos elementos clave:

- El **vector de máximos**: cuántos accesos podría necesitar *como máximo* a cada sección a lo largo de su vida.
- El **número de solicitudes** que realizará durante su fase de trabajo.

Opcionalmente, al crear un proceso para pruebas deterministas, se puede proporcionar la **secuencia exacta de solicitudes y liberaciones** que el proceso ejecutará en cada ciclo de trabajo. Si no se proporciona, el proceso genera solicitudes aleatorias dentro de los rangos válidos. Esta dualidad permite tests 100 % reproducibles sin imponer restricciones al comportamiento aleatorio en la ejecución normal.

El ciclo de vida de cada proceso se divide en tres fases.

**Fase de inicio — Registro con control de admisión.** El proceso deposita su solicitud de registro en el monitor de recursos, declarando su vector de máximos, y **queda a la espera** de que el Gestor de Archivos la resuelva. El Gestor evalúa si la incorporación del proceso mantiene el sistema en estado seguro. Si es así, el proceso es **aceptado** y puede continuar a la fase de trabajo. Si no es así, el proceso es **rechazado**: recibe la notificación de rechazo del Gestor y finaliza inmediatamente sin ejecutar ninguna solicitud. El proceso rechazado no realiza nuevos intentos de registro; su ejecución termina en ese punto registrando únicamente su evento de rechazo y su evento de finalización.

**Fase de trabajo.** El proceso realiza exactamente el número de solicitudes que declaró en su creación. Cada solicitud sigue el patrón solicitar → trabajar → liberar:

1. El proceso deposita su solicitud de accesos adicionales en el monitor de recursos, indicando cuántos necesita de cada sección. El Gestor recibe la solicitud, ejecuta el algoritmo de seguridad y decide si concederla. Si la concesión llevaría a un estado inseguro, el proceso queda **bloqueado** dentro del monitor hasta que otros procesos liberen recursos y el Gestor determine que el estado ha pasado a ser seguro.
2. Una vez concedidos los recursos, el proceso simula un tiempo de trabajo (configurable mediante un factor de escala temporal).
3. El proceso libera parte o la totalidad de los recursos asignados a través del monitor.

**Fase de finalización.** El proceso se da de baja del monitor, que libera cualquier recurso residual y lo elimina del registro. El proceso registra su evento de finalización con el resumen de su actividad.

**Registro de eventos.** Cada proceso debe registrar los eventos correspondientes a cada fase de su ciclo de vida en la `CopyOnWriteArrayList<String>` compartida. Este registro es imprescindible: los tests verifican el correcto funcionamiento de cada proceso inspeccionando sus eventos. En particular, un proceso debe registrar su registro (aceptación o rechazo), cada solicitud de recursos, los posibles bloqueos sufridos, las concesiones obtenidas, las liberaciones realizadas y su evento de finalización con el resumen acumulado de su actividad (solicitudes realizadas, bloqueos sufridos). La ausencia de cualquiera de estos eventos se considera un error de implementación.

**Interrupción segura.** Si un proceso es interrumpido durante cualquier fase de su ciclo de vida (incluido el bloqueo dentro de `solicitarRecursos`), debe finalizar de forma ordenada: liberar todos los recursos que tenga asignados a través del monitor, registrar el evento `FIN` con el resumen de su actividad, y garantizar que la invariante de conservación del sistema se mantiene. Un proceso interrumpido simula la conclusión de su última solicitud antes de terminar.

**Escenario por defecto (5 procesos):**

| Proceso | Máx. S₀ | Máx. S₁ | Máx. S₂ | Solicitudes |
|---------|---------|---------|---------|-------------|
| P₀      | 7       | 5       | 3       | 3           |
| P₁      | 3       | 2       | 2       | 2           |
| P₂      | 9       | 0       | 2       | 4           |
| P₃      | 2       | 2       | 2       | 2           |
| P₄      | 4       | 3       | 3       | 3           |

### El Gestor de Archivos

El Gestor de Archivos es un **hilo activo** que simula el comportamiento del sistema operativo. Es el responsable exclusivo de todas las decisiones de gestión de recursos: control de admisión, evaluación de seguridad y asignación de accesos. Opera como un servidor que procesa las peticiones que los procesos depositan en el monitor de recursos.

Sus responsabilidades son:

**Control de admisión.** Cuando un proceso solicita registrarse, el Gestor evalúa si su incorporación mantiene el estado seguro del sistema. Si el vector de máximos del nuevo proceso no excede los recursos totales y existe al menos una secuencia segura de finalización para todos los procesos (incluido el nuevo), el Gestor acepta al proceso. En caso contrario, lo rechaza. En ambos casos genera el evento correspondiente.

**Gestión de solicitudes.** Ante cada solicitud de recursos, el Gestor ejecuta el **algoritmo de comprobación de seguridad** (*safety algorithm*) de Dijkstra para determinar si conceder la petición llevaría a un estado seguro. Si es seguro, actualiza las matrices y concede los recursos. Si no lo es, el proceso solicitante queda bloqueado dentro del monitor hasta que una liberación de recursos por parte de otro proceso cambie el estado del sistema.

**Registro de eventos.** El Gestor registra todos los eventos relevantes de su actividad: inicio, admisiones, rechazos, evaluaciones de solicitudes, secuencias seguras encontradas, liberaciones procesadas y su evento de finalización.

**Finalización ordenada.** El Gestor de Archivos debe poder finalizarse limpiamente mediante interrupción de su hilo. Sin embargo, antes de terminar, el Gestor debe garantizar que no existen solicitudes pendientes sin resolver en el monitor. Si en el momento de recibir la señal de finalización quedan procesos bloqueados esperando recursos, el Gestor debe dar una respuesta definitiva a cada solicitud pendiente (ya sea concediéndola si el estado lo permite, ya sea forzando la finalización del proceso solicitante) de modo que al concluir la ejecución todos los recursos hayan sido devueltos y la invariante de conservación del sistema (`Disponible + AsignaciónTotal = Total`) sea verificable por los tests. Solo cuando no queden solicitudes pendientes, el Gestor registra su evento `FIN` con el resumen de su actividad.

### El monitor de recursos

El monitor de recursos es el componente de sincronización central de la práctica. Es un **objeto compartido** (no es un hilo) al que acceden tanto los procesos como el Gestor de Archivos. Su responsabilidad es proporcionar la infraestructura de sincronización necesaria para que la interacción concurrente entre procesos y Gestor sea correcta: garantiza exclusión mutua en el acceso a las estructuras de datos compartidas y proporciona mecanismos de bloqueo y desbloqueo por condición para coordinar la espera y reactivación de los procesos. El monitor **no toma decisiones** sobre admisión ni seguridad; todas las evaluaciones del algoritmo del banquero son responsabilidad del Gestor.

El alumno tiene libertad para elegir la implementación interna del monitor: puede utilizar `synchronized` con `wait`/`notify`/`notifyAll`, o bien `ReentrantLock` con objetos `Condition`. Lo que debe garantizar en cualquier caso es:

- **Exclusión mutua** (*mutual exclusion*) en el acceso a las estructuras compartidas del monitor: ningún par de hilos accede simultáneamente a los datos internos.
- **Sincronización por condición** (*condition synchronization*): los procesos se bloquean cuando el Gestor determina que el estado es inseguro para su solicitud y se despiertan cuando una liberación de recursos podría cambiar esa evaluación.

**Nota sobre `synchronized` y variables de condición.** Si el alumno opta por utilizar `synchronized` con `wait`/`notify`, debe tener en cuenta que este mecanismo proporciona una única cola de espera implícita asociada al objeto monitor. Esto resulta insuficiente cuando la solución de diseño requiere distinguir entre distintas condiciones de sincronización (por ejemplo, la espera por admisión y la espera por concesión de recursos son condiciones semánticamente diferentes). En ese caso, el alumno deberá implementar un mecanismo que permita simular múltiples variables de condición sobre `synchronized`, de forma que cada condición de bloqueo tenga su propia lógica de evaluación y despertar selectivo. No se permite utilizar un único objeto genérico como condición de bloqueo para todas las situaciones de espera, ya que esto impediría una implementación fiel a la solución de diseño y comprometería la corrección de la señalización.

El monitor expone una **interfaz pública** cuyos métodos serán los que los tests utilicen para verificar su correcto funcionamiento. Estos métodos se dividen en dos categorías:

**Métodos de operación** — los que invocan los procesos y el Gestor durante la ejecución de la simulación: registrar un proceso con su vector de máximos, depositar una solicitud de recursos (con posibilidad de bloqueo), liberar recursos, dar de baja a un proceso, y los mecanismos de coordinación entre procesos y Gestor (notificación de peticiones pendientes, señalización de respuestas).

**Métodos de inspección** — los que permiten a los tests consultar el estado interno del monitor sin alterar su funcionamiento. Estos métodos dan acceso a valores que deben ser verificables en cualquier punto de la ejecución: el vector de recursos disponibles, la asignación actual de un proceso, la necesidad restante de un proceso, si el estado actual es seguro y cuál es la secuencia segura. Estos valores son los que los tests contrastarán contra los resultados esperados para determinar si la implementación es correcta.

### Restricciones de diseño

La solución debe cumplir las siguientes restricciones, que deben quedar reflejadas tanto en el documento de análisis y diseño como en la implementación.

**Mecanismo de sincronización.** El único mecanismo permitido es el **monitor**, implementado mediante `synchronized` con `wait`/`notify`/`notifyAll`, o bien mediante `ReentrantLock` con objetos `Condition`. No se permite `Semaphore`, `CountDownLatch`, `CyclicBarrier`, `Phaser`, ni ningún otro primitivo de sincronización de `java.util.concurrent` distinto de `ReentrantLock` y `Condition`. Sí se permite `CopyOnWriteArrayList` para la lista de eventos (por ser thread-safe por diseño).

**Patrón de interacción.** Los procesos y el Gestor interactúan a través de los métodos sincronizados del monitor de recursos. El monitor es el punto de encuentro entre los hilos-proceso y el hilo-gestor. El monitor no ejecuta lógica de decisión: se limita a proporcionar exclusión mutua, bloqueo por condición y acceso controlado a las estructuras de datos compartidas. Toda la lógica del algoritmo del banquero reside en el Gestor.

**Ejecución de hilos.** Mediante `ExecutorService` obtenido de `Executors`. No se deben crear hilos directamente con `new Thread()`.

**Sin salida por consola.** Toda la actividad se registra en la `CopyOnWriteArrayList<String>` compartida.

**Diseño parametrizado.** El número de secciones, las capacidades de cada sección, el número de procesos y sus máximos no están fijados en el código. Las interfaces aceptan estos valores como parámetros de construcción. Las constantes del escenario por defecto definidas en `Constantes` solo se utilizan como ejemplo concreto para el enunciado y para los tests de escenario completo.

---

## Semántica de las variables de condición

### En el análisis y diseño

El documento de análisis y diseño (Parte I) debe utilizar la **semántica de retorno forzado** (`resume()`) para las variables de condición del monitor. Bajo esta semántica, cuando un hilo ejecuta una operación `resume()` (equivalente a `signal()`) sobre una variable de condición, el hilo señalizado se desbloquea y **retoma la ejecución inmediatamente** dentro del monitor, mientras que el hilo señalizador abandona la ejecución del procedimiento del monitor. Esta es la semántica clásica propuesta por Hoare: el hilo que señaliza cede el control al hilo despertado, garantizando que la condición que motivó la señalización sigue siendo cierta en el momento en que el hilo despertado la evalúa.

El alumno debe diseñar su solución de pseudocódigo con esta semántica, ya que permite razonar con mayor rigor sobre las propiedades de corrección del monitor: si una operación `resume()` despierta a un proceso, este puede confiar en que la condición es verdadera sin necesidad de reevaluarla.

### En la implementación

Java no implementa la semántica de Hoare. Tanto `notify()` (en `synchronized`) como `signal()` (en `Condition`) siguen una semántica de **desbloquear y continuar** (*signal and continue*): el hilo señalizador continúa ejecutándose dentro del monitor y el hilo despertado compite por readquirir el cerrojo como cualquier otro hilo. Esto significa que, entre el momento de la señalización y el momento en que el hilo despertado efectivamente retoma la ejecución, otro hilo puede haber modificado el estado del monitor, invalidando la condición.

Por esta razón, en la implementación Java toda espera sobre una variable de condición debe realizarse dentro de un **bucle de reevaluación** (`while`, no `if`). El alumno debe ser consciente de esta diferencia y documentarla: la solución de diseño (con `resume()`) y la solución de implementación (con `signal()` dentro de un bucle `while`) son semánticamente diferentes, y el paso de una a otra debe estar justificado.

---

## Entregas de la práctica

La práctica se divide en dos entregas sucesivas, cada una trabajada en su propia rama del repositorio.

### Parte I — Análisis y diseño

En esta primera entrega, el alumno debe resolver el problema de concurrencia como un ejercicio teórico. El análisis y diseño debe cubrir **todos los componentes concurrentes** del sistema, no solo el monitor: el pseudocódigo y la justificación deben incluir tanto el diseño del monitor de recursos (invariantes, variables de condición con semántica de retorno forzado `resume()`, métodos sincronizados) como el ciclo de vida completo de los procesos (fases de registro, trabajo y finalización) y el comportamiento del Gestor de Archivos. No es necesario identificar por separado las variables compartidas como paso previo, puesto que el propio monitor es el elemento compartido que encapsula el estado del sistema, y la lista segura de eventos (`CopyOnWriteArrayList`) es thread-safe por diseño. El trabajo se realiza en la rama `analisis-diseno` del repositorio.

📄 **[Instrucciones completas para el análisis y diseño](docs/analisis-diseno.md)**

### Parte II — Implementación

En esta segunda entrega, el alumno implementa en Java la solución que diseñó en la Parte I. La implementación debe ser **coherente con el análisis y diseño entregado** por el propio alumno: las variables de condición, los invariantes, la política de señalización y la estructura general del pseudocódigo deben tener una correspondencia directa y reconocible en el código Java. Esta coherencia actúa como **control de autoría** de la práctica.

Si durante la fase de implementación el alumno detecta errores o mejoras necesarias en su diseño original, puede y debe corregirlos, pero **toda modificación posterior a la entrega de la Parte I debe quedar explícitamente documentada** en el repositorio (en un apartado de cambios o en los comentarios de los commits correspondientes), indicando qué se cambió y por qué. Estas correcciones no alterarán la nota obtenida en la Parte I, pero su ausencia sí tiene consecuencias: **si la implementación entregada no guarda concordancia con el análisis y diseño (ni con sus correcciones documentadas), la entrega de implementación no será evaluable.**

La evaluación se realiza mediante tests JUnit que no se proporcionan al alumno, pero cuyo alcance se describe en detalle en el documento de implementación. El trabajo se realiza en la rama `implementacion` del repositorio.

📄 **[Instrucciones completas para la implementación](docs/implementacion.md)**
