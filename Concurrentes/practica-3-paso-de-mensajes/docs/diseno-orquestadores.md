# Diseño de la infraestructura de implementación y guía de validación

> Este documento acompaña a la rama `implementacion`. Describe la
> estructura del código base proporcionado por el profesorado, las
> piezas que el equipo debe completar y el procedimiento concreto
> para validar la solución contra un broker real (escenario A) y
> contra el servidor de la asignatura `sinbad2.ujaen.es:8030`
> (escenario D).

---

## 1. Mapa del proyecto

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

### Reparto de responsabilidades

| Capa | Estado | Quién la mantiene |
|---|---|---|
| `Constantes` | Cerrada salvo el campo `NOMBRE_GRUPO`, que cada equipo personaliza | Profesor / Equipo (sólo `NOMBRE_GRUPO`) |
| `datos/Peticion`, `datos/Respuesta` | Cerradas — fijadas en la Sección 2.1 del análisis | Profesor |
| `utils/Serializacion` | Cerrada — encapsula la serialización JSON sobre `TextMessage` | Profesor |
| `tareas/*` | Interfaces con factorías `crear()` que lanzan `UnsupportedOperationException` | Equipo (escribe `TareaCliente`, `TareaServidor`, etc.) |
| `jms/Orquestador*` | Clases finales completamente implementadas | Profesor |

---

## 2. Identificación del grupo: `NOMBRE_GRUPO`

Todos los destinos JMS de la práctica se prefijan con el campo
`NOMBRE_GRUPO` declarado al inicio de `Constantes`:

```java
String NOMBRE_GRUPO = "grupo-anonimo";
```

**El equipo debe sustituir este valor** por un identificador único
(por ejemplo, `"ssccdd-2026-G07"` o `"garcia-lopez"`). El nombre
debe ser ASCII sin espacios; se admiten letras, dígitos, puntos,
guiones y subrayados.

A partir de ese momento, todas las colas del sistema viven bajo el
prefijo del grupo:

| Cola lógica | Nombre real |
|---|---|
| Peticiones alta | `<grupo>.buzon.peticiones.alta` |
| Peticiones normal | `<grupo>.buzon.peticiones.normal` |
| Peticiones baja | `<grupo>.buzon.peticiones.baja` |
| Recurso disco | `<grupo>.buzon.recurso.disco` |
| Recurso impresora | `<grupo>.buzon.recurso.impresora` |
| Recurso red | `<grupo>.buzon.recurso.red` |
| Respuestas servidor | `<grupo>.buzon.respuestas.servidor` |
| Respuestas cliente *id* | `<grupo>.buzon.respuestas.cliente.<id>` |

`Constantes` ofrece métodos `colaPeticionesAlta()`, `colaRecursoDisco()`,
`colaRespuestasCliente(id)`, etc. **El código de las tareas debe
construir las colas exclusivamente a través de estos métodos**, no
mediante concatenación manual de literales: así, cuando el alumno
cambia el `NOMBRE_GRUPO` en una sola línea, todo el sistema usa de
forma coherente las nuevas colas y nunca colisiona con las de otros
equipos en el broker compartido.

> **Atención.** El profesorado pedirá durante la corrección que
> `NOMBRE_GRUPO` apunte a un valor único de la pareja antes de
> ejecutar los tests contra `sinbad2.ujaen.es:8030`.

---

## 3. Trabajo del equipo: clases `TareaXxx`

El equipo debe crear cinco clases con visibilidad de paquete
(*package-private*) en `es.ujaen.ssccdd2026.mensajes.tareas`, cada
una implementando la interfaz correspondiente y expuesta mediante
la factoría `crear()` de la interfaz:

| Interfaz | Clase a escribir | Sustituir el `TODO` de |
|---|---|---|
| `Cliente` | `TareaCliente` | `Cliente.crear(...)` |
| `Servidor` | `TareaServidor` | `Servidor.crear(...)` |
| `GestorDisco` | `TareaGestorDisco` | `GestorDisco.crear(...)` |
| `GestorImpresora` | `TareaGestorImpresora` | `GestorImpresora.crear(...)` |
| `GestorRed` | `TareaGestorRed` | `GestorRed.crear(...)` |

Cada `TareaXxx` debe:

1. Implementar `Runnable` y, en su `run()`, ejecutar el ciclo de
   vida descrito en la Sección 3 del análisis y diseño. La
   correspondencia entre pseudocódigo y código Java es el principal
   criterio de coherencia entre la Parte I y la Parte II.
2. Gestionar su propia `javax.jms.Connection` y su propia
   `javax.jms.Session`. Las sesiones no se comparten entre hilos.
3. Distinguir mensajes ordinarios (`tipo == NORMAL`) y mensajes de
   terminación (`tipo == TERMINACION`). Al recibir un mensaje de
   terminación, la tarea debe iniciar su finalización ordenada y
   emitir el evento `FIN` correspondiente.
4. Registrar todos los eventos significativos en una
   `CopyOnWriteArrayList<String>` interna, utilizando los formatos
   de `Constantes.EventoCliente`, `EventoServidor` o `EventoGestor`
   según el rol. **Nunca** escribir en `System.out` ni `System.err`.
5. Exponer los contadores y referencias declarados en la interfaz
   (`getPeticionesEnviadas()`, `getRespuestasReenviadas()`, …).

> **Aviso — La lista de eventos es individual de cada tarea.**
> Cada instancia de `TareaXxx` debe declarar **su propia**
> `CopyOnWriteArrayList<String>` como atributo de instancia (no
> estático). **Las listas no se comparten entre tareas, ni siquiera
> entre tareas del mismo tipo**: cuando `OrquestadorClientes` lanza
> los `NUM_CLIENTES` clientes, cada `TareaCliente` mantiene su lista
> privada y la expone por su propio `getEventos()`; lo mismo aplica al
> resto de roles. Esto es coherente con el modelo de paso de mensajes
> de la práctica —memoria privada por proceso— y es lo que permite a
> los tests reconstruir el comportamiento del sistema agregando las
> listas individuales sin introducir contención artificial entre
> hilos. Cualquier intento de centralizar el registro en un atributo
> `static` o en una colección compartida entre tareas se considera
> una violación del modelo y se penaliza en la evaluación de estilo
> (apartado *Concurrencia* del documento de implementación).

---

## 4. Construcción de tareas con datos definidos para tests deterministas

Los Bloques 1 y 2 de la evaluación, así como una parte del Bloque 4
(robustez con configuraciones extremas), son **tests deterministas**:
imponen al sistema una entrada conocida y comparan la salida observable
(eventos y contadores) con un resultado esperado **exacto**. Para que
esta clase de pruebas sea posible, las cinco interfaces de
`mensajes/tareas/` declaran una **segunda factoría** —además de la
factoría aleatoria que usa el escenario por defecto— en la que el test
fija explícitamente los parámetros que controlan el volumen o la
concurrencia del experimento. Este apartado documenta el patrón de
construcción que el equipo debe respetar al implementar las
`TareaXxx`.

### 4.1 Las dos factorías de cada interfaz

Cada interfaz `Cliente`, `Servidor`, `GestorDisco`, `GestorImpresora`
y `GestorRed` declara dos sobrecargas estáticas de `crear(...)`. Sus
firmas y propósito son los siguientes:

| Interfaz | Factoría aleatoria (uso general) | Factoría con datos definidos (tests deterministas) |
|---|---|---|
| `Cliente` | `crear(int id, String urlBroker, double factorTiempo)` — `numPeticiones` se sortea en `[MIN_PETICIONES_CLIENTE, MAX_PETICIONES_CLIENTE]` | `crear(int id, String urlBroker, double factorTiempo, int numPeticiones)` — `numPeticiones` fijo |
| `Servidor` | `crear(String urlBroker, double factorTiempo)` | (única factoría — el `ServidorES` no tiene parámetros de carga) |
| `GestorDisco` | `crear(String urlBroker, double factorTiempo)` | (única factoría — la concurrencia interna entre lecturas y la exclusión con escritura es estructural, no parametrizable) |
| `GestorImpresora` | `crear(String urlBroker, double factorTiempo)` | (única factoría — el procesamiento es FIFO y serie por construcción) |
| `GestorRed` | `crear(String urlBroker, double factorTiempo)` — `kConexiones` toma `Constantes.K_CONEXIONES` | `crear(String urlBroker, double factorTiempo, int kConexiones)` — aforo fijo |

**Reglas que el equipo debe cumplir al implementar ambas sobrecargas:**

1. **Mismas validaciones, mismas excepciones.** Las dos sobrecargas
   validan los mismos invariantes (URL no nula ni vacía, factor
   positivo, identificadores no negativos, números de peticiones o
   `kConexiones` estrictamente positivos) y lanzan
   `IllegalArgumentException` con un mensaje descriptivo. El Bloque 1
   se apoya exactamente en este contrato.
2. **La factoría con datos definidos no introduce comportamiento
   nuevo**, sólo elimina el azar. Los tests asumen que una
   `TareaCliente` con `numPeticiones = 7` se comporta exactamente
   como una `TareaCliente` aleatoria a la que el azar le hubiera
   asignado 7 peticiones: mismo orden de eventos, misma forma de
   `INICIO`/`PETICION_ENVIADA`/`RESPUESTA_RECIBIDA`/`FIN`, mismas
   guardas internas. La factoría parametrizada **no** debe activar
   modos de depuración, registros adicionales ni rutas distintas en
   el código.
3. **Reproducibilidad temporal.** Los tiempos de servicio y de espera
   siguen sorteándose en sus rangos `[SERVICIO_MIN_*, SERVICIO_MAX_*]`,
   `[ESPERA_MIN_CLIENTE_SEG, ESPERA_MAX_CLIENTE_SEG]`, etc., y
   escalándose con `factorTiempo`. Los tests deterministas no
   comprueban el tiempo exacto, sino que cae dentro del rango
   correcto y que el número de eventos coincide con lo previsto.
4. **Sin parámetros adicionales.** No se permite añadir nuevas
   sobrecargas, nuevos parámetros ni nuevas factorías de tipo
   *builder* o *fluent*: los tests del profesor invocan
   exactamente las firmas declaradas en la interfaz.

### 4.2 Cómo se incorpora esa configuración a los tests

Los tests deterministas no instancian las `TareaXxx` directamente
—siguen siendo *package-private*—; las construyen siempre a través
del **orquestador correspondiente**, que admite a su vez una sobrecarga
de `crear(...)` con la configuración explícita. Tres ejemplos de uso
con la suite del profesor:

```java
// Bloque 1 — un único cliente con 7 peticiones exactas
OrquestadorClientes oCli = OrquestadorClientes.crear(
        Constantes.URL_BROKER, factor, /* numClientes = */ 1);

// Bloque 2 — GestorRed con aforo K=1 (verifica serialización estricta)
OrquestadorGestorRed oRed = OrquestadorGestorRed.crear(
        Constantes.URL_BROKER, factor, /* kConexiones = */ 1);

// Bloque 4 — escenario con muchos clientes y aforo amplio
OrquestadorClientes oCli = OrquestadorClientes.crear(
        Constantes.URL_BROKER, factor, /* numClientes = */ 12);
OrquestadorGestorRed oRed = OrquestadorGestorRed.crear(
        Constantes.URL_BROKER, factor, /* kConexiones = */ 8);
```

Estos orquestadores reciben los parámetros explícitos y, en su
constructor, **propagan al `crear(...)` parametrizado de la
interfaz** los valores que controlan el experimento. La cadena de
construcción es:

```
test  →  OrquestadorXxx.crear(url, factor, parámetro)  →
        new OrquestadorXxx(url, factor, parámetro)     →
        Xxx.crear(... , parámetro)                     →
        new TareaXxx(... , parámetro)
```

Cualquier interrupción de esta cadena —por ejemplo, ignorar el
parámetro en la `TareaXxx` y tomar el valor de `Constantes` o de un
sorteo— hace que el test deje de ser determinista y, por tanto, que
el bloque entero quede a 0 % (recuérdese que para puntuar un bloque
hay que superar **todos** sus tests).

### 4.3 Correspondencia entre escenarios de evaluación y datos de entrada

La sección [Evaluación de la implementación](../docs/implementacion.md#evaluación-de-la-implementación)
del documento de implementación describe los escenarios concretos
que se ejecutan en cada bloque. La traducción a parámetros de las
factorías es la siguiente:

| Bloque | Escenario representativo | Factoría / parámetro fijado |
|---|---|---|
| 1 — Construcción y validación | Validación del contrato `crear(...)` con valores límite | Sobrecargas con argumentos válidos e inválidos (todas las firmas) |
| 2 — Cliente | Cliente único con número exacto de peticiones | `Cliente.crear(id, url, factor, numPeticiones)` con `numPeticiones` fijo |
| 2 — ServidorES | Política anti-inanición con secuencia de prioridades controlada | `Servidor.crear(url, factor)` + inclusión manual de `Peticion` |
| 2 — GestorDisco | Mezcla `LECTURA`/`ESCRITURA` con orden controlado | `GestorDisco.crear(url, factor)` + inclusión manual |
| 2 — GestorImpresora | FIFO estricto sobre secuencia conocida | `GestorImpresora.crear(url, factor)` + inclusión manual |
| 2 — GestorRed | Aforo `kConexiones = 1` (serie) y `kConexiones = K` (paralelo controlado) | `GestorRed.crear(url, factor, kConexiones)` con `kConexiones` fijo |
| 3 — Integración | Sistema completo con `NUM_CLIENTES` clientes | Orquestadores con sus factorías por defecto |
| 4 — Estrés y robustez | Configuraciones extremas (1 cliente, 12 clientes, K=1, K=8) | Sobrecargas explícitas de los orquestadores y de las interfaces |

**Idea clave.** El equipo no escribe los tests deterministas del
profesor, pero **sí debe garantizar que sus `TareaXxx` admiten ser
configuradas de forma determinista** a través de las factorías
parametrizadas declaradas en las interfaces. Esa es la condición
imprescindible para que los Bloques 1, 2 y la rama determinista del 4
puedan medir el comportamiento del sistema con la precisión que
requiere la evaluación automática.

---

## 5. Orquestadores: cómo se usan en los tests

El paquete `jms/` contiene un orquestador independiente para cada
tipo de tarea. Cada orquestador:

- Es una **clase final ya implementada**: el equipo no debe
  modificarla ni reimplementar su lógica.
- Tiene su propio `ExecutorService` y un ciclo de vida común
  declarado en la interfaz base `Orquestador`:
  - `iniciar()` crea el `ExecutorService` y lanza las tareas.
  - `terminar()` dispara la terminación ordenada (envía las
    mensajes de terminación a las colas correspondientes).
  - `esperarTerminacion(timeoutMs)` bloquea hasta que el
    `ExecutorService` cierra o se agota el plazo indicado.
  - `estaActivo()`, `getEtiqueta()`, `getEventos()` para
    inspección desde tests.
- Ofrece accesores específicos a las tareas que gestiona
  (`getClientes()`, `getServidor()`, `getGestorDisco()`, …) para
  consultar contadores y eventos individuales.

### 5.1 Plan de mensajes de terminación

| Orquestador | Cola(s) destino |
|---|---|
| `OrquestadorClientes` | *No envía mensajes de terminación*: los clientes terminan al completar sus peticiones objetivo |
| `OrquestadorServidor` | `colaPeticionesAlta()`, `colaPeticionesNormal()`, `colaPeticionesBaja()` y `colaRespuestasServidor()` |
| `OrquestadorGestorDisco` | `colaRecursoDisco()` |
| `OrquestadorGestorImpresora` | `colaRecursoImpresora()` |
| `OrquestadorGestorRed` | `colaRecursoRed()` |

El diseño de terminación del equipo debe ser coherente con este
plan. Concretamente, **cada `TareaXxx` debe distinguir un mensaje
ordinario de un mensaje de terminación por el campo `tipo`** y, al
recibir `TERMINACION`, ejecutar su salida ordenada.

### 5.2 Independencia entre orquestadores

Los cinco orquestadores son completamente independientes. Esa es la
razón de existir de este diseño: permitir que los tests verifiquen,
mediante combinaciones de orden de arranque, dos propiedades
estructurales del sistema:

1. **Disponibilidad asíncrona.** El sistema debe converger al
   régimen estable independientemente del orden y el momento en
   que cada orquestador llame a `iniciar()`. Por ejemplo: lanzar
   los clientes antes que el servidor (las peticiones quedan
   acumuladas en los buzones JMS hasta que el servidor crea sus
   consumidores), o levantar un gestor cuando ya hay peticiones
   esperando en su cola.
2. **Robustez.** El sistema debe seguir funcionando frente a
   demoras de cualquier proceso. Un gestor que tarda en arrancar
   no debe provocar pérdidas de mensajes; un servidor que se
   reinicia (parada y nuevo `iniciar()` en otro orquestador)
   reanuda el procesamiento sin que los clientes pierdan
   respuestas, gracias a la persistencia del broker.

---

## 6. Procedimiento de validación

### 6.1 Escenario A — Broker local (Docker)

1. Arrancar el broker local: `docker compose up -d` desde la raíz.
2. Verificar `Constantes`:
   - `NOMBRE_GRUPO` con un valor único del equipo.
   - `URL_BROKER = URL_BROKER_LOCAL`.
3. Implementar las cinco `TareaXxx` y comprobar que `mvn test`
   pasa los tests propios del equipo.
4. Inspeccionar la consola web del broker
   (`http://localhost:8161`) para ver las colas con el prefijo del
   grupo y los mensajes que las atraviesan.

### 6.2 Escenario D — Servidor de la asignatura

1. Cambiar `Constantes.URL_BROKER` a `URL_BROKER_REMOTO`
   (`tcp://sinbad2.ujaen.es:8030`).
2. Confirmar que `NOMBRE_GRUPO` sigue siendo único de la pareja.
3. Volver a ejecutar la suite de tests propia: deben pasar igual
   que contra el broker local. Si fallan sólo en el escenario D,
   el código depende de configuración local del broker o de
   tiempos demasiado ajustados.
4. **Antes de la entrega**, dejar el repositorio con
   `URL_BROKER = URL_BROKER_REMOTO`.

### 6.3 Esqueleto de un test de integración

Aunque los tests del profesor no se entregan, esta plantilla cubre
las propiedades del bloque 3 del documento de implementación:

```java
@Test
void integracionCompleta_escenarioPorDefecto() throws InterruptedException {
    double factor = 0.05;  // simulación acelerada para los tests

    // 1. Crear los cinco orquestadores
    OrquestadorServidor oServidor       = OrquestadorServidor.crear(factor);
    OrquestadorGestorDisco oDisco       = OrquestadorGestorDisco.crear(factor);
    OrquestadorGestorImpresora oImpr    = OrquestadorGestorImpresora.crear(factor);
    OrquestadorGestorRed oRed           = OrquestadorGestorRed.crear(factor);
    OrquestadorClientes oClientes       = OrquestadorClientes.crear(factor);

    // 2. Iniciarlos en cualquier orden — los buzones JMS retienen
    //    los mensajes mientras los receptores no estén disponibles.
    oClientes.iniciar();          // arrancan ya y empiezan a publicar
    oServidor.iniciar();
    oDisco.iniciar();
    oImpr.iniciar();
    oRed.iniciar();

    // 3. Esperar a que los clientes completen sus peticiones
    boolean clientesCerrados =
            oClientes.esperarTerminacion(60_000L);
    assertTrue(clientesCerrados, "Los clientes no terminaron a tiempo");

    // 4. Disparar la terminación de los demás procesos
    oServidor.terminar();
    oDisco.terminar();
    oImpr.terminar();
    oRed.terminar();

    assertTrue(oServidor.esperarTerminacion(15_000L));
    assertTrue(oDisco.esperarTerminacion(15_000L));
    assertTrue(oImpr.esperarTerminacion(15_000L));
    assertTrue(oRed.esperarTerminacion(15_000L));

    // 5. Verificar invariantes
    int enviadas = oClientes.getClientes().stream()
            .mapToInt(Cliente::getPeticionesEnviadas).sum();
    int recibidas = oClientes.getClientes().stream()
            .mapToInt(Cliente::getRespuestasRecibidas).sum();
    assertEquals(enviadas, recibidas,
            "Toda petición debe recibir respuesta");
    assertEquals(enviadas, oServidor.getServidor().getPeticionesEnrutadas());
}
```

### 6.4 Esqueleto de un test de robustez

```java
@Test
void clientesArrancanAntesQueElServidor() throws InterruptedException {
    double factor = 0.05;

    OrquestadorClientes oClientes = OrquestadorClientes.crear(factor);
    OrquestadorServidor oServidor = OrquestadorServidor.crear(factor);
    OrquestadorGestorDisco oDisco = OrquestadorGestorDisco.crear(factor);
    OrquestadorGestorImpresora oImpr = OrquestadorGestorImpresora.crear(factor);
    OrquestadorGestorRed oRed = OrquestadorGestorRed.crear(factor);

    // Los clientes arrancan primero y empiezan a publicar peticiones
    // que se acumulan en los buzones de prioridad.
    oClientes.iniciar();
    Thread.sleep(2_000L);   // dejar que se acumulen mensajes

    // El resto del sistema arranca tarde: nada debe perderse.
    oServidor.iniciar();
    oDisco.iniciar();
    oImpr.iniciar();
    oRed.iniciar();

    // ... resto del test idéntico al de integración completa.
}
```

---

## 7. Lista de comprobación previa a la entrega

- [ ] `Constantes.NOMBRE_GRUPO` es único y descriptivo de la pareja.
- [ ] `Constantes.URL_BROKER` apunta a `URL_BROKER_REMOTO`.
- [ ] `mvn test` pasa con `URL_BROKER_LOCAL` y con `URL_BROKER_REMOTO`.
- [ ] Las cinco `TareaXxx` están en `tareas/` y las factorías de las
      interfaces ya no lanzan `UnsupportedOperationException`.
- [ ] Ningún proceso escribe en `System.out` ni `System.err`.
- [ ] No se han modificado los ficheros del paquete `jms/`,
      `datos/`, `utils/` ni el resto de `Constantes`.
- [ ] La terminación es coherente con el plan de mensajes de
      terminación de la Sección 5.1: las `TareaXxx` consumen
      `TipoMensaje.TERMINACION`
      por las colas indicadas y proceden a salir ordenadamente.
