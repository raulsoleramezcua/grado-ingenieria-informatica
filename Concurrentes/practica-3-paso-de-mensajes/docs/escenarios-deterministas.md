# Escenarios deterministas — Guía de uso de `EscenariosDeterministas`

> Este documento describe la utilidad
> `es.ujaen.ssccdd2026.mensajes.utils.EscenariosDeterministas`,
> disponible en `src/test/java/`. Su finalidad es que el alumno pueda
> escribir tests deterministas sobre sus implementaciones de
> `TareaXxx` con un vocabulario común al que utilizará el profesor en
> la batería de evaluación.

---

## 1. Por qué existe esta utilidad y por qué hay varios escenarios por rol

Los Bloques 1 y 2 de la evaluación —y la rama determinista del
Bloque 4— se basan en **tests deterministas**: el test fija una
configuración exacta de la tarea, le inyecta una secuencia conocida
de mensajes y comprueba que aparecen un número exacto de eventos en
un orden previsible. Este tipo de pruebas es indispensable para:

- Verificar la **corrección estructural** de cada rol en aislamiento
  (número exacto de `PETICION_ENVIADA`, exclusión de `LECTURA` y
  `ESCRITURA` en disco, FIFO estricto en impresora, cuota de
  `kConexiones` en red, etc.).
- Verificar la **robustez** frente a entradas anómalas: respuestas
  espurias, peticiones no enrutables, mensajes malformados.

**Por qué hay varias variantes por rol.** Si la utilidad ofreciera
un único escenario fijo por rol, el alumno podría —deliberada o
accidentalmente— afinar su implementación a ese caso concreto y
romperla ante cualquier otra entrada. Por eso el catálogo expone
**múltiples escenarios alternativos** para cada rol: la batería de
evaluación elige cuál se ejecuta y rota entre repeticiones, así que
la implementación correcta debe superar **todos** los escenarios del
enumerado correspondiente, no solamente uno.

Para que esos tests sean reproducibles entre el equipo y el
profesor, hace falta un catálogo cerrado y compartido. La utilidad
`EscenariosDeterministas` cumple ese papel: **es el banco de
configuraciones y datos de prueba** sobre el que ambos lados —alumno
y profesor— construyen los tests.

---

## 2. Estructura de la utilidad

`EscenariosDeterministas` es una clase final, no instanciable, con
miembros estáticos. Vive en
`src/test/java/es/ujaen/ssccdd2026/mensajes/utils/` para que sólo
sea visible desde el código de tests. Se organiza en seis bloques:

| Bloque | Contenido |
|---|---|
| 1 | Enumerados de configuración de tareas: `CargaCliente`, `AforoRed` |
| 2 | Métodos `crearXxx(...)` que devuelven una tarea con escenario predefinido |
| 3 | Enumerado `EscenarioServidor` y método `peticionesServidor(...)` |
| 4 | Enumerado `EscenarioDisco` y método `peticionesDisco(...)` |
| 5 | Enumerado `EscenarioImpresora` y método `peticionesImpresora(...)` |
| 6 | Enumerado `EscenarioRed` y método `peticionesRed(...)` |
| 7 | Datasets para tests de robustez: `CargasMalformadas`, `respuestaEspuria(...)`, `peticionRecursoIncorrecto(...)` |

---

## 3. Configuración de tareas

### 3.1 Catálogo de cargas para `Cliente`

```java
Cliente cliente = EscenariosDeterministas.crearCliente(
        urlBroker, /* idCliente = */ 0, factor,
        EscenariosDeterministas.CargaCliente.MEDIA);
```

| Constante | `numPeticiones` | Uso típico |
|---|---|---|
| `CargaCliente.UNITARIA` | 1 | Depuración paso a paso |
| `CargaCliente.MINIMA` | 2 | Tests rápidos de orden de eventos |
| `CargaCliente.LIGERA` | 3 | Verificación básica de bucle de cliente |
| `CargaCliente.REDUCIDA` | 5 | Test de coherencia de contadores |
| `CargaCliente.MEDIA` | 10 | Test de integración corto |
| `CargaCliente.AMPLIA` | `MIN_PETICIONES_CLIENTE` (15) | Test de carga sostenida |
| `CargaCliente.MAXIMA` | `MAX_PETICIONES_CLIENTE` (20) | Cota superior del enunciado |

### 3.2 Catálogo de aforos para `GestorRed`

```java
GestorRed red = EscenariosDeterministas.crearGestorRed(
        urlBroker, factor, EscenariosDeterministas.AforoRed.SERIE);
```

| Constante | `kConexiones` | Uso típico |
|---|---|---|
| `AforoRed.SERIE` | 1 | Verificar serialización estricta |
| `AforoRed.DUAL` | 2 | Equivalente al escenario por defecto |
| `AforoRed.TRIPLE` | 3 | Concurrencia moderada |
| `AforoRed.MEDIA` | 4 | Concurrencia intermedia |
| `AforoRed.ELEVADA` | 6 | Concurrencia alta |
| `AforoRed.AMPLIA` | 8 | Concurrencia máxima |

### 3.3 Resto de roles

`Servidor`, `GestorDisco` y `GestorImpresora` no se parametrizan en
la construcción: su comportamiento queda determinado por la
secuencia de mensajes que el test inyecta en sus colas. Se
construyen con la sobrecarga simple:

```java
Servidor servidor    = EscenariosDeterministas.crearServidor(urlBroker, factor);
GestorDisco disco    = EscenariosDeterministas.crearGestorDisco(urlBroker, factor);
GestorImpresora impr = EscenariosDeterministas.crearGestorImpresora(urlBroker, factor);
```

---

## 4. Catálogos de datasets de peticiones

Cada test determinista alimenta una cola con una **secuencia
conocida** de `Peticion`. Los métodos `peticionesXxx(...)` devuelven
listas inmutables con identificadores correlativos a partir de
`idPeticionInicial`, lo que permite fabricar fácilmente la
`Respuesta` simétrica con `respuestaPara(...)`.

### 4.1 `EscenarioServidor` — flujos para el ServidorES

```java
List<Peticion> entradas = EscenariosDeterministas.peticionesServidor(
        idCliente, idPeticionInicial,
        EscenariosDeterministas.EscenarioServidor.ANTI_INANICION_ALTA);
```

| Constante | Composición | Propiedad que verifica |
|---|---|---|
| `EQUILIBRADO` | 3 ALTA + 3 NORMAL + 3 BAJA, una por recurso | Enrutamiento básico |
| `ALTA_DOMINANTE` | 8 ALTA + 1 NORMAL + 1 BAJA | Cuota de la prioridad alta |
| `NORMAL_DOMINANTE` | 1 ALTA + 8 NORMAL + 1 BAJA | Cuota de la prioridad normal |
| `BAJA_DOMINANTE` | 1 ALTA + 1 NORMAL + 8 BAJA | Cuota de la prioridad baja |
| `ANTI_INANICION_ALTA` | 10 ALTA + 1 BAJA | Promoción de la BAJA bajo carga ALTA |
| `ANTI_INANICION_NORMAL` | 10 NORMAL + 1 BAJA | Promoción de la BAJA bajo carga NORMAL |
| `ALTERNADO_TRES` | (ALTA, NORMAL, BAJA) × 3 | Orden estricto por turnos |
| `BLOQUES_SEPARADOS` | 6 ALTA seguidas + 6 BAJA seguidas | Cambio de régimen |

### 4.2 `EscenarioDisco` — flujos para el GestorDisco

```java
List<Peticion> entradas = EscenariosDeterministas.peticionesDisco(
        idCliente, idPeticionInicial,
        EscenariosDeterministas.EscenarioDisco.INTERCALADO_DENSO);
```

| Constante | Secuencia | Propiedad que verifica |
|---|---|---|
| `LECTURAS_PURAS` | L L L L L L | Paralelismo de lecturas |
| `ESCRITURAS_PURAS` | E E E E E E | Serialización estricta de escrituras |
| `INTERCALADO_BASICO` | L L L E L L | Exclusión de la E con las L que la rodean |
| `INTERCALADO_DENSO` | L E L E L E | Alternancia estricta L/E |
| `ESCRITURAS_FINALES` | L L L L E E | Lecturas en paralelo + escrituras al final |
| `ESCRITURAS_INICIALES` | E E L L L L | Escrituras al inicio + lecturas en paralelo |

### 4.3 `EscenarioImpresora` — flujos para el GestorImpresora

```java
List<Peticion> entradas = EscenariosDeterministas.peticionesImpresora(
        idCliente, idPeticionInicial,
        EscenariosDeterministas.EscenarioImpresora.TAMANOS_DECRECIENTES);
```

| Constante | Tamaños emitidos | Propiedad que verifica |
|---|---|---|
| `TAMANOS_CRECIENTES` | 1, 2, 3, 4, 5, 6, 7, 8 | FIFO con marca trazable |
| `TAMANOS_DECRECIENTES` | 8, 7, 6, 5, 4, 3, 2, 1 | FIFO sin reordenar por tamaño |
| `TAMANOS_ALTERNADOS` | 1, 8, 2, 7, 3, 6, 4, 5 | FIFO independiente del valor |
| `TAMANO_FIJO_PEQUENO` | 1 × 5 | FIFO con peticiones equivalentes |
| `TAMANO_FIJO_GRANDE` | 8 × 5 | FIFO con tiempos de servicio uniformes |

### 4.4 `EscenarioRed` — flujos para el GestorRed

```java
List<Peticion> entradas = EscenariosDeterministas.peticionesRed(
        idCliente, idPeticionInicial,
        EscenariosDeterministas.EscenarioRed.RAFAGA_LARGA);
```

| Constante | Tamaño de la ráfaga | Propiedad que verifica |
|---|---|---|
| `RAFAGA_CORTA` | 5 peticiones idénticas | Cuota K respetada bajo carga corta |
| `RAFAGA_MEDIA` | 12 peticiones idénticas | Cuota K bajo carga mantenida |
| `RAFAGA_LARGA` | 25 peticiones idénticas | Cuota K bajo carga sostenida |
| `TAMANOS_CRECIENTES` | 8 con tamaños 1..8 | Cuota K con tiempos de servicio variables |
| `TAMANOS_ALTERNADOS` | 6 con tamaños MIN/MAX alternados | Cuota K con dos perfiles de servicio |

---

## 5. Datasets para tests de robustez

Para los **tests de robustez** del Bloque 2 la utilidad provee
entradas espurias de tres tipos:

```java
// 1) Cargas JSON malformadas — verifican MENSAJE_INVALIDO
String j1 = EscenariosDeterministas.CargasMalformadas.JSON_INVALIDO;
String j2 = EscenariosDeterministas.CargasMalformadas.JSON_RECURSO_DESCONOCIDO;
String j3 = EscenariosDeterministas.CargasMalformadas.JSON_OPERACION_DESCONOCIDA;
String j4 = EscenariosDeterministas.CargasMalformadas.JSON_FALTA_TIPO;

TextMessage tm = sesion.createTextMessage(j1);
productor.send(tm);   // la TareaXxx debe registrar MENSAJE_INVALIDO

// 2) Respuesta sintácticamente válida pero sin antecedente —
//    verifica RESPUESTA_DESCARTADA
Respuesta espuria = EscenariosDeterministas.respuestaEspuria(
        /* idPeticionInexistente = */ 9999, /* idCliente = */ 0);

// 3) Petición con recurso incompatible para el gestor que la consume —
//    verifica PETICION_DESCARTADA
Peticion incompatible = EscenariosDeterministas.peticionRecursoIncorrecto(
        /* idPeticion = */ 1, /* idCliente = */ 0,
        Recurso.IMPRESORA, Operacion.IMPRESION);
// se inyecta en colaRecursoDisco() para forzar PETICION_DESCARTADA
```

| Dataset | Tipo de anomalía | Evento esperado |
|---|---|---|
| `CargasMalformadas.JSON_INVALIDO` | Sintaxis JSON inválida | `MENSAJE_INVALIDO` |
| `CargasMalformadas.JSON_RECURSO_DESCONOCIDO` | Enumerado no existente | `MENSAJE_INVALIDO` |
| `CargasMalformadas.JSON_OPERACION_DESCONOCIDA` | Enumerado no existente | `MENSAJE_INVALIDO` |
| `CargasMalformadas.JSON_FALTA_TIPO` | Discriminador ausente | `MENSAJE_INVALIDO` |
| `respuestaEspuria(...)` | Respuesta sin antecedente | `RESPUESTA_DESCARTADA` |
| `peticionRecursoIncorrecto(...)` | Recurso incompatible con el gestor | `PETICION_DESCARTADA` |

---

## 6. Patrón recomendado para escribir un test determinista

A continuación se muestra un esqueleto típico que combina la
utilidad `EscenariosDeterministas` con `BrokerEmbebido`. El test no
requiere Docker ni el servidor de la asignatura.

```java
@ParameterizedTest
@EnumSource(EscenariosDeterministas.EscenarioServidor.class)
@Timeout(value = 30, unit = TimeUnit.SECONDS)
void servidor_paraCadaEscenario_enrutaSegunPolitica(
        EscenariosDeterministas.EscenarioServidor escenario) throws Exception {

    try (BrokerEmbebido broker = new BrokerEmbebido();
         Connection conexion = broker.nuevaConexionIniciada()) {

        double factor = 0.05;
        String url = broker.urlVm();

        // 1) Construir el ServidorES
        OrquestadorServidor oServ = OrquestadorServidor.crear(factor);

        // 2) Inyectar la secuencia determinista en los buzones de prioridad
        List<Peticion> entradas = EscenariosDeterministas.peticionesServidor(
                /* idCliente = */ 0, /* idPeticionInicial = */ 1, escenario);
        Session sesion = conexion.createSession(false, Session.AUTO_ACKNOWLEDGE);
        publicar(entradas, sesion);

        // 3) Lanzar y esperar terminación
        oServ.iniciar();
        // ... simular respuestas y disparar terminación ...
        assertTrue(oServ.esperarTerminacion(15_000L));

        // 4) Verificar invariantes específicos del escenario
        verificarInvariantes(oServ.getServidor().getEventos(), escenario);
    }
}
```

Nótese que **el mismo test de JUnit se ejecuta una vez por cada
constante del enumerado**: el alumno cubre así las ocho variantes de
`EscenarioServidor` con un único método. La misma técnica se aplica
a `EscenarioDisco`, `EscenarioImpresora` y `EscenarioRed`.

Ejemplo de test de robustez:

```java
@Test
@Timeout(value = 30, unit = TimeUnit.SECONDS)
void cliente_respuestaEspuria_emiteRespuestaDescartadaYContinua() throws Exception {
    // ... arranque del cliente con CargaCliente.UNITARIA ...

    Respuesta espuria = EscenariosDeterministas.respuestaEspuria(9999, idCliente);
    publicar(espuria, sesion, Constantes.colaRespuestasCliente(idCliente));

    productor.send(sesion.createTextMessage(
            EscenariosDeterministas.CargasMalformadas.JSON_INVALIDO));

    // ... publicar la respuesta legítima y dejar terminar al cliente ...

    List<String> eventos = cliente.getEventos();
    assertTrue(eventos.stream().anyMatch(e ->
            e.contains(EventoCliente.RESPUESTA_DESCARTADA.patron(idCliente))));
    assertTrue(eventos.stream().anyMatch(e ->
            e.contains(EventoCliente.MENSAJE_INVALIDO.patron(idCliente))));
    assertEquals(1, cliente.getRespuestasRecibidas());
}
```

---

## 7. Reglas de uso

1. **No modificar la utilidad.** Su contenido es parte del
   vocabulario común con la batería de evaluación; cualquier
   cambio rompe la equivalencia entre los tests propios del equipo
   y los del profesor.
2. **No depender de valores numéricos hardcodeados.** Si un test
   necesita 10 peticiones, debe pedir `CargaCliente.MEDIA`, no
   escribir el literal `10`. Si un test necesita aforo K = 1, debe
   pedir `AforoRed.SERIE`. Esta disciplina hace que los tests
   sigan siendo correctos si más adelante el catálogo se amplía o
   cambian los valores absolutos.
3. **Cubrir todas las variantes del enumerado.** Se recomienda usar
   `@ParameterizedTest @EnumSource(...)` para que el test se
   ejecute automáticamente sobre todas las variantes del escenario
   correspondiente. La implementación debe superarlas todas.
4. **Reutilizar `BrokerEmbebido`.** La utilidad de escenarios se
   diseña para combinarse con `BrokerEmbebido`, evitando la
   dependencia de Docker o del servidor de la asignatura.
5. **Distinguir tests deterministas de tests no deterministas.**
   Los tests deterministas usan `EscenariosDeterministas`; los
   tests del Bloque 3 (integración completa, no determinista)
   pueden usar la factoría aleatoria de los orquestadores
   directamente.

---

## 8. Correspondencia con los escenarios de evaluación

La tabla siguiente cierra el círculo entre los escenarios
deterministas de esta utilidad y los bloques de la evaluación
descritos en
[implementacion.md](implementacion.md#evaluación-de-la-implementación):

| Bloque | Escenario | Utilidad asociada |
|---|---|---|
| 1 — Construcción | Validación del contrato `crear(...)` | (no usa esta utilidad; los tests inyectan valores inválidos directamente) |
| 2 — Cliente, ejecución correcta | Cliente con N peticiones exactas | `crearCliente(..., CargaCliente.X)` para todas las constantes |
| 2 — Cliente, robustez | Respuestas espurias y mensajes malformados | `respuestaEspuria(...)`, `CargasMalformadas.*` |
| 2 — ServidorES, ejecución correcta | Política anti-inanición y enrutamiento | `peticionesServidor(..., EscenarioServidor.*)` recorriendo todas las variantes |
| 2 — ServidorES, robustez | Respuestas sin antecedente, JSON malformados | `respuestaEspuria(...)`, `CargasMalformadas.*` |
| 2 — GestorDisco, ejecución correcta | Mezcla LECTURA/ESCRITURA controlada | `peticionesDisco(..., EscenarioDisco.*)` recorriendo todas las variantes |
| 2 — GestorDisco, robustez | Recurso incompatible | `peticionRecursoIncorrecto(...)` |
| 2 — GestorImpresora, ejecución correcta | FIFO trazable por tamaño | `peticionesImpresora(..., EscenarioImpresora.*)` recorriendo todas las variantes |
| 2 — GestorRed, ejecución correcta | Cuota `kConexiones` con varios K | `crearGestorRed(..., AforoRed.X)` × `peticionesRed(..., EscenarioRed.*)` |
| 4 — Robustez | Configuraciones extremas | Combinación de los enumerados anteriores |

> **Idea clave.** La utilidad `EscenariosDeterministas` no añade
> funcionalidad al sistema: sólo expone, en un único punto, un
> catálogo amplio y reutilizable de configuraciones y datos de
> prueba. La lógica de los tests sigue siendo responsabilidad del
> equipo (o del profesor). La diversidad de escenarios garantiza
> que la implementación se mide contra un abanico suficiente de
> situaciones, no contra un caso fijo: la corrección del código se
> mide en el conjunto de variantes, no en una sola.
