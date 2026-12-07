# Tests del paquete `utils` — Catálogo de escenarios

> Este documento describe los tests JUnit que validan la utilidad
> {@link es.ujaen.ssccdd2026.mensajes.utils.Serializacion} y su
> interacción con los destinos JMS de la práctica. Su objetivo es
> que el alumno entienda qué se está probando, por qué cada caso
> aporta confianza y cómo escribir nuevos tests con el mismo patrón
> al implementar las clases `TareaXxx`.

---

## 1. Estructura general

Los tests viven en
`src/test/java/es/ujaen/ssccdd2026/mensajes/utils/` y se organizan
en cuatro ficheros:

| Fichero | Tests | Objeto bajo prueba |
|---|---|---|
| `BrokerEmbebido.java` | — (utilidad) | Broker ActiveMQ embebido en memoria |
| `SerializacionPeticionTest.java` | 19 | `Serializacion` ↔ `Peticion` |
| `SerializacionRespuestaTest.java` | 13 | `Serializacion` ↔ `Respuesta` |
| `SerializacionDestinosTest.java` | 10 | Mensajes sobre cada destino real |

Para ejecutarlos: `mvn test`. No requieren Docker, ni el broker
local, ni conectividad con `sinbad2.ujaen.es:8030`: los tests
arrancan su propio broker en memoria.

### Patrón común

- Todos los tests arrancan un **broker embebido** mediante
  `BrokerEmbebido` (transporte `vm://` privado, no persistente, sin
  JMX). Es el mismo cliente ActiveMQ que el alumno empleará en la
  práctica, pero apuntando a un broker volátil.
- Cada clase de tests sigue el ciclo de vida JUnit `PER_CLASS`:
  abre conexión y sesión JMS en `@BeforeAll` y las cierra en
  `@AfterAll`, igual que harán las `TareaXxx`.
- Los nombres de método siguen la convención
  `accionOnEscenario_resultadoEsperado` y se completan con
  `@DisplayName` legible para el alumno.

---

## 2. `BrokerEmbebido` — pieza de soporte

No es un test sino una utilidad reutilizable. Arranca un
`BrokerService` con identificador único por instancia (`test-broker-N`),
expone una URL `vm://` y permite crear conexiones JMS ya iniciadas.

**Por qué existe.** Permite que cualquier test del proyecto se
ejecute sin levantar un Docker ni depender del servidor de la
asignatura. El alumno puede reutilizar esta clase tal cual cuando
escriba tests para sus propias `TareaXxx`.

**Cómo se usa.**

```java
try (BrokerEmbebido b = new BrokerEmbebido();
     Connection c = b.nuevaConexionIniciada()) {
    Session s = c.createSession(false, Session.AUTO_ACKNOWLEDGE);
    // ... mismo código JMS que en producción ...
}
```

---

## 3. `SerializacionPeticionTest` — 19 escenarios

Verifica que el ciclo `Peticion` → JSON → `TextMessage` → JMS →
`TextMessage` → JSON → `Peticion` preserva todos los campos del
record. Es el contrato que sostiene la comunicación cliente →
ServidorES → gestores.

### 3.1 Escenarios tipo (5 tests)

Casos que reflejan el uso normal durante la simulación.

| Test | Qué comprueba |
|---|---|
| `peticionOrdinaria_idaYVuelta_preservaTodosLosCampos` | Que los **ocho campos** de `Peticion` sobreviven al ciclo completo. Es la garantía mínima del contrato. |
| `peticionOrdinaria_paraCadaPrioridad_idaYVueltaCorrecta` | Test paramétrico (`@EnumSource`) que repite el ciclo con `ALTA`, `NORMAL` y `BAJA`. Si añades una prioridad nueva, sólo falla la combinación afectada. |
| `peticionOrdinaria_paraCadaOperacion_idaYVueltaCorrecta` | Test paramétrico para las cuatro operaciones, asociando cada una a su recurso natural. Refleja lo que envía el cliente realmente. |

### 3.2 Escenarios límite (8 tests)

Valores extremos, mensajes especiales y entradas atípicas que el
alumno se encontrará en producción al menos una vez.

| Test | Qué comprueba | Por qué importa |
|---|---|---|
| `peticionOrdinaria_instanteConNanos_seConserva` | El campo `instanteEnvio` con resolución de nanosegundos no se redondea. | La detección de vencimientos depende de tiempos exactos cuando el factor de tiempo es muy pequeño. |
| `peticionTerminacion_idaYVuelta_mantieneTipoTerminacion` | El mensaje de terminación (`Peticion.terminacion()`) atraviesa la cola con `tipo == TERMINACION`. | Si esto fallara, los gestores y el ServidorES nunca recibirían la señal de cierre. |
| `peticionOrdinaria_desdeJsonLiteral_seDeserializaCorrectamente` | Una cadena JSON construida manualmente se deserializa en una `Peticion` válida. | Los tests de corrección del profesor incluyen mensajes así; el formato debe ser estable. |
| `peticionOrdinaria_aJson_devuelveCadenaCompacta` | `aJson` produce una cadena sin saltos de línea. | Útil para inspeccionar mensajes en la consola web del broker durante la depuración. |
| `colaVacia_receiveNoWait_devuelveNull` | `receiveNoWait()` sobre cola vacía devuelve `null`. | Documenta el contrato JMS: nunca llamar a `aPeticion(null)`. |
| `peticionOrdinaria_tamBloquesExtremos_seConservan` | `tamBloques = 0` y `tamBloques = Integer.MAX_VALUE` se transmiten correctamente. | Los rangos de configuración pueden cambiar en escenarios de estrés. |

### 3.3 Escenarios incorrectos (5 tests)

Entradas inválidas que la utilidad y los records deben rechazar
explícitamente, para que el alumno diagnostique fallos en cuestión
de segundos.

| Test | Cómo falla la entrada |
|---|---|
| `aPeticion_jsonMalformado_lanzaIllegalArgumentException` | Cadena que no es JSON válido. |
| `aPeticion_enumeradoDesconocido_lanzaIllegalArgumentException` | Recurso `"DISCO_RAPIDO"` que no existe en el enumerado. |
| `aPeticion_bytesMessage_lanzaIllegalArgumentException` | Recibido un `BytesMessage` cuando se esperaba `TextMessage`. |
| `peticionOrdinaria_idNegativo_lanzaIllegalArgumentException` | Validación del constructor canónico. |
| `peticionOrdinaria_tamBloquesNegativo_lanzaIllegalArgumentException` | Validación del constructor canónico. |

---

## 4. `SerializacionRespuestaTest` — 13 escenarios

Verifica el ciclo equivalente para `Respuesta`, con énfasis en el
campo `vencida` (que el ServidorES fija mediante
`conVencida(boolean)` antes de reenviar) y en `tiempoServicio` (que
el gestor mide al procesar la petición).

### 4.1 Escenarios tipo (2 tests)

| Test | Qué comprueba |
|---|---|
| `respuestaOrdinaria_idaYVuelta_preservaTodosLosCampos` | Los ocho campos de `Respuesta` se conservan al pasar por la cola. |
| `respuestaOrdinaria_paraCadaRecurso_idaYVueltaCorrecta` | Test paramétrico por recurso, asegurando que cualquier gestor produce respuestas serializables. |

### 4.2 Escenarios límite (5 tests)

| Test | Qué comprueba | Por qué importa |
|---|---|---|
| `respuesta_marcadaVencidaPorElServidor_idaYVueltaCorrecta` | El método `conVencida(true)` produce una nueva respuesta inmutable, serializable y con el indicador fijado. | Es el patrón que utiliza el ServidorES al detectar un vencimiento. |
| `respuestaOrdinaria_tiempoServicioCero_seConserva` | `Duration.ZERO` es válido y se transmite. | Aparece en simulaciones aceleradas con factor de tiempo muy pequeño. |
| `respuestaOrdinaria_tiempoServicioMillis_sePreserva` | `Duration.ofMillis(1234)` se conserva sin pérdida. | Es la unidad típica de servicio. |
| `respuestaTerminacion_idaYVuelta_mantieneTipoTerminacion` | El mensaje de terminación de `Respuesta` viaja con `tipo == TERMINACION` y `vencida == false`. | Lo utiliza el orquestador del servidor sobre la cola de respuestas del servidor. |
| `respuestaOrdinaria_desdeJsonLiteral_seDeserializaCorrectamente` | Deserializa correctamente un JSON literal con `tiempoServicio: "PT2.5S"` y `vencida: true`. | Documenta el formato exacto que usan los tests del profesor. |

### 4.3 Escenarios incorrectos (4 tests)

| Test | Cómo falla la entrada |
|---|---|
| `aRespuesta_jsonMalformado_lanzaIllegalArgumentException` | JSON inválido. |
| `respuestaOrdinaria_tiempoServicioNegativo_lanzaIllegalArgumentException` | `Duration` negativa. |
| `respuestaOrdinaria_recursoNull_lanzaIllegalArgumentException` | `recurso == null` en respuesta ordinaria. |
| `respuesta_tipoNull_lanzaIllegalArgumentException` | `tipo == null`. |

---

## 5. `SerializacionDestinosTest` — 10 escenarios

Verifica que **cada destino JMS de la práctica** —construido con
los métodos estáticos de `Constantes`— funciona correctamente con
el tipo de mensaje que circula por él. Es la prueba puente entre
los tests de unidad anteriores y los tests de integración que el
equipo escribirá.

### 5.1 Comprobaciones del nombrado (2 tests)

| Test | Qué comprueba |
|---|---|
| `todasLasColas_llevanPrefijoDelGrupo` | Las ocho colas conocidas y dos buzones privados de cliente empiezan por `Constantes.prefijoGrupo()`. Garantiza que cambiar `NOMBRE_GRUPO` aísla por completo al equipo en el broker compartido. |
| `colaRespuestasCliente_dependeDelIdentificador` | Dos identificadores distintos producen nombres de cola distintos (cada cliente recibe sus respuestas por su buzón). |

### 5.2 Escenarios tipo por destino (4 tests)

Cada test recorre una familia de colas reales y comprueba el
mensaje natural que circula por ellas.

| Test | Familia de colas | Mensaje |
|---|---|---|
| `colasDePrioridad_transportanPeticiones` | `colaPeticionesAlta/Normal/Baja` | `Peticion` con la prioridad correspondiente |
| `colasDeRecurso_transportanPeticiones` | `colaRecursoDisco/Impresora/Red` | `Peticion` enrutada por el ServidorES |
| `colaRespuestasServidor_transportaRespuestasDeLosGestores` | `colaRespuestasServidor` | `Respuesta` de los tres gestores |
| `colasRespuestasCliente_aislanRespuestasPorIdentificador` | `colaRespuestasCliente(0)` y `colaRespuestasCliente(1)` | `Respuesta` aislada por buzón de cliente |

### 5.3 Escenarios límite (2 tests)

| Test | Qué comprueba |
|---|---|
| `pildoraPeticion_atraviesaTodasLasColasDePeticion` | El mensaje de terminación de `Peticion.terminacion()` viaja por las **seis colas de petición** (tres de prioridad y tres de recurso) sin alterarse. Es la base para que cualquier orquestador pueda disparar la terminación de su tarea. |
| `pildoraRespuesta_atraviesaColaRespuestasServidor` | El mensaje de terminación de `Respuesta.terminacion()` viaja por la cola compartida de respuestas. Lo utiliza el orquestador del servidor para liberar la rama de respuestas del `select`. |
| `rafaga_cincuentaPeticiones_seEntreganEnOrdenFifo` | El broker entrega 50 peticiones en orden FIFO, lo que es imprescindible para que la política anti-inanición y la detección de vencimientos sean reproducibles. |

### 5.4 Escenarios incorrectos (1 test)

| Test | Qué comprueba |
|---|---|
| `aRespuesta_recibiendoPeticion_lanzaIllegalArgumentException` | Si un consumidor lee `aRespuesta(...)` sobre un mensaje que en realidad contiene una `Peticion`, la utilidad falla con `IllegalArgumentException`. Evita que el alumno mezcle tipos de mensaje cruzados entre colas. |

---

## 6. Cómo ampliar el catálogo

Cuando el equipo añada sus `TareaXxx`, conviene escribir tests
adicionales en este mismo paquete o en un paquete paralelo de
tests de tarea. Recomendaciones:

1. **Reutilizar `BrokerEmbebido`** — evita la dependencia de
   Docker en entornos de integración continua y permite ejecutar
   la batería de tests en cualquier máquina con Java + Maven.
2. **Mantener la nomenclatura de los tests** —
   `accionOnEscenario_resultadoEsperado` con `@DisplayName`
   descriptivo en español.
3. **Cubrir explícitamente los tres niveles** (tipo, límite,
   incorrecto) para cada nueva clase: limitarse a los casos
   correctos esconde regresiones.
4. **Verificar invariantes contables** —
   `peticiones_enviadas == respuestas_recibidas`,
   `vencidas <= recibidas`, etc.— en lugar de comparar listas
   completas. Los tests robustos no dependen del orden interno.
5. **Sustituir esperas activas por `consumidor.receive(timeoutMs)`**
   con un plazo breve pero distinto de cero, y considerar fallido
   el test si la llamada devuelve `null`.

Con esa disciplina, los tests del equipo cubrirán las propiedades
del bloque 3 (integración completa) y del bloque 4 (estrés y casos
límite) descritas en `docs/implementacion.md`.
