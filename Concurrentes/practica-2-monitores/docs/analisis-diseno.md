# Parte I — Análisis y Diseño

## Instrucciones de trabajo

### Rama de trabajo

Todo el trabajo de esta entrega se realiza en la rama `analisis-diseno` del repositorio. Antes de empezar a trabajar, debes cambiar a esta rama desde IntelliJ.

**Cambiar de rama en IntelliJ.** En la esquina inferior derecha de la ventana de IntelliJ, haz clic sobre el nombre de la rama activa (probablemente `main`). En el desplegable que aparece, busca `analisis-diseno` bajo **Local Branches** o bajo **Remote Branches → origin/analisis-diseno**. Haz clic sobre ella y selecciona **Checkout**. A partir de ese momento, todos los cambios que hagas se registrarán en la rama `analisis-diseno`.

**Fichero a completar.** En esta rama encontrarás el fichero `solucion-analisis-diseno.md` con la plantilla que debes completar con tu solución. La plantilla incluye, como punto de partida, la identificación de los componentes concurrentes del sistema y la interfaz pública del monitor de recursos tal como se describe en el [README principal](../README.md). Las secciones restantes debes completarlas tú: diseño del monitor, pseudocódigo y justificación.

**Commits frecuentes.** Se recomienda hacer commits con frecuencia a medida que vayas completando cada sección, en lugar de hacer un único commit al final. Esto te permite volver atrás si cometes un error y, además, deja constancia del proceso de trabajo.

### Cómo subir tu trabajo al repositorio

Cuando tengas tu solución lista (o parcialmente avanzada y quieras guardar tu progreso), sube tus cambios al repositorio del servidor siguiendo estos pasos desde IntelliJ.

1. Verifica que estás en la rama `analisis-diseno` (esquina inferior derecha).
2. Abre la ventana de commit con **Git → Commit** (o `Ctrl+K`).
3. Selecciona los ficheros modificados que quieras incluir en el commit.
4. Escribe un mensaje descriptivo, por ejemplo: *"Completada sección del diseño del monitor con justificación"*.
5. Pulsa **Commit**.
6. Para enviar el commit a tu repositorio personal, usa **Git → Push** (o `Ctrl+Shift+K`). Verifica que el destino es `origin/analisis-diseno` y pulsa **Push**.

### Entrega en PLATEA

Además de subir tu trabajo al repositorio Git, es **obligatorio** entregar en la actividad correspondiente de PLATEA un documento PDF que contenga el enlace a tu repositorio personal en `http://suleiman.ujaen.es:8011`. Esta entrega en PLATEA es un requisito imprescindible: sin ella, la práctica no se considerará entregada aunque el repositorio contenga la solución completa.

El PDF debe incluir tu nombre completo, el enlace directo a tu repositorio, y una indicación de que la solución se encuentra en la rama `analisis-diseno`. La nomenclatura del fichero debe ser `ApellidoNombrePrac2AD.pdf`.

---

## Qué se pide

Debes resolver el problema descrito en el [README principal](../README.md) como un ejercicio de concurrencia teórico, utilizando monitores como única herramienta de sincronización. Tu solución debe demostrar la comprensión del problema de concurrencia y la capacidad de diseñar una solución correcta antes de escribir código.

La plantilla `solucion-analisis-diseno.md` contiene cuatro secciones. La primera — análisis de los componentes concurrentes — se proporciona parcialmente como punto de partida. Las tres restantes debes completarlas tú.

### Sección 1 — Análisis: componentes concurrentes *(proporcionada parcialmente)*

Esta sección identifica los componentes concurrentes del sistema y establece el punto de partida del diseño. Se proporcionan como referencia:

**Los procesos del sistema.** La solución involucra dos tipos de procesos concurrentes: los procesos-cliente que solicitan acceso a secciones del archivo, y el Gestor de Archivos que gestiona los recursos. Ambos se describen en el [README principal](../README.md). El alumno debe diseñar el ciclo de vida completo de cada uno de ellos en las secciones posteriores.

**La interfaz pública del monitor de recursos.** El monitor es el componente compartido que encapsula el estado del sistema; no es necesario identificar variables compartidas por separado, puesto que el propio monitor las contiene. La plantilla recoge los métodos de operación que el monitor debe exponer, clasificados según el tipo de proceso que los invoca (proceso-cliente o Gestor de Archivos), tal como se describen en el README. Estos métodos constituyen el punto de partida sobre el que el alumno debe construir el diseño interno del monitor. El monitor expone además métodos de inspección que permiten a los tests consultar su estado interno, pero estos solo son relevantes en la fase de implementación y no se detallan en este documento.

**Tipos del dominio proporcionados.** El código base de la rama `implementacion` define tres tipos que forman parte del diseño: el enumerado `TipoPeticion` (con valores `REGISTRO` y `SOLICITUD_RECURSOS`), el enumerado `Resolucion` (con valores `ACEPTADO`, `RECHAZADO`, `CONCEDIDA` y `BLOQUEADA`) y el record `Peticion` (que transporta el identificador del proceso, el tipo de petición y un vector de datos). La plantilla los describe en detalle. El alumno debe tener en cuenta estos tipos al diseñar las variables internas del monitor, el patrón de comunicación entre procesos y Gestor, y el pseudocódigo de `obtenerPeticion()` y `resolverPeticion()`.

**Registro de eventos.** La lista de eventos (`CopyOnWriteArrayList<String>`) es thread-safe por diseño de la biblioteca estándar y no requiere protección adicional por parte del monitor. Los eventos que cada componente debe registrar están definidos en la interfaz `Constantes` del fichero `Constantes.java`, disponible en la rama `implementacion` del repositorio. El alumno puede —y se recomienda que lo haga— consultar esos eventos y utilizarlos en su pseudocódigo para que el diseño sea coherente con la implementación posterior.

### Sección 2 — Diseño del monitor

Esta es la sección más importante de la práctica. El alumno debe definir con precisión el diseño interno del monitor de recursos que resuelve el problema de sincronización. El diseño se realiza a nivel conceptual, utilizando las abstracciones propias del modelo de monitores (variables de condición, operaciones `delay`/`resume`, invariantes), sin descender a detalles de implementación en ningún lenguaje concreto. La plantilla incluye subsecciones para cada aspecto del diseño:

**Variables internas del monitor.** Antes de definir los procedimientos del monitor, el alumno debe diseñar las variables internas que el monitor necesita para mantener su estado. Estas variables incluyen las estructuras del algoritmo del banquero (vectores y matrices de recursos) y cualquier estructura adicional necesaria para la coordinación entre procesos y Gestor (colas de peticiones, indicadores de respuesta, contadores, etc.). El diseño de estas variables debe ser coherente con el pseudocódigo que se desarrollará en la Sección 3: cada variable interna declarada aquí debe utilizarse en al menos un procedimiento del monitor, y cada variable referenciada en el pseudocódigo debe estar declarada aquí.

**Variables de condición.** Define cada variable de condición necesaria: su nombre, la condición lógica que representa (cuándo se bloquea un proceso en ella mediante `delay`), y cuándo se señaliza (qué evento provoca que se despierte a los procesos en espera mediante `resume`). La elección del número de variables de condición es una decisión de diseño con implicaciones directas: una única variable de condición obliga a despertar a todos los procesos bloqueados en cada señalización, mientras que múltiples variables permiten señalización selectiva pero complican el diseño.

**Invariantes del monitor.** Las propiedades que deben mantenerse verdaderas siempre que ningún proceso esté ejecutando dentro del monitor. Como mínimo, la solución debe identificar y formular:

- *Invariante de conservación:* para toda sección j, `Disponible[j] + Σᵢ Asignacion[i][j] = Total[j]`. Los recursos no se crean ni se destruyen.
- *Invariante de necesidad:* para todo proceso i registrado y toda sección j, `Necesidad[i][j] = Max[i][j] - Asignacion[i][j] ≥ 0`. Ningún proceso tiene asignados más recursos de los que declaró como máximo.
- *Invariante de seguridad:* el estado del sistema es seguro; existe al menos una secuencia de finalización para todos los procesos registrados.

**Política de señalización.** Cuándo se invoca `resume` y por qué. En el pseudocódigo con semántica de retorno forzado, la operación `resume()` provoca que el proceso señalizador abandone el procedimiento del monitor. Esto implica una restricción fundamental: **cada procedimiento del monitor puede contener como máximo una operación `resume()`, y esta debe situarse al final del procedimiento**, puesto que ninguna instrucción posterior se ejecutaría. El alumno debe razonar sobre esta restricción y explicar cómo afecta a la estructura de cada procedimiento del monitor.

**Patrón de interacción entre procesos y Gestor.** Define cómo los procesos-cliente y el Gestor se comunican a través del monitor. El monitor es el punto de encuentro: ¿qué métodos invoca cada tipo de proceso? ¿Cómo deposita un proceso una solicitud y cómo la extrae el Gestor? ¿Cómo se devuelve la respuesta al proceso? Este patrón es análogo al problema productor-consumidor, pero aplicado al contexto del algoritmo del banquero.

### Sección 3 — Pseudocódigo

Presenta el pseudocódigo completo de los tres componentes del sistema: el monitor de recursos, el ciclo de vida de los procesos y el bucle principal del Gestor de Archivos.

**Monitor de recursos.** El pseudocódigo del monitor debe comenzar declarando sus variables internas tal como se definieron en la Sección 2 (variables de estado, variables de condición y estructuras de comunicación), seguidas de los procedimientos y funciones que implementan la interfaz descrita en la Sección 1. Para cada método del monitor, el alumno debe desarrollar la lógica interna completa: operaciones de sincronización (esperar en variable de condición mediante `delay`, señalizar mediante `resume`), manipulación de las estructuras de datos, y verificación de invariantes. La coherencia entre la Sección 2 y el pseudocódigo es imprescindible: cada variable interna declarada en el diseño debe utilizarse en al menos un procedimiento, y cada variable referenciada en el pseudocódigo debe estar declarada en la Sección 2. La plantilla proporciona únicamente las firmas de los métodos como punto de partida:

```
monitor MonitorRecursos:
    // Variables internas (coherentes con la Sección 2):
    //   - Variables de estado del algoritmo del banquero
    //   - Variables de condición
    //   - Estructuras de comunicación proceso ↔ gestor

    // Métodos invocados por los procesos-cliente
    procedimiento registrar(proceso, maximos[])
    procedimiento solicitarRecursos(proceso, solicitud[])
    procedimiento liberarRecursos(proceso, liberacion[])
    procedimiento darDeBaja(proceso)

    // Métodos invocados por el Gestor de Archivos
    procedimiento obtenerPeticion(): Peticion
    procedimiento resolverPeticion(proceso, resolucion: Resolucion)
```

Recuerda que bajo la semántica de retorno forzado (`resume()`), la operación de señalización provoca la salida inmediata del procedimiento. El pseudocódigo debe reflejar esta restricción: cada procedimiento contiene como máximo un `resume()` y se sitúa al final.

**Procesos y Gestor de Archivos.** El alumno debe diseñar el pseudocódigo completo del ciclo de vida de los procesos-cliente y del bucle principal del Gestor de Archivos. La plantilla indica únicamente qué componentes deben aparecer; el diseño de su comportamiento es responsabilidad del alumno:

```
proceso P_i (monitor, ...):
    // Ciclo de vida completo: a diseñar por el alumno

gestorArchivos G (monitor, ...):
    // Bucle principal: a diseñar por el alumno
```

El pseudocódigo debe incluir todas las operaciones de sincronización, distinguir claramente entre variables locales y compartidas, identificar las secciones críticas, y cubrir la gestión de interrupción en todos los componentes.

### Sección 4 — Justificación

Argumenta cada decisión de diseño relevante. Para cada aspecto, la justificación debe explicar no solo qué se hace sino qué ocurriría en su ausencia:

- **Variables internas del monitor:** por qué cada variable interna es necesaria y cómo contribuye al funcionamiento de los procedimientos del monitor. ¿Qué procedimiento quedaría incompleto si alguna variable faltase?
- **Variables de condición:** por qué el número de variables de condición elegido es correcto. ¿Qué ocurriría con menos variables de condición? ¿Y con más?
- **Política de señalización:** por qué la ubicación y el uso de `resume()` en cada procedimiento es correcto, y qué error de vivacidad o seguridad se produciría con una política alternativa.
- **Invariantes:** demostración informal de que los invariantes del monitor se preservan tras cada operación (registro, solicitud, liberación, baja).
- **Interacción proceso-gestor:** por qué el patrón de comunicación elegido a través del monitor es correcto y no introduce interbloqueos ni inanición.
- **Control de admisión:** por qué el rechazo inmediato (frente al bloqueo en espera) es la decisión correcta para este sistema.

---

## Evaluación

La calificación de esta primera parte se basa en los siguientes criterios.

### Corrección del diseño del monitor (35%)

El monitor propuesto garantiza la exclusión mutua en el acceso a las estructuras compartidas. Las variables internas del monitor están correctamente definidas y son coherentes con el pseudocódigo: cada variable declarada se utiliza en al menos un procedimiento, y cada variable referenciada en el pseudocódigo está declarada en el diseño. Las variables de condición son las necesarias y su semántica está claramente definida. La política de señalización es correcta: no se pierden señales (*lost wakeup*) ni se producen despertares espurios no controlados. La operación `resume()` se utiliza conforme a la semántica de retorno forzado: como máximo una por procedimiento, siempre al final. Los invariantes del monitor se identifican correctamente y se demuestra informalmente que se preservan. El patrón de interacción entre procesos y Gestor a través del monitor es libre de interbloqueos.

### Diseño de los procesos (20%)

Se han identificado correctamente los dos tipos de procesos concurrentes del sistema (procesos-cliente y Gestor de Archivos) y se han definido sus responsabilidades con claridad. La división de responsabilidades entre el monitor, los procesos y el Gestor es correcta: el monitor proporciona la infraestructura de sincronización, el Gestor toma las decisiones de gestión de recursos, y los procesos-cliente siguen un ciclo de vida bien definido. Cada componente realiza únicamente las tareas que le corresponden, sin invadir las responsabilidades de los demás.

### Completitud del análisis (20%)

El pseudocódigo cubre todos los escenarios del enunciado: registro con aceptación y rechazo, solicitudes concedidas inmediatamente y solicitudes bloqueadas, liberaciones con señalización a bloqueados, baja con liberación de recursos residuales, interrupción segura con mantenimiento de invariantes, y el algoritmo de seguridad completo incluyendo la obtención de la secuencia segura. El ciclo de vida de los procesos está completo (fases de inicio, trabajo y finalización) y el bucle del Gestor cubre todas sus responsabilidades.

### Calidad de la justificación (15%)

Cada decisión tiene una justificación clara que demuestra comprensión del problema de concurrencia que resuelve. Las justificaciones son técnicamente precisas y explican no solo qué hace cada elemento sino qué ocurriría en su ausencia (condición de carrera concreta, posible interbloqueo, violación de un invariante). La demostración de preservación de invariantes es convincente.

### Claridad y presentación (10%)

El documento está bien organizado, utiliza notación consistente, y el pseudocódigo es legible y no ambiguo. Se distinguen claramente las variables locales de las compartidas. Las variables de condición se identifican con nombres descriptivos. La estructura del documento sigue la plantilla proporcionada.
