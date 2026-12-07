# Parte II — Implementación

## Instrucciones de trabajo

### Rama de trabajo

Todo el trabajo de esta entrega se realiza en la rama `implementacion` del repositorio. Antes de empezar, debes cambiar a esta rama desde IntelliJ.

**Cambiar de rama en IntelliJ.** En la esquina inferior derecha de la ventana de IntelliJ, haz clic sobre el nombre de la rama activa. En el desplegable, busca `implementacion` bajo **Local Branches** o bajo **Remote Branches → origin/implementacion**. Haz clic sobre ella y selecciona **Checkout**. A partir de ese momento, todos los cambios que hagas se registrarán en la rama `implementacion`.

**Punto de partida.** En esta rama encontrarás el código base del proyecto, que incluye las constantes simbólicas, enumerados y formatos de evento (`Constantes.java`), la clase `Peticion`, el contenedor de variables compartidas `DatosCompartidos`, y las interfaces que debes implementar (`Proceso.java`, `GestorMemoria.java`, `SistemaSimulacion.java`). Tu trabajo consiste en crear las clases que implementen las interfaces, crear una o varias clases contenedoras para los semáforos necesarios, y completar la lógica de sincronización y ejecución de cada proceso.

**Diseño de referencia.** Tras la fecha de entrega de la Parte I, el profesor proporcionará un diseño de referencia completo que incluye los semáforos necesarios y el pseudocódigo de la solución. Este diseño te guiará en la implementación: los semáforos definidos en él son los que debes declarar e inicializar en tu clase contenedora de semáforos, y el pseudocódigo te indica la lógica que deben seguir tus clases.

### Cómo subir tu trabajo al repositorio

El procedimiento es el mismo que para la Parte I, pero asegurándote de estar en la rama `implementacion`.

1. Verifica que estás en la rama `implementacion` (esquina inferior derecha).
2. Abre la ventana de commit con **Git → Commit** (o `Ctrl+K`).
3. Selecciona los ficheros modificados, escribe un mensaje descriptivo y pulsa **Commit**.
4. Envía a tu repositorio personal con **Git → Push** (o `Ctrl+Shift+K`). Verifica que el destino es `origin/implementacion` y pulsa **Push**.

### Entrega en PLATEA

Al igual que en la Parte I, es **obligatorio** entregar en la actividad correspondiente de PLATEA un documento PDF con el enlace a tu repositorio personal en `http://suleiman.ujaen.es:8011`, indicando que la solución de implementación se encuentra en la rama `implementacion`. Sin esta entrega en PLATEA, la práctica no se considerará entregada. La nomenclatura del fichero debe ser `ApellidoNombrePrac1Impl.pdf`.

---

## Marco de ejecución

La implementación debe utilizar la clase `Semaphore` de `java.util.concurrent` como único mecanismo de sincronización. No se permite el uso de `synchronized`, `Lock`, `ReentrantLock`, `CountDownLatch`, `CyclicBarrier`, ni ningún otro mecanismo de sincronización.

Para la ejecución de los hilos se debe utilizar un `ExecutorService` obtenido mediante alguna de las factorías de la clase `Executors`. No se deben crear hilos directamente mediante `new Thread()`.

---

## Código proporcionado

El proyecto incluye varios ficheros Java que el alumno no debe modificar. Estos ficheros proporcionan las constantes del problema, los tipos enumerados, la clase de peticiones, las variables compartidas y las interfaces obligatorias. A continuación se describe cada grupo.

### `Constantes.java` — Constantes, enumerados, formatos de evento y generador aleatorio

Esta interfaz centraliza todos los elementos compartidos del problema que no son variables de estado: las constantes numéricas, los tipos enumerados del dominio, los formatos normalizados de los eventos, y un generador de números aleatorios seguro para concurrencia. Tu código debe utilizar estas definiciones en lugar de valores literales. Por ejemplo, al comprobar si un proceso ha alcanzado el máximo de marcos, debes comparar con `MAX_MARCOS_POR_PROCESO` y no con el número 4; al registrar un fallo de página, debes usar `EventoProceso.FALLO_PAGINA.registrar(...)` y no construir la cadena manualmente.

**Constantes numéricas.** Cubren cuatro ámbitos: la configuración de marcos de memoria (`TOTAL_MARCOS_FISICOS`, `MARCOS_INICIALES`, `MAX_MARCOS_POR_PROCESO`, `MIN_MARCOS_LOGICOS`, `MAX_MARCOS_LOGICOS`), los ciclos de ejecución de los procesos (`MIN_CICLOS_EJECUCION`, `MAX_CICLOS_EJECUCION`, `MIN_TIEMPO_CICLO_SEG`, `MAX_TIEMPO_CICLO_SEG`), la creación de procesos y duración de la simulación (`MIN_TIEMPO_CREACION_SEG`, `MAX_TIEMPO_CREACION_SEG`, `DURACION_SIMULACION_SEG`), y la capacidad del buffer de peticiones (`CAPACIDAD_BUFFER`).

**Enumerados del dominio.** `Constantes.EstadoEjecucion` distingue los dos tipos de petición que un proceso puede enviar al gestor de memoria: `INICIO` y `EJECUCION`. Se utiliza como atributo de la clase `Peticion`. `Constantes.MotivoFallo` identifica la causa por la que el gestor no pudo asignar un marco físico adicional: `SIN_DISPONIBLES` y `MAXIMO_ALCANZADO`.

**Enumerados de evento.** Tres enumerados (`EventoProceso`, `EventoGestor`, `EventoSistema`) definen los formatos normalizados de todos los eventos que se registran durante la simulación. Cada constante del enumerado encapsula la cadena de formato con marcadores (`%d`, `%s`) y ofrece dos métodos: `registrar(Object... args)` que genera la cadena de evento completa sustituyendo los marcadores por los valores concretos, y `patron(...)` que devuelve un prefijo de búsqueda utilizable en los tests para filtrar eventos por tipo y, en el caso de los procesos, por identificador. Estos enumerados se describen en detalle en la sección de registro de eventos.

**Generador aleatorio.** El método estático `aleatorioEntre(int min, int max)` genera un entero aleatorio en el rango [min, max] (ambos inclusive) utilizando `ThreadLocalRandom`, seguro para concurrencia. Todas las decisiones aleatorias de la simulación deben utilizar este método combinado con las constantes correspondientes. Por ejemplo: `aleatorioEntre(MIN_MARCOS_LOGICOS, MAX_MARCOS_LOGICOS)` para determinar cuántos marcos lógicos necesita un proceso al crearse.

### `Peticion.java` y `DatosCompartidos.java`

La clase `Peticion` se proporciona completa e inmutable. Representa una solicitud de un proceso al gestor, conteniendo el identificador del proceso y el tipo de petición (`Constantes.EstadoEjecucion`). El constructor valida los parámetros y lanza `IllegalArgumentException` si recibe valores inválidos.

La clase `DatosCompartidos` es un contenedor puro de las variables del problema que son accedidas por más de un hilo. Solo expone métodos `get` y `set`: las variables de tipo primitivo (`marcosDisponibles`, `respuestaPeticion[]`, `marcosPorProceso[]`) tienen parejas get/set, mientras que las variables de tipo clase (el buffer de peticiones) se exponen únicamente mediante `get`, que devuelve la referencia directa a la estructura (`getBufferPeticiones()`). Es responsabilidad del alumno manipular correctamente cada estructura y proteger cada acceso con los semáforos adecuados. Su constructor recibe el número máximo de procesos para dimensionar los arrays. Ningún método incluye sincronización.

La **lista de eventos** no forma parte de `DatosCompartidos`. Al ser una `CopyOnWriteArrayList<String>`, ya es thread-safe por diseño de la biblioteca estándar y no necesita protección con semáforos. La lista se crea de forma independiente y se pasa como referencia a los procesos que la necesitan; cada proceso la expone a través del método `getEventos()` de su interfaz.

El alumno debe **crear clases contenedoras propias** para agrupar los semáforos que necesite, siguiendo el mismo patrón de diseño que `DatosCompartidos`: atributos privados con métodos `get` para acceder a ellos. El Javadoc de `DatosCompartidos` incluye un ejemplo de cómo estructurar dicha clase.

Ambas clases se encuentran en el paquete `es.ujaen.ssccdd2026.semaforos.datos`.

---

## Registro de eventos (lista de eventos)

La simulación **no utiliza la salida por consola**. Ningún proceso debe escribir en `System.out` ni `System.err` durante su ejecución. En su lugar, toda la información que normalmente se imprimiría por pantalla se registra en una **lista de eventos** compartida y thread-safe (`CopyOnWriteArrayList<String>`). Esta lista se crea de forma independiente a `DatosCompartidos` (que solo contiene las variables que necesitan protección con semáforos) y se pasa como referencia a todos los procesos de la simulación.

Esta lista es el mecanismo principal de verificación de los tests. Cada evento sigue un formato normalizado que permite a los tests filtrar, contar y ordenar eventos de forma programática. Esto incluye tanto los eventos intermedios de la ejecución (inicio de ciclo, fallo de página, asignación de marcos) como las **salidas finales** que cada proceso produce al terminar. Todo se registra como eventos en la lista, no en la consola.

### Cómo registrar eventos

Los formatos de evento están definidos como enumerados dentro de `Constantes`: `EventoProceso`, `EventoGestor` y `EventoSistema`. El alumno **no debe construir las cadenas de evento manualmente**. En su lugar, cada constante del enumerado ofrece el método `registrar(Object... args)` que genera la cadena completa sustituyendo los marcadores por los valores concretos:

```java
// En el código del proceso: registrar un fallo de página
datos.registrarEvento(
    EventoProceso.FALLO_PAGINA.registrar(id, marcoLogico)
);
// Resultado: "[PROCESO-3] FALLO_PAGINA: marco_logico=5"

// En el código del gestor: registrar una petición recibida
datos.registrarEvento(
    EventoGestor.PETICION_RECIBIDA.registrar(idProceso, peticion.getTipo())
);
// Resultado: "[GESTOR] PETICION_RECIBIDA: proceso=3, tipo=EJECUCION"

// En el código del proceso sistema: registrar un nuevo proceso
datos.registrarEvento(
    EventoSistema.NUEVO_PROCESO.registrar(id, marcosLogicos)
);
// Resultado: "[SISTEMA] NUEVO_PROCESO: id=3, marcos_logicos=6"
```

Esta aproximación garantiza que el formato es correcto por construcción. Los tests utilizan los mismos enumerados para buscar eventos mediante el método `patron(...)`, de modo que tanto el código del alumno como los tests comparten la misma fuente de verdad para los formatos.

### Eventos del proceso (`EventoProceso`)

Cada proceso registra los siguientes eventos durante su ciclo de vida. El Javadoc de cada constante en `Constantes.java` detalla los parámetros que espera `registrar(...)`.

`SOLICITUD_INICIO` — El proceso solicita al gestor sus marcos iniciales. Parámetros: idProceso, marcosLogicos.

`INICIO` — El gestor ha asignado los marcos iniciales y el proceso comienza su ejecución. Parámetros: idProceso, marcosIniciales.

`CICLO` — El proceso completa un ciclo de ejecución. Parámetros: idProceso, numeroCiclo, marcoLogico.

`FALLO_PAGINA` — El proceso accede a un marco lógico que no está en memoria. Parámetros: idProceso, marcoLogico.

`MARCO_ASIGNADO` — El gestor ha asignado un marco nuevo al proceso. Parámetros: idProceso, marcoLogico, marcosEnMemoria.

`MARCO_REEMPLAZADO` — El proceso reemplaza su marco más antiguo (FIFO). Parámetros: idProceso, marcoNuevo, marcoAntiguo, marcosEnMemoria.

`FIN` — El proceso finaliza su ejecución (salida final con resumen). Parámetros: idProceso, ciclosCompletados, fallosPagina, marcosLiberados. Este evento debe registrarse siempre, tanto al terminar normalmente como al ser interrumpido.

### Eventos del gestor de memoria (`EventoGestor`)

`INICIO` — El gestor inicia su ejecución. Sin parámetros.

`PETICION_RECIBIDA` — El gestor extrae una petición del buffer. Parámetros: idProceso, tipoPeticion (`EstadoEjecucion`).

`ASIGNACION_INICIO` — Asignación exitosa de marcos iniciales. Parámetros: idProceso, marcosAsignados, marcosDisponibles.

`POSPONER_INICIO` — Petición de inicio pospuesta por falta de marcos. Parámetros: idProceso, marcosDisponibles.

`ASIGNACION_MARCO` — Asignación de un marco adicional durante ejecución. Parámetros: idProceso, marcosProceso, marcosDisponibles.

`SIN_MARCO` — No se pudo asignar un marco adicional. Parámetros: idProceso, motivo (`MotivoFallo`).

`FIN` — El gestor finaliza su ejecución (salida final con resumen). Parámetros: peticionesProcesadas, fallosAsignacion. Debe registrarse siempre, incluso al ser interrumpido.

### Eventos del proceso sistema (`EventoSistema`)

`INICIO` — El proceso sistema inicia la simulación. Parámetros: marcosFisicos.

`NUEVO_PROCESO` — Se crea un nuevo proceso. Parámetros: idProceso, marcosLogicos.

`FINALIZACION_INICIADA` — El proceso sistema inicia la finalización ordenada. Sin parámetros.

`FIN` — El proceso sistema finaliza (salida final). Parámetros: procesosCreados. Debe registrarse siempre, incluso al ser interrumpido.

### Uso en los tests

Los tests utilizan los mismos enumerados para verificar los eventos. El método `patron(...)` genera el prefijo de búsqueda adecuado:

```java
// Contar los fallos de página del proceso 3
long fallos = eventos.stream()
    .filter(e -> e.contains(EventoProceso.FALLO_PAGINA.patron(3)))
    .count();

// Contar todos los eventos FALLO_PAGINA de cualquier proceso
long totalFallos = eventos.stream()
    .filter(e -> e.contains(EventoProceso.FALLO_PAGINA.name()))
    .count();

// Verificar que el gestor registró su evento de inicio
boolean gestorInicio = eventos.stream()
    .anyMatch(e -> e.contains(EventoGestor.INICIO.patron()));
```

Al compartir los enumerados entre la implementación y los tests, se elimina cualquier posibilidad de error por discrepancia en los formatos: si el alumno usa `registrar(...)`, el formato producido será exactamente el que los tests esperan encontrar mediante `patron(...)`.

---

## Interfaces obligatorias

Para que los tests automáticos puedan verificar tu implementación, tus clases deben implementar las interfaces que se proporcionan como ficheros Java en el proyecto. Estas interfaces definen los métodos que los tests invocarán. Puedes añadir cuantos métodos y atributos adicionales necesites en tus clases, pero los definidos en las interfaces son obligatorios y sus firmas no pueden modificarse.

A continuación se describe el propósito de cada interfaz. Los detalles completos de cada método (parámetros, valores de retorno, comportamiento esperado) se encuentran documentados en los propios ficheros Java mediante Javadoc.

### `Proceso.java` — El proceso de la simulación

Esta interfaz define el contrato de un proceso que necesita marcos de memoria para ejecutarse. Extiende `Runnable`, por lo que la lógica del ciclo de vida completo (inicio, ejecución y finalización) se implementa en el método `run()`.

Los métodos de la interfaz permiten a los tests consultar la configuración del proceso (`getId`, `getTotalMarcosLogicos`, `getTotalCiclos`), el progreso de su ejecución (`getCiclosCompletados`, `getFallosPagina`), el estado actual de su memoria (`getMarcosEnMemoria`) y la lista de eventos compartida (`getEventos`). El método `getMarcosEnMemoria` devuelve una copia de la lista de marcos cargados, ordenados del más antiguo al más reciente, lo que permite verificar que la política FIFO de reemplazo se aplica correctamente. El método `getEventos` devuelve la referencia a la lista de eventos compartida que el proceso recibió en su constructor, y donde registra toda su actividad en lugar de escribir por consola.

El constructor de tu clase debe aceptar al menos el identificador del proceso y la referencia a `DatosCompartidos`. Puede aceptar parámetros adicionales si lo consideras necesario (por ejemplo, un factor de escala temporal). El constructor debe lanzar `IllegalArgumentException` si recibe parámetros inválidos: identificador negativo, datos compartidos nulos, o valores fuera de los rangos establecidos (marcos lógicos fuera de 4-8, ciclos fuera de 8-12) si se pasan como parámetros.

### `GestorMemoria.java` — El gestor de memoria

Esta interfaz define el contrato del gestor que atiende las peticiones de los procesos de forma secuencial. También extiende `Runnable`, implementando en `run()` el bucle principal de extracción y resolución de peticiones del buffer.

Los métodos de la interfaz permiten a los tests consultar los contadores de actividad del gestor (`getFallosAsignacion` y `getPeticionesProcesadas`) y la lista de eventos compartida (`getEventos`). Los contadores deben ser coherentes con los eventos registrados en la lista. El método `getEventos` devuelve la referencia a la misma lista de eventos compartida por todos los procesos, donde el gestor registra toda su actividad en lugar de escribir por consola.

El constructor de tu clase debe aceptar al menos la referencia a `DatosCompartidos` y lanzar `IllegalArgumentException` si recibe datos compartidos nulos. El gestor debe poder finalizarse limpiamente mediante interrupción del hilo, registrando su evento `FIN` con el resumen de su actividad.

### `SistemaSimulacion.java` — El proceso sistema

Esta interfaz define el contrato del proceso que orquesta la simulación completa. Como los anteriores, extiende `Runnable`, implementando en `run()` la lógica de creación del gestor, creación progresiva de procesos y finalización ordenada.

Los métodos de la interfaz permiten a los tests acceder al estado del sistema: `getDatosCompartidos` (para verificar invariantes como la consistencia de marcos), `getProcesosCreados` (lista de procesos en orden de creación), `getGestorMemoria` (referencia al gestor para consultar sus contadores) y `getEventos` (la lista de eventos compartida, la misma referencia que reciben todos los procesos y el gestor a través de sus constructores y que exponen mediante sus respectivos métodos `getEventos`).

El constructor de tu clase debe aceptar al menos una instancia de `DatosCompartidos`, un factor de escala temporal (`double`, donde 1.0 es tiempo real y valores menores aceleran la simulación), y el número máximo de procesos a crear. Debe lanzar `IllegalArgumentException` si recibe parámetros inválidos (datos nulos, factor de tiempo no positivo, máximo de procesos menor o igual a cero).

### Factor de escala temporal

Los tests necesitan ejecutar la simulación completa en pocos segundos. Para ello, tu implementación debe aceptar un **factor de escala temporal** que multiplica todos los tiempos de sleep de la simulación. Con factor 1.0, un sleep de 3 segundos se ejecuta tal cual. Con factor 0.01, ese mismo sleep se reduce a 30 milisegundos. Los tests utilizarán factores pequeños; la versión con factor 1.0 corresponde al comportamiento real descrito en el enunciado. Todos los procesos del sistema deben respetar este factor: tanto los ciclos de ejecución de los procesos (3-5 segundos), como los intervalos de creación de procesos (1-3 segundos), como la duración total de la simulación (4 minutos).

---

## Evaluación de la implementación

La calificación de esta parte combina una evaluación automática mediante tests JUnit (80% de la nota) y una evaluación manual del estilo de programación (20% de la nota).

### Evaluación automática mediante tests (80%)

Los tests se organizan en cuatro bloques progresivos. Los tests no se proporcionan al alumno, pero a continuación se describe en detalle **qué se prueba en cada bloque** para que puedas orientar tu desarrollo y escribir tus propios tests de verificación. La puntuación se otorga por bloques completos: un bloque solo puntúa si todos sus tests pasan.

#### Bloque 1 — Construcción y validación (15%)

Este bloque verifica que los procesos se construyen correctamente y que validan sus parámetros de entrada. Los tests de este bloque son deterministas y se ejecutan una sola vez.

Qué se prueba:

- Que la clase que implementa `Proceso` lanza `IllegalArgumentException` cuando recibe un identificador negativo, datos compartidos nulos, marcos lógicos fuera del rango 4-8, o ciclos fuera del rango 8-12.
- Que un proceso recién creado tiene `getCiclosCompletados()` a cero, `getFallosPagina()` a cero, `getMarcosEnMemoria()` vacía, y `getTotalMarcosLogicos()` y `getTotalCiclos()` dentro de los rangos válidos.
- Que la clase que implementa `GestorMemoria` rechaza datos compartidos nulos y se inicializa con `getFallosAsignacion()` y `getPeticionesProcesadas()` a cero.
- Que la clase que implementa `SistemaSimulacion` rechaza parámetros inválidos (datos nulos, factor de tiempo no positivo, máximo de procesos menor o igual a cero) y tras su construcción expone los datos compartidos, una lista vacía de procesos y una referencia válida al gestor.

#### Bloque 2 — Comportamiento individual (25%)

Este bloque verifica que cada proceso funciona correctamente de forma aislada, ejecutándose en un hilo propio. Los tests se repiten varias veces para aumentar la confianza en los resultados.

Qué se prueba para el proceso:

- Que al ejecutarse en un escenario controlado (con un mecanismo que simule las respuestas del gestor), genera los eventos de ciclo de vida en el orden correcto: `EventoProceso.SOLICITUD_INICIO`, `EventoProceso.INICIO`, ciclos sucesivos (`EventoProceso.CICLO`), y `EventoProceso.FIN`.
- Que `getCiclosCompletados()` coincide con `getTotalCiclos()` al terminar la ejecución.
- Que `getFallosPagina()` se corresponde con el número de eventos `EventoProceso.FALLO_PAGINA` registrados en la lista de eventos.
- Que `getMarcosEnMemoria()` refleja correctamente la política FIFO de reemplazo: cuando se reemplaza un marco, se elimina el más antiguo.
- Que al finalizar, el proceso libera sus marcos y se incrementan los `marcosDisponibles` en `DatosCompartidos`.
- Que el evento `EventoProceso.FIN` incluye el resumen correcto de la ejecución del proceso.

Qué se prueba para el gestor de memoria:

- Que extrae peticiones del buffer y las resuelve según las reglas del enunciado.
- Que asigna 2 marcos en peticiones de inicio cuando hay marcos disponibles, y los descuenta de `marcosDisponibles`.
- Que pospone peticiones de inicio cuando no hay marcos suficientes (reinsertándolas en el buffer) e incrementa el contador de fallos de asignación.
- Que respeta el límite de 4 marcos por proceso consultando `marcosPorProceso`.
- Que `getPeticionesProcesadas()` coincide con el número de eventos `EventoGestor.PETICION_RECIBIDA` en la lista de eventos.

Qué se prueba para ambos procesos:

- Que al interrumpir el hilo durante la ejecución, el proceso registra su evento `FIN` con el resumen de su actividad y termina de forma ordenada sin lanzar excepciones no capturadas.

#### Bloque 3 — Concurrencia (35%)

Este bloque es el más importante y verifica el comportamiento del sistema cuando múltiples procesos y el gestor se ejecutan simultáneamente. Todos los tests se repiten múltiples veces para maximizar la probabilidad de detectar condiciones de carrera.

Qué se prueba:

- **Consistencia de marcos físicos.** En todo momento, la suma de `marcosPorProceso[i]` para todos los procesos activos, más `marcosDisponibles`, debe ser igual a 30. Al finalizar la simulación, `marcosDisponibles` debe volver a ser 30 (todos los marcos devueltos). Ningún proceso debe tener más de 4 marcos asignados simultáneamente.
- **Coherencia de contadores con eventos.** El número de fallos de página reportado por cada proceso (`getFallosPagina()`) debe coincidir con los eventos `EventoProceso.FALLO_PAGINA` registrados por ese proceso en la lista de eventos (filtrados mediante `EventoProceso.FALLO_PAGINA.patron(id)`). El número de peticiones procesadas por el gestor (`getPeticionesProcesadas()`) debe coincidir con los eventos `EventoGestor.PETICION_RECIBIDA`.
- **Correcta asignación y liberación.** Los eventos del gestor reflejan que las asignaciones reducen `marcosDisponibles` y las liberaciones lo incrementan, sin que en ningún momento sea negativo ni supere el total del sistema.
- **Ausencia de interbloqueo.** Todos los hilos terminan dentro de un plazo razonable. Si algún hilo no termina dentro del timeout establecido por el test, se considera que existe un interbloqueo y el test falla.

#### Bloque 4 — Robustez y sistema completo (25%)

Este bloque verifica la ejecución del sistema completo a través de `SistemaSimulacion`, incluyendo la creación progresiva de procesos, la finalización ordenada y la robustez ante interrupciones. Todos los tests se repiten.

Qué se prueba:

- **Ejecución completa.** El proceso sistema crea el gestor, crea procesos progresivamente, y tras el tiempo configurado produce una finalización ordenada. El evento `[SISTEMA] INICIO` aparece antes que cualquier `[SISTEMA] NUEVO_PROCESO`, y `[SISTEMA] FIN` aparece como último evento del proceso sistema. Todos los procesos registran su evento `FIN` con el resumen de su ejecución.
- **Finalización ordenada.** Al interrumpir el proceso sistema antes de que termine naturalmente, todos los procesos finalizan de forma limpia: registran sus eventos de `FIN`, liberan los marcos asignados, y el `ExecutorService` se cierra correctamente.
- **Ausencia de excepciones no capturadas.** Ningún hilo lanza excepciones que no estén capturadas por su método `run()`, ni durante la ejecución normal ni durante la finalización por interrupción.
- **Consistencia global.** Todas las propiedades verificadas en el Bloque 3 se mantienen cuando el sistema se ejecuta a través de `SistemaSimulacion` con múltiples procesos creados en instantes diferentes.

### Evaluación de estilo de programación (20%)

Además de la evaluación automática, la implementación será revisada atendiendo al estilo y la calidad del código. Esta evaluación puede restar hasta un 20% de la calificación de la implementación. Los aspectos que se evalúan son los siguientes.

**Nomenclatura y legibilidad.** Los nombres de clases, métodos y variables deben ser descriptivos y seguir las convenciones de Java (camelCase para métodos y variables, PascalCase para clases). El código debe utilizar las constantes simbólicas de `Constantes.java` en lugar de números literales (por ejemplo, `MAX_MARCOS_POR_PROCESO` en vez de `4`) y los enumerados de evento (`EventoProceso`, `EventoGestor`, `EventoSistema`) en lugar de construir cadenas de evento manualmente. Los comentarios se reservan para explicar decisiones no obvias, especialmente las relacionadas con la sincronización.

**Estructura y organización.** El código debe estar organizado en métodos con responsabilidad clara. Los métodos excesivamente largos que mezclan lógica de negocio con sincronización se penalizarán. Se valora la separación entre las fases del ciclo de vida (inicio, ejecución, finalización) en métodos independientes, reflejando la estructura del diseño.

**Uso correcto de los semáforos.** Más allá de que los tests pasen, se valora que el uso de semáforos sea limpio y correcto en su forma. Esto incluye que las operaciones `acquire` estén protegidas con bloques `try/finally` que garanticen el `release` cuando corresponda, que no haya semáforos declarados pero no utilizados ni semáforos redundantes, y que los nombres de los semáforos reflejen su propósito (coherentes con el diseño de referencia).

**Gestión de excepciones e interrupciones.** El manejo de `InterruptedException` debe ser correcto: restaurando el estado de interrupción del hilo cuando sea necesario en lugar de silenciar la excepción. No se deben utilizar bloques `catch` vacíos. Los recursos deben liberarse adecuadamente en situaciones excepcionales.

**Ausencia de malas prácticas.** Se penalizará el uso de espera activa (bucles que consumen CPU comprobando una condición repetidamente), el uso de `Thread.sleep` como mecanismo de sincronización (en lugar de semáforos), la creación de hilos fuera del `ExecutorService`, y la presencia de código muerto o sin utilizar.

---

## Recomendación

Los tests JUnit que se utilizarán para la evaluación no se proporcionan. Se recomienda escribir tus propios tests para verificar tu implementación antes de la entrega, utilizando como guía las propiedades descritas en cada bloque. En particular, conviene verificar que registras todos los eventos utilizando los enumerados proporcionados (`EventoProceso.FALLO_PAGINA.registrar(...)`, etc.) y no construyendo cadenas manualmente, que la suma de marcos asignados y disponibles es siempre 30, que no se producen excepciones al ejecutar el sistema completo, y que la interrupción de cualquier proceso produce una finalización limpia con su evento `FIN` incluyendo el resumen de actividad. Para buscar eventos en tus propios tests, utiliza los métodos `patron(...)` de los enumerados, que son los mismos que usarán los tests de evaluación.

---

## Entrega

La implementación se entregará subiendo el código a la rama `implementacion` de tu repositorio personal en `http://suleiman.ujaen.es:8011` y realizando la entrega obligatoria en PLATEA con el enlace al repositorio, tal como se describe al inicio de este documento. El código se someterá a detección de copias, y un porcentaje de coincidencia superior al 10% tendrá como consecuencia la no evaluación de la práctica.
