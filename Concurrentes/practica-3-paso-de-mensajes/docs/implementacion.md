# Parte II — Implementación

## Instrucciones de trabajo

### Rama de trabajo

Todo el trabajo de esta entrega se realiza en la rama `implementacion` del
repositorio. Antes de empezar, cada miembro debe volver a su rama personal
`dev-nombre-apellido`; la rama `implementacion` recibe únicamente los
commits consolidados mediante *merge* al finalizar el trabajo, como se
describe en el [README principal](../README.md).

**Punto de partida.** La rama `implementacion` contiene el código base que
el equipo debe completar. El reparto de responsabilidades es el siguiente:

- *Cerrado y proporcionado por el profesor* — la clase de constantes
  (`mensajes/Constantes.java`), los records de mensaje
  (`mensajes/datos/Peticion.java`, `mensajes/datos/Respuesta.java`), la
  utilidad de serialización JSON (`mensajes/utils/Serializacion.java`),
  las cinco interfaces de tarea (`mensajes/tareas/*.java`), los cinco
  orquestadores ya implementados (`mensajes/jms/Orquestador*.java`) y
  la clase auxiliar interna del paquete `jms`
  (`mensajes/jms/PublicadorTerminacion.java`). El equipo **no debe
  modificar** estos ficheros, salvo el campo `NOMBRE_GRUPO` de
  `Constantes`.
- *A escribir por el equipo* — cinco clases `Tarea*` en
  `mensajes/tareas/` (`TareaCliente`, `TareaServidor`, `TareaGestorDisco`,
  `TareaGestorImpresora`, `TareaGestorRed`) y, opcionalmente, los tests
  propios de verificación bajo `src/test/java/`.

📄 **[Diseño de la infraestructura y guía de validación](diseno-orquestadores.md)**

Revisad ese documento antes de empezar a programar: explica con detalle el
mapa del proyecto, el papel de `NOMBRE_GRUPO`, el ciclo de vida de los
orquestadores, el plan de mensajes de terminación y los esqueletos de test que
el equipo puede usar como guía.

**Coherencia con el análisis y diseño.** La implementación debe ser
**coherente con el análisis y diseño entregado en la Parte I**: los buzones,
la estructura de los mensajes, la política anti-inanición, el mecanismo de
detección de vencimientos y el patrón de terminación deben tener una
correspondencia directa y reconocible en el código Java. Esta coherencia
actúa como **control de autoría** de la práctica: la documentación de la
Parte I se entrega antes de la finalización de la práctica y, junto con
los commits del repositorio, permite verificar que la implementación
proviene efectivamente del trabajo previo del grupo.

Si durante la fase de implementación el equipo detecta errores o mejoras
necesarias en su diseño original, puede y debe corregirlos. Ahora bien,
**toda modificación posterior a la entrega de la Parte I debe quedar
explícitamente reflejada en el repositorio del proyecto** (en un apartado
de cambios dentro de la propia documentación de análisis y diseño, en un
fichero `CAMBIOS.md` complementario o, como mínimo, en los mensajes de
los commits correspondientes), indicando qué se cambió y por qué. La
calificación de las modificaciones es la siguiente:

- **Las modificaciones documentadas no se evalúan**: no alteran la nota
  obtenida en la Parte I ni penalizan la nota de la Parte II. Su único
  efecto es reestablecer la coherencia entre análisis/diseño e
  implementación.
- **Si no existe coherencia** entre el código entregado y el análisis y
  diseño (incluyendo sus correcciones documentadas), la práctica **no
  se considerará original del grupo** y, en consecuencia, **la
  implementación no será evaluable**, con independencia de que los
  tests automáticos pasen.

> **Advertencia.** La coherencia *implementación ↔ análisis y
> diseño* constituye un requisito previo a la evaluación, no un
> criterio graduable. Antes de cerrar la entrega debe verificarse
> que cada decisión relevante del código (ramas y guardas del
> `select`, política anti-inanición, fórmula de detección de
> vencimientos, patrón de terminación, descomposición en procesos
> y buzones) figura
> explícitamente en la documentación de análisis y diseño del
> repositorio o en su apartado de cambios.

### Cómo subir el trabajo al repositorio compartido

El procedimiento es el mismo descrito en el README para la Parte I, con la
diferencia de que la rama de integración final es `implementacion` en lugar
de `analisis-diseno`. Como regla general: desarrollad siempre en vuestra rama
personal y haced *merge* a `implementacion` solo cuando el código esté
revisado por ambos miembros.

### Entrega en PLATEA

Al igual que en la Parte I, **cada miembro de la pareja debe completar de
forma individual la entrega en PLATEA**. Aunque el trabajo es grupal y el
repositorio es único, la entrega en PLATEA es individual: si solo uno de los
dos miembros entrega, el otro no figurará como entregado y el equipo no será
evaluado. Ambas entregas deben apuntar al mismo repositorio y a la misma
rama `implementacion`.

Cada miembro sube en la actividad correspondiente de PLATEA un documento PDF
con el enlace al repositorio compartido en `http://suleiman.ujaen.es:8011`,
indicando que la solución de implementación se encuentra en la rama
`implementacion` y los nombres completos de los dos miembros del equipo. La
nomenclatura del fichero debe ser
`Apellido1Nombre1-Apellido2Nombre2-Prac3Impl.pdf`, manteniendo los apellidos
en el mismo orden en ambos PDF para que sean trazables como una única
entrega de pareja. Sin esta entrega en PLATEA por parte de ambos miembros,
la práctica no se considerará entregada aunque el repositorio contenga la
solución completa.

---

## Marco de ejecución

La implementación debe utilizar **Java 25** con Maven, respetando la
estructura del proyecto proporcionada. El mecanismo de comunicación entre
procesos es **Java Message Service (JMS)** sobre el broker **Apache ActiveMQ
Classic**, tal como se detalla en el documento específico del entorno:

📄 **[Entorno de ejecución con Apache ActiveMQ](entorno-activemq.md)**

Revisad ese documento antes de empezar a programar: describe el arranque
del broker local mediante Docker, los escenarios de trabajo para la pareja
(desarrollo individual, broker compartido en red local, broker expuesto por
túnel, servidor de entrega `sinbad2.ujaen.es:8030`) y el cambio de broker
desde la clase `Constantes`.

### Estructura del proyecto

```
src/main/java/es/ujaen/ssccdd2026/mensajes/
├── Constantes.java               (código base — no modificar salvo NOMBRE_GRUPO)
├── datos/
│   ├── Peticion.java             (record proporcionado — no modificar)
│   └── Respuesta.java            (record proporcionado — no modificar)
├── utils/
│   └── Serializacion.java        (utilidad JSON — no modificar)
├── tareas/                       (interfaces — el equipo escribe TareaXxx)
│   ├── Cliente.java
│   ├── Servidor.java
│   ├── GestorDisco.java
│   ├── GestorImpresora.java
│   └── GestorRed.java
└── jms/                          (orquestadores ya implementados — no modificar)
    ├── Orquestador.java
    ├── OrquestadorClientes.java
    ├── OrquestadorServidor.java
    ├── OrquestadorGestorDisco.java
    ├── OrquestadorGestorImpresora.java
    ├── OrquestadorGestorRed.java
    └── PublicadorTerminacion.java (clase auxiliar interna del paquete)
```

El detalle completo de la infraestructura, del ciclo de vida de los orquestadores,
del plan de mensajes de terminación y de los esqueletos de test sugeridos
está en [diseno-orquestadores.md](diseno-orquestadores.md).

### Identificación del grupo (`NOMBRE_GRUPO`)

Todas las colas que el sistema utiliza llevan como prefijo el campo
`NOMBRE_GRUPO` declarado al inicio de `Constantes`:

```java
String NOMBRE_GRUPO = "grupo-anonimo";
```

**El equipo debe sustituir este valor** por un identificador único de la
pareja (por ejemplo `"ssccdd-2026-G07"` o `"garcia-lopez"`). Es
obligatorio antes de la entrega: garantiza que las colas creadas en el
servidor compartido `sinbad2.ujaen.es:8030` no colisionan con las de
otros equipos. Los nombres de cola se obtienen siempre a través de los
métodos estáticos `colaPeticionesAlta()`, `colaRecursoDisco()`,
`colaRespuestasCliente(id)`, etc.; el código del equipo nunca debe
construir nombres por concatenación manual.

### Restricciones de la implementación

**Comunicación obligatoria por JMS entre los procesos principales.** Los
intercambios entre los **procesos principales** descritos en la arquitectura
del sistema (los clientes `ProcesoUsuario`, el `ServidorES` y los tres
gestores `GestorDisco`, `GestorImpresora`, `GestorRed`) se realizan
**exclusivamente** mediante colas JMS (`javax.jms.Queue`) gestionadas por el
broker. No se permite, entre estos procesos, el uso de `synchronized`,
`Lock`, `Semaphore`, `BlockingQueue`, sockets directos, memoria compartida,
archivos intermedios ni ningún otro mecanismo distinto del paso de mensajes
JMS. Esta es la única frontera de comunicación que los tests pueden observar
y verificar.

**Libertad en el uso de `java.util.concurrent` dentro de cada proceso.**
Dentro de un mismo proceso principal, el equipo tiene plena libertad para
utilizar la **biblioteca de concurrencia de Java** (`java.util.concurrent`:
`ExecutorService`, `BlockingQueue`, `Semaphore`, `ReentrantLock`,
`Condition`, `CountDownLatch`, `AtomicInteger`, etc.) y los mecanismos
clásicos (`synchronized`, `wait`/`notify`) cuando sean necesarios para
coordinar los **hilos internos** del proceso. Casos típicos en los que esta
coordinación interna es útil:

- El `GestorDisco` que procesa varias lecturas en paralelo respetando la
  exclusión con la escritura.
- El `GestorRed` que limita la concurrencia interna a `K_CONEXIONES`.
- El `ServidorES` al implementar su `select` sobre varias colas JMS, ya
  sea mediante `MessageListener` asíncronos que alimentan una estructura
  interna bloqueante, ya sea mediante hilos propios de gestión con
  `receive()` bloqueante (alternativa del guión 12 de prácticas) que
  reenvían a esa misma estructura. En ambos casos el hilo principal del
  `ServidorES` se bloquea de forma natural sobre la estructura interna
  cuando no hay trabajo disponible, **nunca por sondeo**.

La frontera es clara: **JMS hacia fuera** (entre procesos principales),
**concurrencia Java libre hacia dentro** (entre los hilos de un mismo
proceso).

**Buzones de capacidad ilimitada.** Coherentemente con el modelo formal de
la Parte I, las colas JMS que materializan los buzones se usan con
**capacidad ilimitada**: ninguna operación `send()` se bloquea por falta de
hueco. El equipo **no debe introducir acotaciones artificiales** en los
buzones (ni desde la configuración del broker mediante
`producerFlowControl` o `memoryLimit`, ni desde el código con colas
intermedias acotadas entre productor y `send`). El código entregado debe
comportarse igual con la configuración por defecto del servidor de la
asignatura `sinbad2.ujaen.es:8030`, sin tocar `activemq.xml`.

**Traducción de las construcciones del diseño a JMS.** Las construcciones
del modelo formal usadas en la Parte I se materializan en Java/JMS de la
siguiente forma (válidas todas ellas sobre `javax.jms.Session` no
compartida entre hilos):

| Construcción del diseño | Traducción en JMS |
|---|---|
| `enviar(buzón, mensaje)` | `MessageProducer.send(mensaje)` sobre la cola correspondiente. No se bloquea. |
| `recibir(buzón)` | `MessageConsumer.receive()` (bloqueante hasta que llega un mensaje). |
| `vacio(buzón)` | `MessageConsumer.receiveNoWait()` devuelve `null` si el buzón está vacío, equivalente a «no hay mensaje disponible ahora». Alternativa: `QueueBrowser` para inspeccionar sin consumir. |
| `select` del `ServidorES` | Se implementa **sin espera activa**, aprovechando las capacidades asíncronas de JMS y de la biblioteca de concurrencia de Java. Dos esquemas naturales: (i) **`MessageListener` asíncronos** — uno por cola observada — que al recibir un mensaje lo depositan en una estructura interna bloqueante del proceso (por ejemplo, una `BlockingQueue` o equivalente); el hilo principal del `ServidorES` consume de esa estructura aplicando las guardas; (ii) **hilos propios de gestión** — uno por cola observada — que usan `receive()` bloqueante y reenvían el mensaje recibido a la misma estructura interna del proceso. Esta segunda alternativa se presenta también en el **guión 12 de prácticas** de la asignatura. Las guardas del diseño se codifican como condiciones Java sobre el estado interno del `ServidorES` (contadores de cuota, marcas de tiempo, banderas de promoción, etc.). Queda **explícitamente prohibida** la implementación por sondeo con bucles de `receiveNoWait()` o equivalentes, que constituiría espera activa. |

La elección concreta para implementar `select` es una decisión del equipo y
debe **reflejar fielmente la política definida en la Parte I**: las mismas
ramas, las mismas guardas, la misma regla de desambiguación. Se penaliza
cualquier implementación de `select` que no sea trazable a las guardas del
diseño.

**Gestión de recursos JMS.** Cada proceso gestiona su propia
`javax.jms.Session`. Las sesiones no son seguras para uso concurrente y no
deben compartirse entre hilos. La conexión al broker
(`javax.jms.Connection`) puede compartirse dentro de un mismo proceso, pero
debe cerrarse limpiamente al finalizar.

**Terminación ordenada.** La terminación de los procesos debe realizarse
mediante el patrón diseñado en la Parte I (típicamente, mensaje de terminación
por los buzones correspondientes). No se permite el uso de
`Thread.interrupt()` como mecanismo de señalización entre procesos.

**Robustez frente a fallos del resto del sistema.** Cada `TareaXxx` debe
ser **robusta**: **no puede presuponer** que los demás procesos funcionan
correctamente, llegan en el orden esperado o responden dentro de un
margen de tiempo previsible. En particular, la implementación debe
**evitar bloqueos indefinidos** y tolerar las situaciones siguientes
sin detenerse de forma anómala y sin abandonar mensajes parcialmente
procesados:

- Ausencia temporal de un interlocutor: un cliente que publica antes
  de que arranque el `ServidorES`, un gestor que aún no consume su
  cola, etc. La tarea debe continuar progresando o permanecer en
  espera bloqueante sobre la cola JMS, **nunca** mediante espera
  activa.
- Llegada inesperada de un mensaje malformado o de tipo incorrecto:
  la utilidad `Serializacion` lanza `IllegalArgumentException` en
  estos casos; la tarea debe registrarlo como evento y proseguir su
  ejecución, en lugar de finalizar de forma anómala.
- Demoras anormales de un gestor o del servidor: la tarea no debe
  basarse en tiempos máximos asumidos para tomar decisiones; las
  esperas deben hacerse con `receive()` bloqueante o con
  `receive(timeoutMs)` y un manejo explícito del caso `null`.
- Cierre ordenado: la recepción del mensaje de terminación debe
  desencadenar siempre el cierre limpio de los recursos JMS y la
  emisión del evento `FIN`, incluso si quedan mensajes en cola o si
  alguna otra tarea ya ha terminado.

> **Garantía recíproca.** En los **escenarios de evaluación** del
> profesor se respetan las condiciones documentadas en cada bloque
> (rangos de parámetros, factores de tiempo razonables, broker
> disponible, secuencias de mensajes incluidos conforme a las
> interfaces). El compromiso es bilateral: el alumno no puede
> presuponer el correcto funcionamiento del resto del sistema, pero
> el profesor sí garantiza, en los escenarios evaluables, el
> cumplimiento estricto de las condiciones descritas en la sección
> [Evaluación de la implementación](#evaluación-de-la-implementación).

**Sin salida por consola.** Toda la actividad del sistema se registra como
**eventos** que los tests pueden inspeccionar. El mecanismo está fijado:
cada tarea mantiene una lista local de eventos
(`CopyOnWriteArrayList<String>`) accesible mediante `getEventos()`;
cada orquestador mantiene la suya propia. Ningún componente debe escribir
en `System.out` ni `System.err` durante la simulación.

**Orquestadores ya implementados.** Los cinco orquestadores
(`OrquestadorClientes`, `OrquestadorServidor`, `OrquestadorGestorDisco`,
`OrquestadorGestorImpresora`, `OrquestadorGestorRed`) son
implementaciones cerradas que el profesor proporciona. Cada uno gestiona
su propio `ExecutorService`, construye sus tareas a través de la factoría
de la interfaz correspondiente y publica los mensajes de terminación
necesarias en `terminar()`. El equipo **no debe modificar** estos
ficheros: su corrección está validada y los tests del profesor los usan
tal cual. La responsabilidad del equipo se limita a escribir las clases
`TareaCliente`, `TareaServidor`, `TareaGestorDisco`, `TareaGestorImpresora`
y `TareaGestorRed` en `mensajes/tareas/`.

**Modularización y legibilidad de las `TareaXxx`.** El método `run()`
de cada tarea no debe convertirse en un bloque monolítico que mezcle
en docenas de líneas la apertura de la conexión JMS, el bucle principal
del proceso, las decisiones de la lógica de negocio (política
anti-inanición del `ServidorES`, exclusión `LECTURA`/`ESCRITURA` del
`GestorDisco`, control de aforo del `GestorRed`, etc.), el registro de
eventos y la terminación. El alumno debe **descomponer la tarea en
métodos privados con responsabilidad única**, cuyo nombre describa
qué hacen, y cuya extensión permita leer el `run()` casi como una
traducción línea a línea del pseudocódigo de la Parte I. A modo de
referencia, las descomposiciones esperables son:

- **Fases del ciclo de vida** — `iniciarRecursosJms()`,
  `bucleProcesado()`, `cerrarRecursosJms()`. El `run()` se reduce a
  invocarlos en secuencia con manejo de excepciones.
- **Operaciones JMS encapsuladas** — `publicarPeticion(Peticion)`,
  `recibirRespuesta()`, `publicarTerminacion()`. Un `send` o un
  `receive` no debe aparecer disperso por todo el código.
- **Decisiones de la lógica del proceso** — métodos como
  `seleccionarSiguienteRama()` (en el `select` del `ServidorES`),
  `esVencida(Respuesta)`, `puedeProcesar(Peticion)` (en gestores con
  exclusión o aforo) que aíslen las guardas y los predicados del
  diseño y permitan justificar su corrección con independencia del
  bucle principal.
- **Registro de eventos** — los `eventos.add(...)` se concentran en
  los puntos significativos del flujo y nunca dentro de bucles
  internos de espera activa.

Esta modularización no es estética: es la condición que permite a un
revisor humano comprobar la **trazabilidad entre el diseño de la
Parte I y el código entregado**. Una clase `TareaXxx` con un único
método `run()` de doscientas líneas se considera no trazable, aunque
los tests automáticos pasen.

---

## Elementos cerrados de la infraestructura y su papel en los tests

La rama `implementacion` se entrega con un conjunto de ficheros que el
equipo **no debe modificar** (salvo el campo `NOMBRE_GRUPO` de
`Constantes`). No se trata de una restricción arbitraria: cada uno de
esos ficheros forma parte del **contrato de evaluación** que comparten
la implementación del alumno y la batería de tests del profesor. Si una
sola de esas piezas se altera —aunque la modificación parezca inocua—,
los tests dejan de poder observar el sistema con las garantías que
necesitan, y la práctica deja de ser evaluable de forma automática.

A continuación se enumera cada elemento, qué garantía aporta y por qué
los tests no funcionarían si se modifica.

### `mensajes/Constantes.java`

- **Qué garantiza.** Es el **punto de definición único** del escenario
  (parámetros numéricos, factores de escala, constantes de tiempo,
  catálogo de eventos como enumerados, métodos de construcción de
  nombres de cola y prefijo de grupo).
- **Por qué los tests dependen de él.** Los tests del profesor importan
  los mismos enumerados (`EventoCliente`, `EventoServidor`,
  `EventoGestor`, `EventoOrquestador`) para localizar y contar eventos
  con `patron(...)`, y emplean los métodos `colaPeticionesAlta()`,
  `colaRecursoDisco()`, `colaRespuestasCliente(id)`, etc. para resolver
  el nombre real de cada cola. Modificar el contenido de un enumerado
  o el formato de un nombre de cola rompe **simultáneamente** la
  correspondencia entre código y tests, sin que el alumno pueda
  detectarlo en sus pruebas locales.
- **Único cambio permitido.** Sustituir `NOMBRE_GRUPO` por un
  identificador único de la pareja, **antes** de ejecutar la batería de
  evaluación contra `sinbad2.ujaen.es:8030`.

### `mensajes/datos/Peticion.java` y `mensajes/datos/Respuesta.java`

- **Qué garantizan.** Fijan la estructura inmutable (campos, tipos,
  validaciones del constructor canónico, métodos de transformación como
  `Respuesta.conVencida(boolean)`) de los dos mensajes que circulan por
  el sistema.
- **Por qué los tests dependen de ellos.** Los tests instancian
  directamente estos *records*, comparan campo a campo con `equals` y
  los serializan con la utilidad común. Cualquier campo añadido,
  renombrado o suprimido invalida tanto los tests del paquete `utils`
  ya entregados al equipo (`SerializacionPeticionTest`,
  `SerializacionRespuestaTest`) como los tests de integración del
  profesor.

### `mensajes/utils/Serializacion.java`

- **Qué garantiza.** Encapsula la conversión `Peticion`/`Respuesta` ↔
  `TextMessage` JSON, con validaciones explícitas (`IllegalArgumentException`
  ante JSON malformado, enumerados desconocidos o tipo de mensaje
  inesperado).
- **Por qué los tests dependen de ella.** El profesor incluye en las
  colas `TextMessage` con cargas JSON construidas a mano y verifica que el
  alumno los deserializa correctamente; recíprocamente, los mensajes
  publicados por las `TareaXxx` se leen con esta misma utilidad.
  Sustituir el formato JSON por otro (binario, otro orden de campos,
  otra librería) rompe el puente común con los tests.

### `mensajes/tareas/*.java` (interfaces y factorías)

- **Qué garantizan.** Las cinco interfaces (`Cliente`, `Servidor`,
  `GestorDisco`, `GestorImpresora`, `GestorRed`) declaran los métodos
  públicos que los tests invocan sobre cualquier implementación:
  `getPeticionesEnviadas()`, `getRespuestasRecibidas()`, `getEventos()`,
  `haEjecutado()`, etc. Las factorías estáticas `crear(...)` de cada
  interfaz son el **único punto de instanciación** que conocen los
  orquestadores y los tests.
- **Por qué los tests dependen de ellas.** Los tests del profesor no
  conocen el nombre concreto de las clases del equipo
  (`TareaCliente`, `TareaServidor`, …); las obtienen siempre a través
  del orquestador correspondiente y las manejan con el tipo declarado
  en la interfaz. Si el equipo elimina un método, cambia su firma o
  añade lógica al método `crear(...)` que altere las precondiciones,
  los tests dejan de compilar o de poder observar los contadores.

#### Doble método factoría: evaluación determinista frente a evaluación general

Cada interfaz declara **dos sobrecargas** del método factoría
`crear(...)`. No son redundantes: cada una atiende un tipo distinto de
test y ambas deben implementarse. La diferencia está en el grado de
control que el test ejerce sobre la cantidad y la secuencia de trabajo
generada por la tarea:

1. **Factoría con parámetros aleatorios — escenarios no deterministas.**
   La sobrecarga corta (por ejemplo `Cliente.crear(id, urlBroker, factorTiempo)`)
   construye la tarea aplicando los rangos por defecto declarados en
   `Constantes` (`MIN_PETICIONES_CLIENTE..MAX_PETICIONES_CLIENTE`,
   `K_CONEXIONES`, ventanas de servicio, etc.). Los tests que la
   utilizan **no comparan secuencias exactas de eventos**, sino
   propiedades agregadas y observables:
   conservación cliente↔servidor↔gestor (`enviadas == enrutadas ==
   procesadas == reenviadas == recibidas`), ausencia de inanición,
   detección correcta de vencimientos, terminación ordenada, etc. Es
   la factoría que utilizan los orquestadores en el escenario de
   integración (Bloque 3) y los tests de robustez del Bloque 4.

2. **Factoría con parámetros explícitos — escenarios deterministas.**
   La sobrecarga larga (por ejemplo
   `Cliente.crear(id, urlBroker, factorTiempo, numPeticiones)` o
   `GestorRed.crear(urlBroker, factorTiempo, kConexiones)`) fija el
   parámetro que controla el volumen o la concurrencia del experimento.
   Los tests que la utilizan **sí esperan un número exacto de eventos
   y, en algunos casos, un orden concreto**: por ejemplo, que un cliente
   con `numPeticiones = 7` registre exactamente siete `PETICION_ENVIADA`
   y siete `RESPUESTA_RECIBIDA`, o que un `GestorRed` con
   `kConexiones = 1` procese estrictamente en serie. Esta sobrecarga es
   imprescindible para los tests del Bloque 1 (construcción y
   validación) y del Bloque 2 (comportamiento individual de cada rol).

> **Consecuencia práctica.** El equipo **debe implementar ambas
> sobrecargas** y **respetar de manera estricta sus firmas** (idéntico
> número y tipo de parámetros, idénticas validaciones que lanzan
> `IllegalArgumentException`). No se permite añadir nuevas factorías,
> renombrarlas, ni introducir parámetros adicionales: los tests del
> profesor invocan `crear(...)` por reflexión a través del orquestador
> correspondiente y presuponen exactamente las dos firmas declaradas.

- **Tarea concreta del equipo.** Sustituir el cuerpo `TODO` de
  cada `crear(...)` para que devuelva una instancia de su clase
  `TareaXxx` (que sí escribe el equipo). El resto de la interfaz
  —métodos de contrato, factorías, validaciones documentadas en el
  Javadoc— permanece intacto.

### `mensajes/jms/Orquestador*.java`

- **Qué garantizan.** Cada orquestador encapsula el ciclo de vida
  homogéneo (`iniciar`, `terminar`, `esperarTerminacion`, `estaActivo`,
  `getEtiqueta`, `getEventos`) y el plan de mensajes de terminación
  asociado a cada rol, según se detalla en
  [diseno-orquestadores.md](diseno-orquestadores.md).
- **Por qué los tests dependen de ellos.** Toda la batería de
  evaluación interactúa con el sistema **únicamente** a través de la
  superficie pública de los orquestadores: arranca, termina y observa
  contadores y eventos por estos cinco objetos. La independencia entre
  orquestadores es además lo que permite verificar la
  *disponibilidad asíncrona* y la *robustez* mediante combinaciones de
  orden de arranque (Bloque 4 de la evaluación). Si el equipo modifica
  cualquiera de estas clases, los tests pueden seguir compilando pero
  observan un comportamiento distinto del previsto, y las garantías de
  terminación, eventos y conteo dejan de ser fiables.

### `src/test/java/.../utils/` (tests de `Serializacion` y `BrokerEmbebido`)

- **Qué garantizan.** Los tests del paquete `utils` ya entregados
  (`SerializacionPeticionTest`, `SerializacionRespuestaTest`,
  `SerializacionDestinosTest`) y la utilidad `BrokerEmbebido` permiten
  al alumno comprobar, **antes de empezar a programar**, que el
  entorno Java/Maven está bien configurado y que el cliente JMS
  funciona contra un broker en memoria.
- **Por qué importan para los tests propios del equipo.** El equipo
  reutilizará `BrokerEmbebido` en sus propios tests para evitar
  depender de Docker o del servidor de la asignatura. Su catálogo
  detallado figura en [tests-utils.md](tests-utils.md).

### Resumen práctico

| Fichero / paquete | El equipo lo modifica | Por qué los tests lo necesitan inalterado |
|---|---|---|
| `Constantes.java` | Sólo `NOMBRE_GRUPO` | Comparte enumerados y nombres de cola con los tests |
| `datos/Peticion`, `datos/Respuesta` | No | Definen la estructura de los mensajes serializados |
| `utils/Serializacion` | No | Es el formato JSON común a alumno y profesor |
| `tareas/*.java` (interfaces) | Sólo el cuerpo de `crear(...)` | Constituyen la interfaz pública que utilizan los orquestadores y los tests |
| `jms/Orquestador*` | No | Es la superficie pública de control y observación |
| `jms/PublicadorTerminacion` | No | Auxiliar interno del paquete `jms`; lo invocan los orquestadores en `terminar()` |
| `tareas/TareaXxx.java` | **Las escribe el equipo** | Aquí reside la lógica que se evalúa |

> **Síntesis.** El alumno implementa las cinco `TareaXxx`; el resto
> del código fuente constituye la *infraestructura compartida* que
> garantiza que los tests del profesor puedan evaluar y comparar
> distintas implementaciones bajo idénticas condiciones. Por ese
> motivo dicha infraestructura permanece cerrada.

---

## Lista de eventos por proceso y catálogo en `Constantes`

La evaluación automática se sustenta sobre dos piezas que conviene
entender bien antes de empezar a programar las `TareaXxx`: la
**lista local de eventos de cada proceso** y el **catálogo de eventos
declarado en `Constantes`**. Las dos están diseñadas para hacer que el
sistema, que internamente es un conjunto de procesos concurrentes que
no comparten memoria, pueda ser **observado por los tests sin
interferir en su ejecución**.

### Una lista de eventos por hilo (no compartida entre procesos)

El modelo de la práctica es **paso de mensajes entre procesos**. Cada
`TareaXxx` representa un proceso: vive en su propio hilo, gestiona su
propia `javax.jms.Connection` y su propia `javax.jms.Session`, y **no
comparte memoria con los demás procesos**. La consecuencia directa
sobre el registro de actividad es la siguiente:

- **Cada tarea mantiene su propia lista local de eventos**, declarada
  como `CopyOnWriteArrayList<String>`. Cliente, ServidorES y los tres
  gestores tienen, cada uno, su lista privada; **no existe una lista
  global**.
- **Sólo la propia tarea escribe en su lista**, dentro del hilo que
  ejecuta su `run()`. La lectura desde los tests se produce desde otro
  hilo (el del test) mientras la tarea sigue activa: por eso la lista
  es del tipo *copy-on-write*, que tolera lectura concurrente sin
  bloqueo y sin lanzar `ConcurrentModificationException`.
- **Los orquestadores mantienen, además, su propia lista de eventos**
  para registrar los hitos del ciclo de vida (`INICIO`, `TAREA_LANZADA`,
  `TERMINACION_INICIADA`, `FIN`). Tampoco se mezcla con las listas de
  las tareas: cada orquestador la expone con su propio `getEventos()`.
- En consecuencia, la verificación de propiedades inter-proceso (por
  ejemplo, *toda petición enviada por un cliente es procesada por
  algún gestor*) se hace **agregando las listas privadas** de los
  procesos implicados desde el código del test. La unión se produce
  sólo en el observador, nunca en el sistema observado: en el sistema
  real, la información viaja exclusivamente por las colas JMS.

> **Por qué importa.** Cualquier intento de centralizar el registro
> de eventos en una estructura compartida entre procesos —por ejemplo,
> una `List` estática a la que escriban todas las tareas— viola la
> hipótesis fundamental del modelo (memoria privada por proceso) y, lo
> que es peor para la evaluación, introduce contención y ordenaciones
> espurias que los tests interpretan como violaciones de invariantes.
> El esquema *una lista por hilo* no es una decoración: es la única
> forma de que cada proceso registre sus eventos con su propio reloj
> local y su propia perspectiva.

### Catálogo de eventos en `Constantes`: elementos públicos de observación

`Constantes` declara cuatro enumerados —`EventoCliente`,
`EventoServidor`, `EventoGestor` y `EventoOrquestador`— que **fijan
qué eventos puede emitir cada tipo de proceso, con qué parámetros y
con qué formato**. Este catálogo cumple tres funciones simultáneas:

1. **Son los elementos observables por los tests.** Los tests del
   profesor recorren las listas de eventos buscando cadenas con el
   prefijo que devuelve `EventoCliente.PETICION_ENVIADA.patron(idCliente)`,
   `EventoGestor.PETICION_PROCESADA.patron(Recurso.DISCO)`, etc. No
   existe otra forma de inspeccionar la actividad de las tareas: ni
   `System.out`, ni *logs*, ni instrumentación adicional.
2. **Es la guía de programación del alumno.** El alumno conoce **de
   antemano** qué eventos debe emitir y cuándo: cada bloque de la
   evaluación (Sección [Evaluación de la implementación](#evaluación-de-la-implementación))
   describe los escenarios y las propiedades que se comprueban sobre
   esos eventos. La traducción de cada hito del pseudocódigo de la
   Parte I a una llamada
   `eventos.add(EventoXxx.HITO.registrar(...))` debe ser directa.
3. **Es el contrato de coherencia entre código y tests.** Como tanto
   la `TareaXxx` del alumno como el test del profesor importan el
   mismo enumerado, no hay margen para discrepancias en el formato de
   las cadenas. Cualquier intento de añadir nuevos eventos al
   catálogo, renombrarlos o cambiar su orden de parámetros rompe ese
   contrato y, por tanto, deja la implementación fuera de la
   evaluación automática.

La correspondencia entre tipo de proceso y enumerado es la que
**el alumno debe interiorizar antes de implementar cada tarea**:

| Proceso (tarea) | Enumerado de eventos en `Constantes` | Eventos mínimos que debe emitir |
|---|---|---|
| `TareaCliente` | `EventoCliente` | `INICIO`, `PETICION_ENVIADA`, `RESPUESTA_RECIBIDA`, `FIN` |
| `TareaServidor` | `EventoServidor` | `INICIO`, `PETICION_ENRUTADA`, `PETICION_PROMOCIONADA` *(si la política lo contempla)*, `RESPUESTA_REENVIADA`, `FIN` |
| `TareaGestorDisco`, `TareaGestorImpresora`, `TareaGestorRed` | `EventoGestor` | `INICIO`, `PETICION_PROCESADA`, `FIN` |
| `OrquestadorXxx` *(ya implementado)* | `EventoOrquestador` | `INICIO`, `TAREA_LANZADA`, `TERMINACION_INICIADA`, `FIN` |

El detalle de los parámetros que acompañan a cada evento figura en la
sección [Catálogo de eventos](#catálogo-de-eventos) posterior, junto
con ejemplos concretos de uso desde el código de la tarea y desde el
código del test. Tres principios deben respetarse de manera estricta:

- **Toda actividad observable de un proceso debe registrarse en su
  lista local de eventos.**
- **El registro se realiza exclusivamente mediante
  `EventoXxx.HITO.registrar(...)`**, nunca mediante concatenación
  manual de cadenas.
- **La localización de eventos por parte del test se efectúa
  mediante `EventoXxx.HITO.patron(...)`** sobre la lista expuesta
  por `getEventos()`.

Esta secuencia —enumerado en `Constantes`, `registrar(...)` en la
tarea, `patron(...)` en el test— es la que garantiza la
reproducibilidad de la evaluación y la precisión de la
retroalimentación del profesor.

---

## Configuración del escenario

Toda la práctica se parametriza mediante las constantes declaradas en la
interfaz `Constantes` que se proporcionará en la rama `implementacion`. Este
principio de **punto de definición único** permite cambiar las condiciones
del escenario modificando un único fichero: el resto del código se adapta
automáticamente. Por ese motivo, **la implementación no debe contener
literales numéricos dispersos**; cada parámetro debe referenciarse por su
nombre simbólico. La presencia de literales se penalizará en la corrección.

La tabla siguiente resume los parámetros del **escenario de evaluación
estándar**. Los tiempos se expresan en segundos salvo indicación contraria.
Los tests unitarios y de integración pueden emplear valores distintos
mediante los parámetros de las factorías de las tareas.

| Constante | Valor | Significado |
|---|---|---|
| `NUM_CLIENTES` | 10 | Procesos cliente activos simultáneamente |
| `K_CONEXIONES` | 2 | Concurrencia máxima en el gestor de red |
| `DURACION_SIMULACION_MIN` | 3 | Duración de la simulación en minutos |
| `DURACION_SIMULACION_MS` | — | Duración derivada en milisegundos |
| `MIN_PETICIONES_CLIENTE` | 15 | Peticiones mínimas por cliente |
| `MAX_PETICIONES_CLIENTE` | 20 | Peticiones máximas por cliente |
| `ESPERA_MIN_CLIENTE_SEG` | 1 | Espera mínima entre peticiones del cliente |
| `ESPERA_MAX_CLIENTE_SEG` | 3 | Espera máxima entre peticiones del cliente |
| `TIEMPO_MAX_ALTA_SEG` | 4 | Tiempo máximo de respuesta aceptable para prioridad alta |
| `TIEMPO_MAX_NORMAL_SEG` | 10 | Tiempo máximo de respuesta aceptable para prioridad normal |
| `TIEMPO_MAX_BAJA_SEG` | 30 | Tiempo máximo de respuesta aceptable para prioridad baja |
| `MIN_BLOQUES` | 1 | Tamaño mínimo del dato (bloques) |
| `MAX_BLOQUES` | 8 | Tamaño máximo del dato (bloques) |
| `SERVICIO_MIN_LECTURA_SEG` | 2 | Tiempo mínimo de servicio para LECTURA de disco |
| `SERVICIO_MAX_LECTURA_SEG` | 3 | Tiempo máximo de servicio para LECTURA de disco |
| `SERVICIO_MIN_ESCRITURA_SEG` | 3 | Tiempo mínimo de servicio para ESCRITURA de disco |
| `SERVICIO_MAX_ESCRITURA_SEG` | 5 | Tiempo máximo de servicio para ESCRITURA de disco |
| `SERVICIO_MIN_IMPRESION_SEG` | 2 | Tiempo mínimo de servicio de impresión |
| `SERVICIO_MAX_IMPRESION_SEG` | 6 | Tiempo máximo de servicio de impresión |
| `SERVICIO_MIN_RED_SEG` | 1 | Tiempo mínimo de servicio de red |
| `SERVICIO_MAX_RED_SEG` | 4 | Tiempo máximo de servicio de red |

### Factor de escala temporal

Los tests necesitan ejecutar la simulación en pocos segundos. La
implementación debe aceptar un **factor de escala temporal** que multiplica
todos los tiempos de `sleep` de la simulación (tiempos de servicio de los
gestores, esperas entre peticiones de los clientes, duración total). Con
factor 1.0, los tiempos se aplican tal cual. Con factor 0.01, se reducen
dos órdenes de magnitud, permitiendo ejecuciones muy rápidas sin alterar la
lógica del sistema. Los tests utilizarán factores pequeños; la ejecución
con factor 1.0 corresponde al comportamiento real descrito en el
enunciado.

---

## Registro de eventos

La actividad de cada proceso se registra como una secuencia de **eventos**
con formato normalizado. Reglas comunes:

- Los formatos de evento están definidos como enumerados en `Constantes`.
  El equipo **no debe construir las cadenas de evento manualmente**: cada
  constante del enumerado ofrece un método `registrar(Object... args)` que
  genera la cadena completa con los parámetros indicados.
- Los tests utilizan los mismos enumerados para localizar y contar eventos
  mediante un método `patron(...)` que genera el prefijo de búsqueda
  correspondiente. Al compartir los enumerados entre implementación y
  tests, se elimina cualquier posibilidad de error por discrepancia en los
  formatos.
- El registro es el mecanismo principal de verificación: los tests
  comprueban que cada proceso emite los eventos esperados en el orden
  correcto, que los contadores expuestos por las interfaces son coherentes
  con el número de eventos registrados y que ningún evento aparece fuera
  de contexto.

### Catálogo de eventos

El catálogo está cerrado en `Constantes` y se reparte en cuatro
enumerados:

Cada enumerado distingue **eventos de ejecución correcta** (los que
reflejan el funcionamiento esperado del proceso) y **eventos
anómalos** (los que recogen entradas incorrectas o inesperadas que
la tarea ha tolerado sin finalizar de forma anómala). Los eventos
anómalos constituyen la base sobre la que se verifica la
**robustez** de cada rol en los escenarios individuales del
Bloque 2: el test introduce deliberadamente datos espurios y
comprueba que la tarea emite el evento adecuado y continúa
procesando el resto del flujo.

`EventoCliente` — eventos del proceso `Cliente` (uno por id).

| Evento | Tipo | Parámetros |
|---|---|---|
| `INICIO` | ejecución correcta | idCliente, peticionesObjetivo |
| `PETICION_ENVIADA` | ejecución correcta | idCliente, idPeticion, recurso, operacion, prioridad, tamBloques |
| `RESPUESTA_RECIBIDA` | ejecución correcta | idCliente, idPeticion, recurso, vencida, tiempoTotalMs |
| `RESPUESTA_DESCARTADA` | anómalo | idCliente, idPeticion, motivo (respuesta espuria: id desconocido o duplicado, recurso no coincidente, etc.) |
| `MENSAJE_INVALIDO` | anómalo | idCliente, motivo (mensaje malformado en el buzón privado: JSON inválido, tipo JMS inesperado, enumerado desconocido) |
| `FIN` | ejecución correcta | idCliente, enviadas, recibidas, vencidas |

`EventoServidor` — eventos del `ServidorES`.

| Evento | Tipo | Parámetros |
|---|---|---|
| `INICIO` | ejecución correcta | — |
| `PETICION_ENRUTADA` | ejecución correcta | idPeticion, prioridad, recurso, idCliente |
| `PETICION_PROMOCIONADA` | ejecución correcta | idPeticion, prioridad, recurso, idCliente |
| `RESPUESTA_REENVIADA` | ejecución correcta | idPeticion, idCliente, recurso, vencida, tiempoTotalMs |
| `PETICION_DESCARTADA` | anómalo | idPeticion, motivo (petición no enrutable: recurso desconocido, idCliente fuera de rango, etc.) |
| `RESPUESTA_DESCARTADA` | anómalo | idPeticion, recurso, motivo (respuesta sin antecedente conocido en el buzón compartido) |
| `MENSAJE_INVALIDO` | anómalo | cola, motivo (mensaje malformado en cualquiera de las colas observadas por el `select`) |
| `FIN` | ejecución correcta | peticionesEnrutadas, respuestasReenviadas, vencidas |

`EventoGestor` — eventos compartidos por los tres gestores; el primer
parámetro identifica el recurso.

| Evento | Tipo | Parámetros |
|---|---|---|
| `INICIO` | ejecución correcta | recurso |
| `PETICION_PROCESADA` | ejecución correcta | recurso, idPeticion, operacion, tiempoServicioMs |
| `PETICION_DESCARTADA` | anómalo | recurso, idPeticion, motivo (operación incompatible, recurso de la petición distinto del propio, parámetros fuera de rango) |
| `MENSAJE_INVALIDO` | anómalo | recurso, motivo (mensaje malformado en la cola del recurso) |
| `FIN` | ejecución correcta | recurso, peticionesProcesadas |

`EventoOrquestador` — eventos de los cinco orquestadores; el primer
parámetro es la *etiqueta* del orquestador (`CLIENTES`, `SERVIDOR`,
`GESTOR-DISCO`, `GESTOR-IMPRESORA`, `GESTOR-RED`).

| Evento | Parámetros |
|---|---|
| `INICIO` | etiqueta |
| `TAREA_LANZADA` | etiqueta, idTarea |
| `TERMINACION_INICIADA` | etiqueta |
| `FIN` | etiqueta, tareasCompletadas |

### Cómo registrar y cómo buscar

```java
// Registrar (en el código de la tarea)
eventos.add(EventoCliente.PETICION_ENVIADA.registrar(
        idCliente, idPeticion, recurso, operacion, prioridad, tamBloques));

// Localizar (en un test)
long enviadas = eventos.stream()
        .filter(e -> e.contains(
                EventoCliente.PETICION_ENVIADA.patron(idCliente)))
        .count();

// Contar todos los eventos PETICION_PROCESADA del gestor de disco
long procesadas = eventos.stream()
        .filter(e -> e.contains(
                EventoGestor.PETICION_PROCESADA.patron(Recurso.DISCO)))
        .count();
```

---

## Evaluación de la implementación

La calificación de esta parte combina una **evaluación automática mediante
tests JUnit (80 %)** y una **evaluación manual del estilo de programación
(20 %)**.

### Cómo se calcula la nota final

La nota final de la implementación se obtiene como la **suma de la nota
de cada uno de los cuatro bloques** de la evaluación automática
(15 % + 25 % + 35 % + 25 % = 80 %), **ajustada con las penalizaciones
de estilo** descritas en el apartado [Evaluación de estilo de
programación (20 %)](#evaluación-de-estilo-de-programación-20-) (hasta
−20 % sobre la nota final).

**Los bloques son independientes, no incrementales.** Cada bloque cubre
una propiedad distinta del sistema (construcción, comportamiento por
rol, integración, robustez) y cada uno se puntúa por separado. Esto
tiene dos consecuencias importantes:

1. **Para obtener la nota de un bloque hay que superar TODOS sus
   escenarios**, no basta con aprobar la mayoría: si uno solo de los
   tests del bloque falla, el bloque entero queda a 0 % y no hay
   puntuación parcial dentro del bloque.
2. **No es necesario aprobar los bloques en orden.** El equipo puede,
   por ejemplo, obtener el Bloque 2 sin haber superado todos los tests
   del Bloque 1. Cada bloque puntúa por sí mismo y los porcentajes se
   suman al final.

> En consecuencia, la estrategia recomendada consiste en garantizar
> primero el correcto funcionamiento de cada rol en aislamiento
> (Bloques 1 y 2), abordar a continuación la integración (Bloque 3)
> y, por último, reforzar la robustez exigida en el Bloque 4. Un
> bloque que aprueba el 95 % de sus tests obtiene la misma
> calificación que un bloque que no aprueba ninguno: cero por
> ciento.

### Evaluación automática mediante tests (80 %)

Los tests se organizan en cuatro bloques **independientes** que cubren
propiedades distintas del sistema. No se proporcionan al equipo, pero a
continuación se describe en detalle qué se prueba en cada bloque, qué
propiedad debe satisfacer la implementación y qué escenarios concretos
puede reproducir el equipo en sus tests propios. La puntuación se
otorga por bloques completos: un bloque sólo puntúa si **todos** sus
tests pasan, y la nota final es la suma del porcentaje de los bloques
superados, ajustada por estilo.

> Para la suite de tests del profesor se utilizan tres niveles de
> repetición —análogos a los de la Práctica 1— que el equipo puede
> reproducir en sus tests propios:
> `REPETICIONES = 10` para los tests deterministas con hilos del Bloque 2
> y para el Bloque 3, `REPETICIONES_ROBUSTEZ = 25` para el Bloque 4 y
> `REPETICIONES_ESTRES = 30` para los escenarios de carga máxima.

#### Bloque 1 — Construcción y validación (15 %)

Tests deterministas y ejecutados una sola vez. Verifican el contrato de
los métodos factoría de las cinco interfaces.

- Los métodos `Cliente.crear(...)`, `Servidor.crear(...)`,
  `GestorDisco.crear(...)`, `GestorImpresora.crear(...)` y
  `GestorRed.crear(...)` rechazan con `IllegalArgumentException`:
  identificadores de cliente negativos, URL de broker `null` o vacía,
  factor de tiempo no positivo, número de peticiones no positivo,
  `kConexiones` no positivo, etc.
- Cada tarea recién creada expone los contadores a cero
  (`getPeticionesEnviadas`, `getRespuestasRecibidas`, `getRespuestasVencidas`,
  `getPeticionesEnrutadas`, `getRespuestasReenviadas`,
  `getPeticionesProcesadas`) y `haEjecutado()` devuelve `false`.
- Tras invocar el constructor, ninguna conexión JMS queda abierta: la
  conexión se crea y se cierra dentro del ciclo de vida de `run()`.

Los records `Peticion` y `Respuesta` y la utilidad `Serializacion` ya
disponen de tests propios bajo
`src/test/java/es/ujaen/ssccdd2026/mensajes/utils/`; el equipo debe
ejecutarlos antes de empezar para confirmar que su entorno funciona.

#### Bloque 2 — Comportamiento individual de cada rol (25 %)

Verifica que cada rol funciona correctamente cuando los demás
interlocutores se sustituyen por productores o consumidores sintéticos
incluidos por el test. Los tests se repiten varias veces (`REPETICIONES`)
y llevan `@Timeout` para detectar interbloqueos.

Cada escenario combina dos tipos de verificación:

1. **Ejecución correcta** — la tarea procesa adecuadamente la
   entrada esperada y emite los eventos correspondientes
   (`PETICION_ENVIADA`, `PETICION_ENRUTADA`, `PETICION_PROCESADA`,
   `RESPUESTA_*`, `FIN`, etc.) en el orden y la cantidad previstos.
2. **Robustez** — el test introduce deliberadamente entradas
   anómalas (respuestas espurias, peticiones no enrutables, mensajes
   malformados) y verifica que la tarea emite el evento anómalo
   adecuado (`RESPUESTA_DESCARTADA`, `PETICION_DESCARTADA`,
   `MENSAJE_INVALIDO`) y **continúa procesando el resto del flujo
   sin finalizar de forma anómala ni perder mensajes válidos**.

- **Cliente.** Lanzado en solitario con su orquestador
  (`OrquestadorClientes` con `numClientes = 1`), publica peticiones en
  los buzones `colaPeticionesAlta/Normal/Baja` y queda bloqueado en
  `colaRespuestasCliente(id)`. El test simula al servidor leyendo la
  petición y reescribiendo una `Respuesta` correspondiente.
  - *Ejecución correcta.* Número exacto de eventos `PETICION_ENVIADA`
    (= peticionesObjetivo), número exacto de `RESPUESTA_RECIBIDA`,
    evento `FIN` final con el resumen coherente con los contadores y,
    sobre la petición publicada, que la prioridad coincide con el
    buzón.
  - *Robustez.* El test inyecta en `colaRespuestasCliente(id)` una
    `Respuesta` con `idPeticion` desconocido, una segunda copia de
    una respuesta ya recibida y un `BytesMessage` (no `TextMessage`).
    Se comprueba que aparecen los eventos `RESPUESTA_DESCARTADA`
    (con motivos «id_desconocido» / «duplicado» / etc.) y
    `MENSAJE_INVALIDO`, que el cliente sigue esperando la respuesta
    legítima y que `getRespuestasRecibidas()` cuenta sólo las
    válidas.
- **ServidorES.** Lanzado en solitario con `OrquestadorServidor`. El
  test incluye `Peticion` en los tres buzones de prioridad y publica
  `Respuesta` en `colaRespuestasServidor`.
  - *Ejecución correcta.* Ordena las peticiones según la política
    anti-inanición diseñada (eventos `PETICION_ENRUTADA` en el orden
    correcto frente a una secuencia de entrada controlada), envía
    cada `Peticion` enrutada al buzón del recurso adecuado, sella
    `vencida = true` cuando el tiempo total supera el umbral de la
    prioridad y reenvía la respuesta al buzón privado correcto.
  - *Robustez.* El test inyecta peticiones con campos fuera de rango
    (idCliente negativo, recurso `null`), respuestas en
    `colaRespuestasServidor` con `idPeticion` que el ServidorES
    nunca enrutó, y mensajes malformados en cada una de las colas
    observadas. Se comprueba que aparecen los eventos
    `PETICION_DESCARTADA`, `RESPUESTA_DESCARTADA` y
    `MENSAJE_INVALIDO` con sus motivos, y que el bucle del `select`
    sigue atendiendo el resto de mensajes legítimos.
- **GestorDisco.** Lanzado en solitario con `OrquestadorGestorDisco`.
  El test incluye peticiones de `LECTURA` y `ESCRITURA` y consume las
  respuestas del buzón `colaRespuestasServidor`.
  - *Ejecución correcta.* Varias `LECTURA` se procesan en paralelo (los
    `INICIO`/`PETICION_PROCESADA` se intercalan), una `ESCRITURA`
    excluye a cualquier otra operación, el tiempo de servicio se
    encuentra dentro del rango `[SERVICIO_MIN_*, SERVICIO_MAX_*]`
    aplicado al factor de tiempo y cada respuesta se emite con
    `vencida = false`.
  - *Robustez.* El test inyecta una `Peticion` con
    `recurso != DISCO`, otra con `operacion = IMPRESION`, y un
    mensaje malformado. Se comprueba que aparecen
    `PETICION_DESCARTADA` y `MENSAJE_INVALIDO`, y que las peticiones
    correctas siguen procesándose con la misma exclusión
    `LECTURA`/`ESCRITURA`.
- **GestorImpresora.** Análogo.
  - *Ejecución correcta.* Procesamiento estrictamente FIFO (los eventos
    `PETICION_PROCESADA` aparecen en el mismo orden que las
    peticiones incluidas) y nunca hay dos en curso a la vez.
  - *Robustez.* El test inyecta peticiones con `recurso` distinto de
    `IMPRESORA` y mensajes malformados intercalados. Se verifica que
    `PETICION_DESCARTADA` y `MENSAJE_INVALIDO` aparecen sin alterar
    el orden FIFO de las peticiones legítimas.
- **GestorRed.** Análogo, parametrizado con `kConexiones`.
  - *Ejecución correcta.* En cualquier instante el número de peticiones
    simultáneamente en proceso no supera `kConexiones` (una forma
    sencilla es contar los eventos `INICIO`/`FIN` por id de petición
    y comprobar que el delta nunca supera la cota).
  - *Robustez.* El test inyecta peticiones con tamaño de bloque
    fuera de rango y mensajes malformados. Se verifica que la cuota
    de `kConexiones` sigue respetada con las peticiones válidas y
    que aparecen los eventos `PETICION_DESCARTADA` y
    `MENSAJE_INVALIDO` correspondientes.

En todos los casos, una validación cruzada eventos ↔ contadores expuestos
por la interfaz (`getPeticionesEnviadas() == nº de eventos
PETICION_ENVIADA`, etc.) detecta implementaciones que fabrican eventos
sin ejecutar la lógica real.

#### Bloque 3 — Integración completa (35 %)

Verifica el comportamiento del sistema con los `NUM_CLIENTES` clientes,
el `ServidorES` y los tres gestores ejecutándose simultáneamente contra
un broker real. Cada uno se arranca a través de su orquestador. Todos los
tests se repiten múltiples veces (`@RepeatedTest(REPETICIONES)`) y llevan
`@Timeout` para detectar interbloqueos.

Estructura típica del test (esqueleto):

```java
double factor = 0.05;  // simulación acelerada

OrquestadorServidor oServ      = OrquestadorServidor.crear(factor);
OrquestadorGestorDisco oDisco  = OrquestadorGestorDisco.crear(factor);
OrquestadorGestorImpresora oImp = OrquestadorGestorImpresora.crear(factor);
OrquestadorGestorRed oRed      = OrquestadorGestorRed.crear(factor);
OrquestadorClientes oCli       = OrquestadorClientes.crear(factor);

oServ.iniciar();
oDisco.iniciar();
oImp.iniciar();
oRed.iniciar();
oCli.iniciar();

assertTrue(oCli.esperarTerminacion(60_000L));
oServ.terminar(); oDisco.terminar(); oImp.terminar(); oRed.terminar();
assertTrue(oServ.esperarTerminacion(15_000L));
assertTrue(oDisco.esperarTerminacion(15_000L));
assertTrue(oImp.esperarTerminacion(15_000L));
assertTrue(oRed.esperarTerminacion(15_000L));
```

Propiedades que se verifican sobre las listas de eventos y los
contadores:

- **Entrega completa.** Para cada cliente,
  `getPeticionesEnviadas() == getRespuestasRecibidas() ==
  getPeticionesObjetivo()`, y la suma sobre todos los clientes coincide
  con `OrquestadorServidor.getServidor().getPeticionesEnrutadas()` y
  con `getRespuestasReenviadas()`.
- **Centralización.** Toda `RESPUESTA_RECIBIDA` por un cliente
  `i` tiene como antecedente un `PETICION_ENVIADA` del mismo `i`
  con el mismo `idPeticion`. No existen pares cliente↔gestor que
  intercambien mensajes sin pasar por el servidor (no aparecen
  `PETICION_PROCESADA` con un `idPeticion` que no haya pasado antes
  por `PETICION_ENRUTADA`).
- **Conservación entre roles.** Para cada `idPeticion`, hay
  exactamente un `PETICION_ENVIADA`, un `PETICION_ENRUTADA`, un
  `PETICION_PROCESADA` y un `RESPUESTA_REENVIADA` y un
  `RESPUESTA_RECIBIDA`, en ese orden temporal estricto.
- **Ausencia de inanición.** En un escenario con carga alta continuada
  de prioridad alta, también aparecen eventos `PETICION_ENRUTADA` con
  `prioridad == NORMAL` y `prioridad == BAJA`; ningún cliente termina
  sin recibir todas sus respuestas.
- **Detección de vencimientos.** Para cada respuesta cuyo
  `tiempoTotalMs` registrado supere el umbral de su prioridad
  (`TIEMPO_MAX_*_SEG`) escalado por el factor, el evento
  `RESPUESTA_RECIBIDA` correspondiente trae `vencida=true`; en el resto
  trae `vencida=false`.
- **Terminación ordenada.** Tras `esperarTerminacion(...)` con un
  plazo razonable, los cinco orquestadores devuelven `true`,
  `estaActivo()` devuelve `false`, todas las conexiones JMS se han
  cerrado y aparecen los eventos `FIN` esperados en cada lista.

#### Bloque 4 — Estrés y casos límite (25 %)

Verifica la robustez del sistema con configuraciones distintas a la del
escenario estándar. Los tests se repiten con
`@RepeatedTest(REPETICIONES_ROBUSTEZ)` o
`@RepeatedTest(REPETICIONES_ESTRES)` cuando hay carga elevada.

- **Configuraciones mínimas y máximas.** Un solo cliente
  (`OrquestadorClientes.crear(url, factor, 1)`); muchos clientes (10–15);
  `kConexiones` muy pequeño (1) o muy grande (8); ventanas de tiempo
  máximo estrictas (factor que las haga casi inalcanzables) o laxas.
- **Carga concentrada en una prioridad.** Todos los clientes emiten
  únicamente prioridad alta, o únicamente prioridad baja. Sigue
  cumpliéndose entrega completa, ausencia de inanición y detección de
  vencimientos correcta.
- **Carga concentrada en un recurso.** Todos los clientes dirigen sus
  peticiones al mismo gestor. Los demás gestores no quedan bloqueados ni
  contaminan la cola compartida de respuestas.
- **Disponibilidad asíncrona.** Los orquestadores se inician en orden
  arbitrario:
  1. Lanzar `OrquestadorClientes` antes que el resto: las peticiones se
     acumulan en los buzones de prioridad y, al levantar el servidor y
     los gestores, el sistema converge igual que en el caso ordenado.
  2. Lanzar el `OrquestadorServidor` antes que los gestores: el servidor
     enruta peticiones a colas cuyo consumidor aún no existe; los
     mensajes quedan retenidos por el broker hasta que el gestor
     correspondiente arranca.
  3. Lanzar uno de los gestores con varios segundos de retraso respecto
     al resto: las peticiones de su recurso esperan en la cola sin
     pérdida; los demás recursos siguen funcionando con normalidad.
- **Resiliencia frente a retrasos.** Un gestor con factor de tiempo
  artificialmente más lento que los demás provoca vencimientos en
  algunas respuestas pero no detiene la simulación; las respuestas
  siguen llegando a los clientes.
- **Ausencia de excepciones no capturadas.** Se instala un
  `Thread.UncaughtExceptionHandler` antes de iniciar los orquestadores;
  al final de la ejecución, la lista de excepciones registradas por el
  manejador está vacía.

### Evaluación de estilo de programación (20 %)

Además de la evaluación automática, la implementación se revisa atendiendo
al estilo y la calidad del código. Esta evaluación puede restar hasta un
20 % de la calificación de la implementación.

**Nomenclatura y legibilidad.** Los nombres de clases, métodos y variables
son descriptivos y siguen las convenciones de Java (camelCase para métodos
y variables, PascalCase para clases, `MAYUSCULAS_CON_GUION_BAJO` para
constantes). El código utiliza las constantes simbólicas de `Constantes` en
lugar de literales numéricos, y los enumerados de evento en lugar de
construir cadenas manualmente. Los comentarios se reservan para explicar
decisiones no obvias, especialmente las relativas a la coordinación entre
procesos por paso de mensajes.

**Estructura y organización.** El código está organizado en métodos con
responsabilidad clara, según la modularización exigida en la sección
[Restricciones de la implementación](#restricciones-de-la-implementación).
Los métodos excesivamente largos que mezclan la lógica del problema con
la gestión de JMS se penalizan. Se valora la separación entre las fases
del ciclo de vida (inicio, bucle principal, terminación) en métodos
independientes, reflejando la estructura del diseño.

**Uso correcto del paso de mensajes.** Más allá de que los tests pasen, se
valora que el uso del paso de mensajes sea limpio y correcto: primitivas
`send`/`receive` encapsuladas, ausencia de variables compartidas entre
procesos, terminación por el patrón diseñado y no por interrupción, y
ausencia de espera activa.

**Gestión de recursos JMS.** La apertura y cierre de conexiones, sesiones,
productores y consumidores sigue el patrón `try-with-resources` siempre que
sea aplicable. Las sesiones no se comparten entre hilos. La conexión al
broker se cierra limpiamente al finalizar la simulación.

**Gestión de excepciones.** El manejo de `JMSException` e
`InterruptedException` es correcto: se restaura el estado de interrupción
del hilo cuando procede en lugar de silenciar la excepción, y los recursos
JMS se liberan adecuadamente incluso en situaciones excepcionales.

**Ausencia de malas prácticas.** Se penalizan la espera activa, el uso de
`Thread.sleep` como mecanismo de sincronización (en lugar del bloqueo
natural de `receive`), la salida por consola, la creación de hilos fuera
de los mecanismos previstos y la presencia de código muerto.

#### Tabla de penalizaciones por incumplimiento de buenas prácticas

Las penalizaciones se aplican sobre el 20 % asignado a la evaluación de
estilo. Son **acumulativas** —cada incumplimiento se descuenta una vez
por categoría— y, en conjunto, no pueden superar ese 20 %. La columna
*Descuento* indica el porcentaje absoluto que se resta de la nota final
de la implementación.

| Categoría | Incumplimiento concreto | Descuento |
|---|---|---|
| Modularización | Una `TareaXxx` con un único `run()` extenso que no se descompone en métodos privados con responsabilidad única (apertura de recursos, bucle principal, cierre, decisiones de lógica) | hasta −5 % |
| Modularización | Las primitivas JMS (`send`, `receive`, `receiveNoWait`) aparecen dispersas en el código en lugar de encapsuladas en métodos auxiliares con nombre descriptivo | hasta −2 % |
| Constantes | Presencia de literales numéricos o de cadena en lugar de las constantes simbólicas de `Constantes` (excepto los valores universalmente evidentes `0`, `1`, `-1`, `""`, `true`, `false`) | hasta −3 % |
| Constantes | Construcción manual de los formatos de evento (concatenación de cadenas) en lugar de usar `EventoXxx.HITO.registrar(...)` | hasta −3 % |
| Concurrencia | Uso de espera activa (bucles de `receiveNoWait()`, `Thread.sleep` como mecanismo de sincronización en lugar del bloqueo natural de `receive`) | hasta −5 % |
| Concurrencia | Variables compartidas entre procesos principales o cualquier mecanismo de coordinación inter-proceso distinto de las colas JMS | hasta −5 % |
| Concurrencia | Terminación mediante `Thread.interrupt()` u otros mecanismos en lugar del patrón de mensaje de terminación diseñado | hasta −3 % |
| Recursos JMS | Conexiones, sesiones, productores o consumidores que no se cierran al terminar la tarea o que se comparten entre hilos | hasta −3 % |
| Recursos JMS | No se aplica `try-with-resources` (o un `finally` equivalente) cuando es posible | hasta −2 % |
| Excepciones | `InterruptedException` silenciada sin restaurar el estado de interrupción del hilo cuando procede | hasta −2 % |
| Excepciones | `JMSException` capturada y descartada sin acción visible (registro en eventos, propagación o cierre de recursos) | hasta −2 % |
| Limpieza | Salida por `System.out` o `System.err` durante la simulación | hasta −3 % |
| Limpieza | Código muerto, métodos no utilizados, *imports* no usados, comentarios `TODO` sin resolver | hasta −2 % |
| Limpieza | Creación de hilos fuera de los mecanismos previstos (orquestador y `ExecutorService` interno de cada proceso) | hasta −2 % |
| Trazabilidad | La implementación no es trazable al pseudocódigo de la Parte I (las guardas, las ramas del `select`, la política anti-inanición o el patrón de terminación no son reconocibles en el código) | hasta −5 % |
| Nomenclatura | Nombres de clases, métodos y variables que no respetan las convenciones de Java o que no son descriptivos | hasta −2 % |

> **Nota.** La trazabilidad con el diseño de la Parte I no sólo se
> evalúa como criterio de estilo: si la implementación no guarda
> concordancia alguna con el análisis y diseño entregado (ni con sus
> correcciones documentadas), la entrega de implementación **no será
> evaluable**, según se indica en la sección
> [Instrucciones de trabajo](#instrucciones-de-trabajo). La penalización
> de la tabla se aplica en los casos intermedios, en los que la
> coherencia es parcial pero claramente mejorable.

---

## Recomendación: tests propios del equipo

Los tests JUnit que se utilizarán para la evaluación no se proporcionan al
equipo. Se recomienda escribir tests propios siguiendo el mismo patrón que
los del profesor, utilizando como guía las propiedades descritas en cada
bloque. El proyecto ya incluye:

- Tests del paquete `utils` que validan `Serializacion` con `Peticion`,
  `Respuesta` y todos los destinos JMS de la práctica
  (`SerializacionPeticionTest`, `SerializacionRespuestaTest`,
  `SerializacionDestinosTest`). Su catálogo completo se documenta en
  [tests-utils.md](tests-utils.md). El equipo debe ejecutarlos con
  `mvn test` antes de empezar para confirmar que el entorno Java/Maven
  está bien configurado.
- Una utilidad `BrokerEmbebido` (en `src/test/java/.../utils/`) que
  arranca un broker ActiveMQ embebido en memoria, sin dependencia de
  Docker. El equipo puede reutilizarla en sus tests propios para
  verificar las `TareaXxx` sin levantar el broker local.
- Una utilidad `EscenariosDeterministas` (en
  `src/test/java/.../utils/`) que ofrece un catálogo cerrado de
  configuraciones predefinidas (`CargaCliente`, `AforoRed`),
  *datasets* de peticiones equilibradas, ráfagas para anti-inanición,
  mezclas LECTURA/ESCRITURA para disco, secuencias FIFO para
  impresora y cargas anómalas para los tests de robustez. Permite al
  equipo escribir tests deterministas sobre sus `TareaXxx` con el
  mismo vocabulario que utiliza la batería de evaluación del profesor.
  Su guía de uso completa figura en
  [escenarios-deterministas.md](escenarios-deterministas.md).

Antes de la entrega, conviene comprobar como mínimo que:

- Los cinco orquestadores se inician y terminan correctamente con el
  broker local arrancado por Docker (escenario A) y con el servidor de
  entrega (escenario D).
- Para cada cliente, `getPeticionesEnviadas() == getRespuestasRecibidas() ==
  getPeticionesObjetivo()`.
- Las peticiones de prioridad baja también se atienden cuando hay flujo
  continuo de peticiones de prioridad alta (no inanición).
- Las peticiones cuyo tiempo total supera el umbral de su prioridad se
  contabilizan como vencidas y aparecen como tal en el evento
  `RESPUESTA_RECIBIDA` del cliente.
- Al finalizar, todos los orquestadores devuelven `true` en
  `esperarTerminacion(...)` con un plazo razonable, no quedan hilos
  vivos ni conexiones JMS abiertas, y aparecen los eventos `FIN`
  esperados en cada lista.
- La implementación se comporta igual con el broker local y con el
  servidor de la asignatura (configuración fija del profesor): el código
  entregado no depende de la configuración del broker y trata los
  buzones como colas de capacidad ilimitada.
- El `select` del `ServidorES` (sea cual sea el mecanismo Java elegido
  para implementarlo) respeta las ramas, las guardas y la regla de
  desambiguación definidas en la Parte I.
- Los elementos del código base proporcionado (records de mensaje,
  utilidades de serialización, interfaces y orquestadores) se usan tal
  como se entregan, sin modificaciones.

Para escribir los tests, consultad los esqueletos sugeridos en
[diseno-orquestadores.md](diseno-orquestadores.md) (Sección 6.3 — test de
integración completa, Sección 6.4 — test de robustez).

---

## Entrega

La implementación se entregará subiendo el código a la rama
`implementacion` del repositorio compartido en
`http://suleiman.ujaen.es:8011` y realizando la entrega obligatoria en
PLATEA con el enlace al repositorio, tal como se describe al inicio de
este documento. Antes de hacer *merge* de la rama personal a
`implementacion`, verificad:

- `Constantes.NOMBRE_GRUPO` apunta a un identificador único de la pareja.
- `Constantes.URL_BROKER` apunta a `URL_BROKER_REMOTO`
  (`tcp://sinbad2.ujaen.es:8030`).
- `mvn test` pasa con la configuración de la entrega.
- Las cinco clases `TareaXxx` están en `mensajes/tareas/` y las factorías
  de las interfaces ya no lanzan `UnsupportedOperationException`.
- Ningún proceso escribe en `System.out` ni `System.err`.
- No se han modificado los ficheros de los paquetes `jms/`, `datos/`,
  `utils/` ni el resto de `Constantes`.

El código se someterá a detección de copias, y un porcentaje de
coincidencia superior al 10 % tendrá como consecuencia la no evaluación
de la práctica.
