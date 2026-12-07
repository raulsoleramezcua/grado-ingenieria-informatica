# Parte II — Implementación

## Instrucciones de trabajo

### Rama de trabajo

Todo el trabajo de esta entrega se realiza en la rama `implementacion` del repositorio. Antes de empezar, debes cambiar a esta rama desde IntelliJ.

**Cambiar de rama en IntelliJ.** En la esquina inferior derecha de la ventana de IntelliJ, haz clic sobre el nombre de la rama activa. En el desplegable, busca `implementacion` bajo **Local Branches** o bajo **Remote Branches → origin/implementacion**. Haz clic sobre ella y selecciona **Checkout**. A partir de ese momento, todos los cambios que hagas se registrarán en la rama `implementacion`.

**Punto de partida.** En esta rama encontrarás el código base del proyecto organizado en tres paquetes:

- **`es.ujaen.ssccdd2026.gestorarchivos`** — Constantes simbólicas, enumerados y formatos de evento (`Constantes.java`).
- **`es.ujaen.ssccdd2026.gestorarchivos.datos`** — Interfaces con métodos factoría (`InterfaceMonitorRecursos.java`, `GestorArchivos.java`, `Proceso.java`) y el record de peticiones (`Peticion.java`).
- **`es.ujaen.ssccdd2026.gestorarchivos.monitor`** — Esqueleto de la implementación del monitor (`MonitorRecursos.java`).
- **`es.ujaen.ssccdd2026.gestorarchivos.tareas`** — Esqueletos de las tareas concurrentes (`TareaGestorArchivos.java`, `TareaProceso.java`).

Tu trabajo consiste en completar las clases de implementación (`MonitorRecursos`, `TareaGestorArchivos`, `TareaProceso`), desarrollando la lógica del monitor, del Gestor de Archivos y de los procesos. Las interfaces y sus métodos factoría no deben modificarse.

**Coherencia con el análisis y diseño.** La implementación debe ser coherente con el análisis y diseño entregado en la Parte I: las variables de condición, los invariantes, la política de señalización y la estructura general del pseudocódigo deben tener una correspondencia directa y reconocible en el código Java. Esta coherencia actúa como **control de autoría** de la práctica. Si durante la fase de implementación detectas errores o mejoras necesarias en tu diseño original, puedes y debes corregirlos, pero **toda modificación posterior a la entrega de la Parte I debe quedar explícitamente documentada** en el repositorio (en un apartado de cambios o en los comentarios de los commits correspondientes), indicando qué se cambió y por qué. Estas correcciones no alterarán la nota obtenida en la Parte I, pero su ausencia sí tiene consecuencias: **si la implementación entregada no guarda concordancia con el análisis y diseño (ni con sus correcciones documentadas), la entrega de implementación no será evaluable.**

### Cómo subir tu trabajo al repositorio

El procedimiento es el mismo que para la Parte I, pero asegurándote de estar en la rama `implementacion`.

1. Verifica que estás en la rama `implementacion` (esquina inferior derecha).
2. Abre la ventana de commit con **Git → Commit** (o `Ctrl+K`).
3. Selecciona los ficheros modificados, escribe un mensaje descriptivo y pulsa **Commit**.
4. Envía a tu repositorio personal con **Git → Push** (o `Ctrl+Shift+K`). Verifica que el destino es `origin/implementacion` y pulsa **Push**.

### Entrega en PLATEA

Al igual que en la Parte I, es **obligatorio** entregar en la actividad correspondiente de PLATEA un documento PDF con el enlace a tu repositorio personal en `http://suleiman.ujaen.es:8011`, indicando que la solución de implementación se encuentra en la rama `implementacion`. Sin esta entrega en PLATEA, la práctica no se considerará entregada. La nomenclatura del fichero debe ser `ApellidoNombrePrac2Impl.pdf`.

---

## Marco de ejecución

La implementación debe utilizar monitores como único mecanismo de sincronización. El alumno elige entre `synchronized` con `wait`/`notify`/`notifyAll`, o bien `ReentrantLock` con objetos `Condition`. Ambas opciones son válidas; la elección debe justificarse en los comentarios del código.

No se permite el uso de `Semaphore`, `CountDownLatch`, `CyclicBarrier`, `Phaser`, ni ningún otro primitivo de sincronización de `java.util.concurrent` distinto de `ReentrantLock` y `Condition`. Sí se permite `CopyOnWriteArrayList` para la lista de eventos.

Para la ejecución de los hilos se debe utilizar un `ExecutorService` obtenido mediante alguna de las factorías de la clase `Executors`. No se deben crear hilos directamente mediante `new Thread()`.

---

## Código proporcionado

El proyecto incluye varios ficheros Java que el alumno no debe modificar (interfaces, constantes y datos). Los ficheros de implementación (esqueletos) sí deben ser completados por el alumno. A continuación se describe cada fichero proporcionado.

### `Constantes.java` — Constantes del escenario, enumerados de evento y utilidades

Esta interfaz (paquete `es.ujaen.ssccdd2026.gestorarchivos`) centraliza cuatro categorías de elementos: las constantes numéricas del escenario por defecto, los enumerados de evento para el registro de actividad, un generador de números aleatorios seguro para concurrencia y un generador de identificadores únicos de proceso. Su contenido está documentado mediante Javadoc. A continuación se resume cada categoría.

**Constantes del escenario por defecto.** Definen la configuración concreta que se utiliza como ejemplo en el enunciado y en los tests de escenario completo: número de secciones, vector de recursos totales, número de procesos, matrices de máximos, solicitudes por proceso y rangos de temporización. Los tests unitarios y de concurrencia pueden usar valores diferentes mediante los parámetros de las factorías. Tu código debe utilizar estas constantes en lugar de valores literales cuando corresponda al escenario por defecto. Por ejemplo, al configurar la simulación estándar, debes referirte a `TOTAL_RECURSOS` y no escribir `{10, 5, 7}` directamente.

**Enumerados de evento.** Dos enumerados (`EventoProceso` y `EventoGestor`) definen los formatos normalizados de los eventos que se registran durante la simulación. Cada constante del enumerado encapsula la cadena de formato con marcadores (`%d`, `%s`) y ofrece dos métodos: `registrar(Object... args)` que genera la cadena de evento completa sustituyendo los marcadores por los valores concretos, y `patron(...)` que devuelve un prefijo de búsqueda utilizable en los tests para filtrar eventos por tipo y, en el caso de los procesos, por identificador. Estos enumerados se describen en detalle en la sección de registro de eventos.

**Generador aleatorio.** El método estático `aleatorioEntre(int min, int max)` genera un entero aleatorio en el rango [min, max] (ambos inclusive) utilizando `ThreadLocalRandom`, seguro para concurrencia. Las decisiones aleatorias de la simulación (generación de solicitudes en modo no determinista, tiempos de trabajo) deben utilizar este método.

**Generador de identificadores de proceso.** El método estático `siguienteIdProceso()` genera un entero positivo único y no secuencial cada vez que se invoca, utilizando un `Set` concurrente para garantizar unicidad. Al no ser secuencial, los identificadores no pueden usarse como índices de arrays, forzando el uso de estructuras asociativas (`Map`) para gestionar los datos por proceso.

### `Peticion.java` — Record de peticiones

Este record inmutable (paquete `es.ujaen.ssccdd2026.gestorarchivos.datos`) encapsula las peticiones que los procesos depositan en el monitor y que el Gestor de Archivos recoge mediante `obtenerPeticion()`. Cada petición transporta el identificador del proceso, el tipo de petición (`TipoPeticion.REGISTRO` o `TipoPeticion.SOLICITUD_RECURSOS`) y un vector de datos cuya semántica depende del tipo. Proporciona métodos factoría semánticos (`Peticion.deRegistro(...)`, `Peticion.deSolicitud(...)`) y un método `datosComoTexto()` que facilita la construcción de eventos.

---

## Registro de eventos (lista de eventos)

La simulación **no utiliza la salida por consola**. Ningún componente debe escribir en `System.out` ni `System.err` durante su ejecución. En su lugar, toda la información que normalmente se imprimiría por pantalla se registra en una **lista de eventos** compartida y thread-safe (`CopyOnWriteArrayList<String>`). Esta lista se crea de forma independiente y se pasa como referencia al monitor, al Gestor y a los procesos.

Esta lista es el mecanismo principal de verificación de los tests. Cada evento sigue un formato normalizado que permite a los tests filtrar, contar y ordenar eventos de forma programática.

### Cómo registrar eventos

Los formatos de evento están definidos como enumerados dentro de `Constantes`: `EventoProceso` y `EventoGestor`. El alumno **no debe construir las cadenas de evento manualmente**. En su lugar, cada constante del enumerado ofrece el método `registrar(Object... args)`:

```java
// En el código del proceso: registrar una solicitud de recursos
eventos.add(
    EventoProceso.SOLICITUD.registrar(id, "{1,0,2}"));
// Resultado: "[PROCESO-0] SOLICITUD: solicitud={1,0,2}"

// En el código del gestor: registrar que se acepta un proceso
eventos.add(
    EventoGestor.PROCESO_REGISTRADO.registrar(idProceso, numRegistrados));
// Resultado: "[GESTOR] PROCESO_REGISTRADO: proceso=0, registrados=1"
```

Esta aproximación garantiza que el formato es correcto por construcción. Los tests utilizan los mismos enumerados para buscar eventos mediante el método `patron(...)`, de modo que tanto el código del alumno como los tests comparten la misma fuente de verdad para los formatos.

### Eventos del proceso (`EventoProceso`)

Cada proceso registra los siguientes eventos durante su ciclo de vida. El Javadoc de cada constante en `Constantes.java` detalla los parámetros que espera `registrar(...)`.

`REGISTRO` — El proceso solicita registrarse en el monitor con su vector de máximos. Parámetros: idProceso, representación textual del vector de máximos.

`ACEPTADO` — El Gestor acepta al proceso; puede continuar a la fase de trabajo. Parámetros: idProceso.

`RECHAZADO` — El Gestor rechaza al proceso porque su admisión haría inseguro el sistema. Parámetros: idProceso.

`SOLICITUD` — El proceso solicita accesos adicionales a secciones del archivo. Parámetros: idProceso, representación textual del vector de solicitud.

`BLOQUEADO` — El proceso queda bloqueado porque la concesión llevaría a un estado inseguro. Parámetros: idProceso.

`ACCESO_CONCEDIDO` — Se conceden los accesos solicitados. Parámetros: idProceso, representación textual del vector de asignación actual.

`LIBERACION` — El proceso libera accesos. Parámetros: idProceso, representación textual del vector de liberación.

`BAJA` — El proceso se da de baja del sistema. Parámetros: idProceso.

`FIN` — El proceso finaliza su ejecución (salida final con resumen). Parámetros: idProceso, solicitudesCompletadas, aceptado. Este evento debe registrarse siempre, tanto al terminar normalmente como al ser interrumpido.

### Eventos del Gestor de Archivos (`EventoGestor`)

`INICIO` — El Gestor inicia su ejecución. Parámetros: representación textual del vector de recursos totales.

`PROCESO_REGISTRADO` — Un proceso se registra con éxito. Parámetros: idProceso, numProcesosRegistrados.

`PROCESO_RECHAZADO` — Un proceso es rechazado en el control de admisión. Parámetros: idProceso.

`SOLICITUD_EVALUADA` — El Gestor evalúa una solicitud de recursos. Parámetros: idProceso, resultado (cadena `"CONCEDIDA"` o `"BLOQUEADA"`).

`ESTADO_SEGURO` — Se ha verificado que el estado es seguro y se ha obtenido la secuencia segura. Parámetros: representación textual de la secuencia (por ejemplo, `"{P1,P3,P0,P2,P4}"`). Este evento se registra cada vez que se ejecuta el algoritmo de seguridad con resultado positivo.

`RECURSOS_LIBERADOS` — Un proceso libera recursos. Parámetros: idProceso, representación textual del vector de disponibles tras la liberación.

`PROCESO_BAJA` — Un proceso se da de baja del sistema. Parámetros: idProceso, numProcesosRegistrados restantes.

`FIN` — El Gestor finaliza su ejecución (salida final con resumen). Parámetros: procesosAtendidos, solicitudesEvaluadas. Debe registrarse siempre, incluso al ser interrumpido.

### Uso en los tests

Los tests utilizan los mismos enumerados para verificar los eventos. El método `patron(...)` genera el prefijo de búsqueda adecuado:

```java
// Contar las solicitudes del proceso 0
long solicitudes = eventos.stream()
    .filter(e -> e.contains(EventoProceso.SOLICITUD.patron(0)))
    .count();

// Verificar que algún proceso fue rechazado
boolean hayRechazo = eventos.stream()
    .anyMatch(e -> e.contains(EventoProceso.RECHAZADO.name()));

// Contar cuántas veces se encontró una secuencia segura
long seguros = eventos.stream()
    .filter(e -> e.contains(EventoGestor.ESTADO_SEGURO.patron()))
    .count();

// Verificar que el gestor registró su evento de inicio
boolean gestorInicio = eventos.stream()
    .anyMatch(e -> e.contains(EventoGestor.INICIO.patron()));
```

Al compartir los enumerados entre la implementación y los tests, se elimina cualquier posibilidad de error por discrepancia en los formatos: si el alumno usa `registrar(...)`, el formato producido será exactamente el que los tests esperan encontrar mediante `patron(...)`.

---

## Interfaces y clases de implementación

Para que los tests automáticos puedan verificar tu implementación, tus clases deben implementar las interfaces que se proporcionan en el paquete `es.ujaen.ssccdd2026.gestorarchivos.datos`. Estas interfaces definen los métodos que los tests invocarán. Puedes añadir cuantos métodos y atributos adicionales necesites en tus clases, pero los definidos en las interfaces son obligatorios y sus firmas no pueden modificarse.

**Métodos factoría.** Cada interfaz incluye uno o varios métodos `static crear(...)` que definen el contrato de construcción del componente correspondiente. Los tests utilizan estos métodos factoría para crear las instancias. Las factorías ya referencian las clases de implementación proporcionadas (`MonitorRecursos`, `TareaGestorArchivos`, `TareaProceso`), por lo que el alumno solo debe completar dichas clases.

**Sin proceso orquestador.** A diferencia de la práctica de semáforos, esta práctica no incluye una interfaz `SistemaSimulacion`. Los propios tests asumen el rol de orquestador: crean el monitor, el Gestor y los procesos, los lanzan en un `ExecutorService`, esperan a que terminen y verifican el resultado. Esta decisión facilita el diseño de tests precisos y reproducibles.

A continuación se describe el propósito de cada interfaz y su clase de implementación correspondiente. Los detalles completos de cada método (parámetros, valores de retorno, comportamiento esperado) se encuentran documentados en los propios ficheros Java mediante Javadoc.

### `InterfaceMonitorRecursos.java` — La interfaz del monitor de control de recursos

Esta interfaz (paquete `datos`) define el contrato del monitor que encapsula las estructuras de datos compartidas del sistema (las matrices del algoritmo del banquero) y proporciona la sincronización entre los procesos y el Gestor de Archivos. Es un **objeto pasivo** (no extiende `Runnable`): los hilos-proceso y el hilo-gestor invocan directamente sus métodos sincronizados. El monitor proporciona la infraestructura de sincronización necesaria (exclusión mutua y variables de condición) pero **no toma decisiones** sobre admisión ni seguridad, ni ejecuta el algoritmo del banquero: todas esas evaluaciones son responsabilidad exclusiva del Gestor de Archivos. El monitor tampoco gestiona la lista de eventos, que se pasa directamente a cada componente como referencia independiente.

La clase de implementación es `MonitorRecursos` (paquete `monitor`).

Los métodos de la interfaz se organizan en tres grupos: los **métodos invocados por los procesos-cliente**, los **métodos invocados por el Gestor de Archivos**, y los **métodos de inspección** que los tests utilizan para verificar invariantes y estado.

**Métodos invocados por los procesos-cliente:**

`registrar(int proceso, int[] maximos)` — Deposita una solicitud de registro declarando el vector de máximos. El proceso queda a la espera dentro del monitor de que el Gestor de Archivos resuelva la admisión a través de `resolverPeticion`. Devuelve `true` si el Gestor acepta al proceso, `false` si lo rechaza.

`solicitarRecursos(int proceso, int[] solicitud) throws InterruptedException` — Deposita una solicitud de accesos adicionales a las secciones indicadas. El proceso queda a la espera dentro del monitor de que el Gestor evalúe la solicitud. Si la concesión llevaría a un estado inseguro, el proceso permanece bloqueado en una variable de condición del monitor hasta que una liberación de recursos por parte de otro proceso cambie el estado del sistema y el Gestor determine que la concesión es segura. Lanza `IllegalArgumentException` si la solicitud excede la necesidad declarada. Lanza `InterruptedException` si el hilo es interrumpido durante la espera.

`liberarRecursos(int proceso, int[] liberacion)` — Libera los accesos indicados, actualiza las matrices (`Asignacion`, `Necesidad`, `Disponible`) y señaliza a los procesos que puedan estar bloqueados esperando recursos.

`darDeBaja(int proceso)` — Libera todos los recursos que el proceso tenga asignados, lo elimina del registro (limpia sus filas en `Max`, `Asignacion` y `Necesidad`), y señaliza a procesos bloqueados. Este método se invoca al finalizar la ejecución del proceso, tanto en terminación normal como tras una interrupción.

**Métodos invocados por el Gestor de Archivos:**

`obtenerPeticion()` — Recoge la siguiente petición pendiente depositada por un proceso-cliente (ya sea de registro o de solicitud de recursos). Si no hay peticiones, el Gestor queda bloqueado en una variable de condición del monitor hasta que un proceso deposite una. La petición devuelta debe contener toda la información necesaria para que el Gestor pueda evaluarla (identificador del proceso, tipo de petición, datos asociados). Al retornar, el monitor queda libre para que otros procesos puedan depositar nuevas peticiones o realizar liberaciones.

`resolverPeticion(int proceso, Constantes.Resolucion resolucion)` — Comunica al proceso la decisión del Gestor. Si la resolución implica concesión de recursos o aceptación de registro, actualiza las estructuras internas del monitor (matrices del banquero). En todos los casos, desbloquea al proceso que estaba a la espera de respuesta.

**Métodos de inspección (para tests):**

`int[] getDisponible()` — Devuelve una copia del vector de recursos disponibles.

`int[] getAsignacion(int proceso)` — Devuelve una copia del vector de asignación del proceso indicado.

`int[] getNecesidad(int proceso)` — Devuelve una copia del vector de necesidad del proceso indicado.

`int[] getAsignacionTotal()` — Devuelve la suma de todas las filas de la matriz de asignación.

`int getNumProcesosRegistrados()` — Devuelve el número de procesos actualmente registrados en el sistema.

Los métodos de inspección devuelven **copias defensivas** (no referencias internas) para evitar que los tests alteren el estado del monitor. Los métodos que acceden al estado del monitor deben estar sincronizados con el mismo mecanismo que protege las operaciones, para garantizar una vista consistente.

La interfaz proporciona un método factoría:

- `InterfaceMonitorRecursos.crear(int[] totalRecursos)` — Crea un monitor vacío (sin procesos registrados) con el vector de recursos totales indicado. El vector `Disponible` se inicializa con los mismos valores que `totalRecursos`. Los tests de escenario completo usarán `Constantes.TOTAL_RECURSOS`; los tests unitarios podrán usar vectores diferentes.

El constructor debe lanzar `IllegalArgumentException` si recibe un vector nulo, vacío o con componentes negativos.

### `GestorArchivos.java` — La interfaz del Gestor de Archivos

Esta interfaz (paquete `datos`) define el contrato del Gestor de Archivos, que simula el comportamiento del sistema operativo en la gestión de recursos. Extiende `Runnable`: su lógica se implementa en el método `run()`, que ejecuta un bucle de procesamiento de peticiones de los procesos a través del monitor.

El Gestor es el componente que **toma las decisiones** de admisión y asignación. Opera como un servidor: recoge las peticiones que los procesos depositan en el monitor (mediante `obtenerPeticion`), evalúa la seguridad del estado resultante ejecutando el algoritmo del banquero, y comunica la resolución al proceso a través del monitor (mediante `resolverPeticion`). Todas las evaluaciones del algoritmo del banquero son responsabilidad exclusiva del Gestor; el monitor se limita a proporcionar la infraestructura de sincronización.

La clase de implementación es `TareaGestorArchivos` (paquete `tareas`).

Los métodos de la interfaz permiten a los tests consultar los contadores de actividad del Gestor, el estado del algoritmo del banquero y la lista de eventos compartida.

`int getProcesosAtendidos()` — Devuelve el número total de procesos que el Gestor procesó en el control de admisión (tanto aceptados como rechazados).

`int getSolicitudesEvaluadas()` — Devuelve el número total de solicitudes de recursos que el Gestor evaluó.

`boolean esEstadoSeguro()` — Indica si el estado actual del sistema es seguro (existe al menos una secuencia de finalización). El Gestor es el responsable de ejecutar el algoritmo de comprobación de seguridad de Dijkstra, por lo que este método reside en su interfaz.

`List<Integer> getSecuenciaSegura()` — Devuelve la secuencia segura actual (lista de identificadores de procesos en orden de finalización segura), o una lista vacía si el estado no es seguro. Al igual que `esEstadoSeguro()`, este método forma parte del Gestor porque la ejecución del algoritmo del banquero es responsabilidad suya.

`List<String> getEventos()` — Devuelve la referencia a la lista de eventos compartida.

La interfaz proporciona un método factoría:

- `GestorArchivos.crear(InterfaceMonitorRecursos monitor, CopyOnWriteArrayList<String> eventos)` — Crea un Gestor de Archivos vinculado al monitor indicado. El constructor debe lanzar `IllegalArgumentException` si algún parámetro es nulo.

El Gestor debe poder finalizarse limpiamente mediante interrupción del hilo, registrando su evento `FIN` con el resumen de su actividad.

### `Proceso.java` — La interfaz del proceso

Esta interfaz (paquete `datos`) define el contrato de un proceso de la simulación. Extiende `Runnable`: la lógica del ciclo de vida completo (registro, solicitudes, liberaciones, baja) se implementa en el método `run()`.

La clase de implementación es `TareaProceso` (paquete `tareas`).

Los métodos de la interfaz permiten a los tests consultar la configuración del proceso, su progreso y su estado final.

`int getId()` — Identificador único del proceso (entero no negativo).

`int[] getMaximos()` — Copia del vector de máximos declarado en la creación.

`int getNumSolicitudes()` — Número total de solicitudes que el proceso debe realizar.

`int getSolicitudesCompletadas()` — Número de solicitudes completadas hasta el momento. Al finalizar un proceso aceptado, debe coincidir con `getNumSolicitudes()`.

`boolean isAceptado()` — `true` si el Gestor aceptó el registro del proceso; `false` si fue rechazado. Solo es significativo tras la fase de inicio.

`boolean haEjecutado()` — `true` si el método `run()` se ejecutó al menos parcialmente. Un proceso cancelado antes de arrancar devuelve `false`. Para que funcione correctamente, `run()` debe marcar el proceso como ejecutado al inicio de su ejecución (antes de cualquier otra operación), y el campo debe ser `volatile` para garantizar la visibilidad entre hilos.

`List<String> getEventos()` — Referencia a la lista de eventos compartida.

La interfaz proporciona dos métodos factoría que definen las firmas de los constructores de la clase de implementación:

- `Proceso.crear(int id, InterfaceMonitorRecursos monitor, int[] maximos, int numSolicitudes, CopyOnWriteArrayList<String> eventos, double factorTiempo)` — Crea un proceso con solicitudes generadas aleatoriamente durante la fase de trabajo. En cada ciclo, el proceso genera un vector de solicitud donde cada componente es un valor aleatorio en el rango válido (sin exceder la necesidad restante), y un vector de liberación coherente con la asignación actual.

- `Proceso.crear(int id, InterfaceMonitorRecursos monitor, int[] maximos, int numSolicitudes, int[][] secuenciaSolicitudes, int[][] secuenciaLiberaciones, CopyOnWriteArrayList<String> eventos, double factorTiempo)` — Crea un proceso con secuencias deterministas de solicitudes y liberaciones. Cada fila de `secuenciaSolicitudes[k]` es el vector de solicitud para el ciclo k-ésimo; cada fila de `secuenciaLiberaciones[k]` es el vector de liberación correspondiente. Ambos arrays deben tener longitud igual a `numSolicitudes`, y cada vector debe tener longitud igual al número de secciones (determinado por `maximos.length`). Permite tests 100 % deterministas sobre el comportamiento del algoritmo.

Todos los constructores deben lanzar `IllegalArgumentException` si reciben parámetros inválidos: identificador negativo, referencias nulas, factor de tiempo no positivo, vector de máximos con componentes negativos, número de solicitudes menor o igual a cero, secuencias con longitud incorrecta o con valores que exceden los máximos declarados, o vectores de liberación con componentes negativos.

### Factor de escala temporal

Los tests necesitan ejecutar la simulación en pocos segundos. Para ello, tu implementación debe aceptar un **factor de escala temporal** que multiplica todos los tiempos de `sleep` de la simulación. Con factor 1.0, un `sleep` de 3 segundos se ejecuta tal cual. Con factor 0.01, ese mismo `sleep` se reduce a 30 milisegundos. Los tests utilizarán factores pequeños; la versión con factor 1.0 corresponde al comportamiento real descrito en el enunciado. Los procesos deben respetar este factor en su tiempo de trabajo entre solicitud y liberación.

### Uso desde los tests

El patrón de creación desde un test típico sería el siguiente. Obsérvese que **no existe proceso orquestador**: el test asume directamente ese rol.

```java
// Preparación
var eventos = new CopyOnWriteArrayList<String>();
int[] total = {10, 5, 7};

// Crear el monitor de recursos (objeto pasivo compartido)
InterfaceMonitorRecursos monitor = InterfaceMonitorRecursos.crear(total);

// Crear el Gestor de Archivos (hilo activo)
GestorArchivos gestor = GestorArchivos.crear(monitor, eventos);

// Crear procesos
Proceso p0 = Proceso.crear(0, monitor, new int[]{7,5,3}, 3, eventos, 0.01);
Proceso p1 = Proceso.crear(1, monitor, new int[]{3,2,2}, 2, eventos, 0.01);

// Lanzar todos los hilos
ExecutorService executor = Executors.newFixedThreadPool(3);
executor.submit(gestor);
executor.submit(p0);
executor.submit(p1);

// Esperar a que los procesos terminen (con timeout)
executor.shutdown();
assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));

// Verificar invariante de conservación
assertArrayEquals(total, monitor.getDisponible(),
    "Todos los recursos deben estar libres al finalizar");
assertEquals(0, monitor.getNumProcesosRegistrados(),
    "No debe quedar ningún proceso registrado");

// Verificar eventos
assertTrue(eventos.stream()
    .anyMatch(e -> e.contains(EventoGestor.INICIO.patron())));
```

Y para un test determinista (sin aleatoriedad en las solicitudes):

```java
var eventos = new CopyOnWriteArrayList<String>();
int[] total = {10, 5, 7};
InterfaceMonitorRecursos monitor = InterfaceMonitorRecursos.crear(total);
GestorArchivos gestor = GestorArchivos.crear(monitor, eventos);

// Secuencia determinista: 2 solicitudes, cada una con su vector
int[][] solicitudes  = {{1, 0, 2}, {2, 1, 0}};
int[][] liberaciones = {{1, 0, 1}, {2, 1, 1}};

Proceso p0 = Proceso.crear(0, monitor, new int[]{7,5,3}, 2,
    solicitudes, liberaciones, eventos, 0.01);

ExecutorService executor = Executors.newFixedThreadPool(2);
executor.submit(gestor);
executor.submit(p0);
executor.shutdown();
assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));

// Verificar que completó las 2 solicitudes
assertEquals(2, p0.getSolicitudesCompletadas());
assertTrue(p0.isAceptado());
```

---

## Evaluación de la implementación

La calificación de esta parte combina una evaluación automática mediante tests JUnit (80 % de la nota) y una evaluación manual del estilo de programación (20 % de la nota).

### Evaluación automática mediante tests (80 %)

Los tests se organizan en cuatro bloques progresivos. Los tests no se proporcionan al alumno, pero a continuación se describe en detalle **qué se prueba en cada bloque** para que puedas orientar tu desarrollo y escribir tus propios tests de verificación. La puntuación se otorga por bloques completos: un bloque solo puntúa si todos sus tests pasan.

#### Bloque 1 — Construcción y validación (15 %)

Este bloque verifica que los componentes se construyen correctamente y que validan sus parámetros de entrada. Los tests de este bloque son deterministas y se ejecutan una sola vez.

Qué se prueba:

- Que `InterfaceMonitorRecursos.crear` lanza `IllegalArgumentException` cuando recibe un vector de recursos nulo, vacío o con componentes negativos. Que un monitor recién creado tiene `getDisponible()` igual al vector de recursos proporcionado, `getAsignacionTotal()` todo a ceros y `getNumProcesosRegistrados()` a cero.
- Que `GestorArchivos.crear` rechaza parámetros nulos. Que un Gestor recién creado tiene `getProcesosAtendidos()` y `getSolicitudesEvaluadas()` a cero, y `esEstadoSeguro()` a `true` (un sistema sin procesos es trivialmente seguro).
- Que `Proceso.crear` rechaza identificadores negativos, referencias nulas, factor de tiempo no positivo, máximos con componentes negativos, número de solicitudes no positivo, secuencias con longitud incorrecta, y secuencias con valores que exceden los máximos. Que un proceso recién creado tiene `haEjecutado()` a `false`, `getSolicitudesCompletadas()` a cero, `isAceptado()` a `false`, y `getMaximos()` y `getNumSolicitudes()` coherentes con los parámetros de creación.

#### Bloque 2 — Comportamiento individual y del monitor aislado (25 %)

Este bloque verifica que cada componente funciona correctamente de forma aislada o en escenarios controlados con uno o dos procesos. Los tests se repiten varias veces para aumentar la confianza.

Qué se prueba para el monitor:

- Que un proceso cuyo vector de máximos excede el vector total es rechazado por `registrar()`. Que un proceso con máximos válidos es aceptado.
- Que `solicitarRecursos` con una solicitud que lleva a estado seguro retorna inmediatamente y que las matrices se actualizan correctamente: `getAsignacion(proceso)` refleja los recursos asignados, `getNecesidad(proceso)` se reduce, `getDisponible()` se decrementa.
- Que `solicitarRecursos` con una solicitud que llevaría a estado inseguro bloquea al proceso. Que tras una liberación por parte de otro proceso, el proceso bloqueado se despierta y obtiene sus recursos.
- Que la invariante de conservación (`Disponible[j] + Σ Asignacion[i][j] = Total[j]`) se mantiene tras cada operación (registro, solicitud, liberación, baja).
- Que `darDeBaja` libera todos los recursos del proceso, lo elimina del registro y decrementa `getNumProcesosRegistrados()`.
- Que solicitudes inválidas (que exceden la necesidad declarada) lanzan `IllegalArgumentException`.

Qué se prueba para el proceso:

- Que al ejecutarse en un escenario controlado (con un Gestor activo y un monitor correctamente configurado), un proceso aceptado genera los eventos de ciclo de vida en el orden correcto: `REGISTRO → ACEPTADO → (SOLICITUD → (BLOQUEADO)? → ACCESO_CONCEDIDO → LIBERACION)* → BAJA → FIN`.
- Que un proceso rechazado genera: `REGISTRO → RECHAZADO → FIN`.
- Que `getSolicitudesCompletadas()` coincide con `getNumSolicitudes()` al terminar un proceso aceptado.
- Que `isAceptado()` refleja correctamente el resultado de la admisión.

Qué se prueba para el Gestor:

- Que registra su evento `INICIO` al arrancar.
- Que `getProcesosAtendidos()` coincide con el número de eventos `PROCESO_REGISTRADO` + `PROCESO_RECHAZADO`.
- Que `getSolicitudesEvaluadas()` coincide con el número de eventos `SOLICITUD_EVALUADA`.
- Que genera eventos `ESTADO_SEGURO` con la secuencia segura tras cada evaluación de seguridad exitosa.
- Que `getSecuenciaSegura()` devuelve una lista no vacía con los identificadores de los procesos registrados cuando el estado es seguro, y una lista vacía cuando no lo es.

Qué se prueba para ambos (proceso y Gestor):

- Que al interrumpir el hilo durante la ejecución, el componente registra su evento `FIN` con el resumen de su actividad y termina de forma ordenada sin lanzar excepciones no capturadas.
- Que tras la interrupción de un proceso, la invariante de conservación se mantiene: los recursos que el proceso tenía asignados se liberan correctamente.

#### Bloque 3 — Concurrencia real (35 %)

Este bloque es el más importante. Verifica el comportamiento del sistema con los 5 procesos del escenario por defecto ejecutándose simultáneamente junto con el Gestor. Todos los tests se repiten múltiples veces con `@RepeatedTest` para maximizar la probabilidad de detectar condiciones de carrera.

Qué se prueba:

- **Invariante de conservación.** En todo momento, `Disponible[j] + Σ Asignacion[i][j] = Total[j]` para toda sección j. Al finalizar, `getDisponible()` devuelve el vector de recursos totales (todos los recursos liberados).
- **Ausencia de estado inseguro.** Tras cada `solicitarRecursos` exitoso, `esEstadoSeguro()` del Gestor devuelve `true` y `getSecuenciaSegura()` devuelve una lista no vacía.
- **Vivacidad.** Todos los procesos aceptados completan sus solicitudes dentro del timeout establecido por `@Timeout`. Ningún proceso aceptado queda bloqueado indefinidamente.
- **Control de admisión correcto.** Si se intentan registrar procesos cuya incorporación conjunta excedería la capacidad del sistema, al menos uno es rechazado. Los procesos rechazados registran el evento `RECHAZADO` y `isAceptado()` devuelve `false`.
- **Coherencia de eventos.** Cada proceso aceptado presenta la secuencia: `REGISTRO → ACEPTADO → (SOLICITUD → (BLOQUEADO)? → ACCESO_CONCEDIDO → LIBERACION)* → BAJA → FIN`. Cada proceso rechazado presenta: `REGISTRO → RECHAZADO → FIN`. El número de eventos `ACCESO_CONCEDIDO` por proceso coincide con `getSolicitudesCompletadas()`.
- **Coherencia de contadores con eventos.** `getProcesosAtendidos()` del Gestor coincide con los eventos de admisión. `getSolicitudesEvaluadas()` coincide con los eventos de evaluación.
- **Limpieza final.** Al finalizar, `getNumProcesosRegistrados()` es cero. `getDisponible()` iguala a `totalRecursos`.

#### Bloque 4 — Escenarios de estrés y casos límite (25 %)

Este bloque verifica la robustez del sistema con configuraciones variadas, distintas al escenario por defecto. Todos los tests se repiten.

Qué se prueba:

- **Sistema trivial.** Un único recurso (1 sección con capacidad 1) y un único proceso con máximo 1 y una solicitud: debe funcionar sin bloqueos.
- **Recursos justos.** Configuración donde admitir todos los procesos deja el sistema exactamente en el límite del estado seguro: todos deben ser aceptados y completar sus solicitudes.
- **Saturación progresiva.** Se van registrando procesos hasta que el control de admisión comience a rechazar: el rechazo debe producirse antes de que el sistema entre en estado inseguro.
- **Interrupción segura.** Al interrumpir un proceso bloqueado en `solicitarRecursos`, el proceso registra su evento `FIN`, libera todos los recursos asignados y la invariante de conservación se mantiene. No se producen excepciones no capturadas.
- **Interrupción del Gestor.** Al interrumpir el Gestor, registra su evento `FIN` con el resumen de actividad.
- **Determinismo con secuencias fijas.** Tests con secuencias deterministas de solicitudes y liberaciones donde el resultado esperado es completamente predecible: se verifican los vectores de asignación, necesidad y disponibles tras cada operación.
- **Ausencia de excepciones no capturadas** en ningún hilo durante la ejecución ni durante la finalización.
- **Todas las propiedades de los bloques 2 y 3** se mantienen con configuraciones distintas al escenario por defecto.

### Evaluación de estilo de programación (20 %)

Además de la evaluación automática, la implementación será revisada atendiendo al estilo y la calidad del código. Esta evaluación puede restar hasta un 20 % de la calificación de la implementación. Los aspectos que se evalúan son los siguientes.

**Nomenclatura y legibilidad.** Los nombres de clases, métodos y variables deben ser descriptivos y seguir las convenciones de Java (camelCase para métodos y variables, PascalCase para clases). El código debe utilizar las constantes simbólicas de `Constantes.java` en lugar de números literales y los enumerados de evento en lugar de construir cadenas manualmente. Los comentarios se reservan para explicar decisiones no obvias, especialmente las relacionadas con la sincronización.

**Estructura y organización.** El código debe estar organizado en métodos con responsabilidad clara. Los métodos excesivamente largos que mezclan lógica de negocio con sincronización se penalizarán. Se valora la separación entre las fases del ciclo de vida (inicio, trabajo, finalización) en métodos independientes, reflejando la estructura del diseño.

**Uso correcto del mecanismo de monitor.** Más allá de que los tests pasen, se valora que el uso del monitor sea limpio y correcto en su forma. Esto incluye que la exclusión mutua se mantenga correctamente en todos los métodos que acceden al estado compartido, que las variables de condición se utilicen según su semántica (el hilo espera solo cuando la condición no se cumple, y reevalúa al despertar), que los `wait` estén en bucles `while` y no en `if`, que las señalizaciones se realicen en los puntos correctos, y que no haya mecanismos de sincronización redundantes.

**Gestión de excepciones e interrupciones.** El manejo de `InterruptedException` debe ser correcto: restaurando el estado de interrupción del hilo cuando sea necesario en lugar de silenciar la excepción. Los recursos del monitor deben liberarse adecuadamente en situaciones excepcionales. Si se utiliza `ReentrantLock`, las operaciones `lock()`/`unlock()` deben estar protegidas con bloques `try/finally`.

**Ausencia de malas prácticas.** Se penalizará el uso de espera activa (bucles que consumen CPU comprobando una condición repetidamente), el uso de `Thread.sleep` como mecanismo de sincronización (en lugar de variables de condición), la creación de hilos fuera del `ExecutorService`, y la presencia de código muerto o sin utilizar.

---

## Recomendación

Los tests JUnit que se utilizarán para la evaluación no se proporcionan. Se recomienda escribir tus propios tests para verificar tu implementación antes de la entrega, utilizando como guía las propiedades descritas en cada bloque. En particular, conviene verificar que:

- Registras todos los eventos utilizando los enumerados proporcionados (`EventoProceso.SOLICITUD.registrar(...)`, `EventoGestor.ESTADO_SEGURO.registrar(...)`, etc.) y no construyendo cadenas manualmente.
- La invariante de conservación (`Disponible + AsignacionTotal = Total`) se mantiene tras cada operación, incluyendo interrupciones.
- El control de admisión rechaza correctamente procesos cuya incorporación haría inseguro el sistema.
- `getSecuenciaSegura()` devuelve la secuencia correcta y el evento `ESTADO_SEGURO` se registra con ella.
- Todos los procesos aceptados completan sus solicitudes y se dan de baja correctamente.
- La interrupción de cualquier proceso produce una finalización limpia: evento `FIN`, liberación de recursos, invariante preservada.
- Al finalizar, todos los recursos quedan liberados, `getNumProcesosRegistrados()` es cero y `getDisponible()` iguala al vector total.

Para buscar eventos en tus propios tests, utiliza los métodos `patron(...)` de los enumerados, que son los mismos que usarán los tests de evaluación.

---

## Entrega

La implementación se entregará subiendo el código a la rama `implementacion` de tu repositorio personal en `http://suleiman.ujaen.es:8011` y realizando la entrega obligatoria en PLATEA con el enlace al repositorio, tal como se describe al inicio de este documento. El código se someterá a detección de copias, y un porcentaje de coincidencia superior al 10 % tendrá como consecuencia la no evaluación de la práctica.
