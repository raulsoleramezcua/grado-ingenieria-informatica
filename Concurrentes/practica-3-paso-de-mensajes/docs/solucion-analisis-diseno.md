# Solución — Análisis y Diseño

> **Miembros del equipo:**
> 1. Juan Francisco Vico García
> 2. Raúl Soler Amezcua
>
> **Repositorio compartido:** http://suleiman.ujaen.es:8011/rsa00017/practicapasodemensajes.git

---

## Sección 1 — Análisis: componentes concurrentes *(proporcionada)*

Esta sección identifica los componentes concurrentes del sistema y establece
el punto de partida del diseño. El problema descrito en el
[README principal](../README.md) requiere cinco procesos concurrentes que se
coordinan exclusivamente por **paso de mensajes asíncronos**: `NUM_CLIENTES`
clientes `ProcesoUsuario`, un proceso servidor `ServidorES` que centraliza
todos los intercambios y tres gestores de recurso (`GestorDisco`,
`GestorImpresora`, `GestorRed`).

### Procesos del sistema

**Clientes `ProcesoUsuario` (P₀, P₁, …, P_{N−1}).** Cada cliente simula un
proceso de usuario que durante su vida genera peticiones de E/S dirigidas a
cualquiera de los tres recursos, con una prioridad asignada. Su ciclo de
vida sigue el patrón *generar → enviar → esperar respuesta → esperar entre
peticiones* descrito en el README. El equipo debe diseñar el pseudocódigo
completo del ciclo de vida en la Sección 3.

**Servidor `ServidorES`.** Proceso único que actúa como *dispatcher* central.
Recibe las peticiones de los clientes de los tres buzones de prioridad
aplicando una política anti-inanición mediante la sentencia `select`,
enruta cada petición al buzón del recurso correspondiente, recoge las
respuestas de los gestores del buzón compartido `buzón.respuestas.servidor`,
detecta las peticiones vencidas y distribuye cada respuesta al buzón privado
del cliente solicitante. El equipo debe diseñar el pseudocódigo completo
del bucle principal en la Sección 3.

**Gestores de recurso (`GestorDisco`, `GestorImpresora`, `GestorRed`).**
Cada gestor es un proceso dedicado a un único recurso. Consume peticiones
del buzón de su recurso, las procesa respetando el modo de acceso propio
del recurso (lectores–escritores con prioridad a lectores en el disco;
exclusivo FIFO en la impresora; compartido acotado a `K_CONEXIONES` en la
red) y deposita la respuesta en el buzón compartido
`buzón.respuestas.servidor`. El equipo debe diseñar el pseudocódigo completo
del bucle principal de cada gestor en la Sección 3.

### Topología de buzones — interfaz fijada por el enunciado

Los buzones del sistema, con sus emisores y receptores permitidos, están
fijados por el enunciado. **Todos los buzones se suponen de capacidad
ilimitada**: la primitiva `enviar` nunca se bloquea por falta de hueco.

| Buzón | Emisores | Receptor | Tipo de tráfico |
|---|---|---|---|
| `buzón.peticiones.alta` | Cualquier cliente | `ServidorES` | Peticiones de prioridad alta |
| `buzón.peticiones.normal` | Cualquier cliente | `ServidorES` | Peticiones de prioridad normal |
| `buzón.peticiones.baja` | Cualquier cliente | `ServidorES` | Peticiones de prioridad baja |
| `buzón.recurso.disco` | `ServidorES` | `GestorDisco` | Peticiones enrutadas al disco |
| `buzón.recurso.impresora` | `ServidorES` | `GestorImpresora` | Peticiones enrutadas a la impresora |
| `buzón.recurso.red` | `ServidorES` | `GestorRed` | Peticiones enrutadas a la red |
| `buzón.respuestas.servidor` | Los tres gestores | `ServidorES` | Respuestas de los tres gestores |
| `buzón.respuestas[id]` | `ServidorES` | Cliente con identificador `id` | Respuesta entregada al cliente solicitante (uno por cliente) |

El número total de buzones es, por tanto, `3 + 3 + 1 + NUM_CLIENTES`.

### Construcciones del modelo formal disponibles

El equipo utilizará exclusivamente las siguientes construcciones del modelo
formal de paso de mensajes, sin descender a detalles de la plataforma JMS
ni del lenguaje de implementación:

- **`enviar(buzón, mensaje)`** — deposita un mensaje en el buzón. No se
  bloquea nunca (buzones de capacidad ilimitada).
- **`recibir(buzón)`** — extrae y devuelve el siguiente mensaje del buzón.
  Se bloquea si el buzón está vacío hasta que llegue uno.
- **`vacio(buzón)`** — primitiva no bloqueante que devuelve `verdadero` si
  el buzón no contiene mensajes en el instante de la consulta y `falso` en
  caso contrario. Sin efectos secundarios.
- **`select`** — construcción de espera múltiple con guardas sobre varios
  buzones, reservada al diseño del `ServidorES`. Forma general:

  ```
  select
      when <guarda₁>, recibir(buzón₁) → <acciones₁>
      when <guarda₂>, recibir(buzón₂) → <acciones₂>
      ...
  end select
  ```

  Una rama está **habilitada** si su guarda es cierta y su buzón no está
  vacío. Si ninguna está habilitada, el proceso se bloquea hasta que alguna
  lo esté. Si hay varias habilitadas, se elige una conforme a la política
  del diseño.

### Estructura de los mensajes — fijada por el enunciado

La estructura de los mensajes que circulan por los buzones **no es una
decisión de diseño del equipo**: está fijada y se describe íntegramente
en la Sección 2.1 más abajo. En la Parte II, estas estructuras se
corresponderán con **clases Java** (records inmutables) que el profesor
suministrará ya implementadas en la plantilla de la rama `implementacion`,
junto con una utilidad de **serialización JSON** que las envuelve en
`TextMessage`. Esta uniformidad es imprescindible para que los tests de
corrección puedan construir, inyectar e inspeccionar mensajes sin depender
de la solución concreta de cada equipo.

Se proporcionan también los siguientes **tipos auxiliares** que aparecen
como campos de los mensajes y que conviene tener presentes desde el análisis:

| Tipo | Valores | Significado |
|---|---|---|
| `Prioridad` | `ALTA`, `NORMAL`, `BAJA` | Prioridad de la petición. Determina el buzón de origen y el umbral de vencimiento (`TIEMPO_MAX_*`). |
| `Recurso` | `DISCO`, `IMPRESORA`, `RED` | Recurso al que se dirige la petición. Determina el buzón de recurso y el gestor responsable. |
| `Operacion` | `LECTURA`, `ESCRITURA`, `IMPRESION`, `OPERACION_RED` | Operación concreta a ejecutar. Condiciona el tiempo de servicio (rangos `SERVICIO_MIN/MAX_*`). |
| `TipoMensaje` | `NORMAL`, `TERMINACION` | Discriminador entre mensajes ordinarios y píldora envenenada. |

---

## Sección 2 — Diseño de la topología de paso de mensajes

### 2.1 Estructura de los mensajes *(proporcionada)*

Los buzones transportan dos tipos de mensaje, `Peticion` y `Respuesta`.
Cada uno lleva un campo discriminador `tipo: TipoMensaje` que permite a los
receptores distinguir un mensaje **ordinario** (`NORMAL`) de una **píldora
envenenada** (`TERMINACION`), evitando multiplicar estructuras y dando al
equipo un patrón uniforme de terminación.

**`Peticion`** — circula por los tres buzones `buzón.peticiones.*` y, tras
el enrutado del `ServidorES`, por los tres buzones `buzón.recurso.*`.

| Campo | Tipo | Lo escribe | Lo lee | Significado |
|---|---|---|---|---|
| `tipo` | `TipoMensaje` | Cliente / proceso terminador | `ServidorES` y gestor | Discrimina mensaje ordinario (`NORMAL`) de píldora (`TERMINACION`). |
| `idPeticion` | `entero` | Cliente | `ServidorES`, gestor | Identificador único de la petición en el sistema; permite emparejar `Peticion` ↔ `Respuesta`. |
| `idCliente` | `entero` | Cliente | `ServidorES` | Identifica al cliente emisor; el `ServidorES` lo usa para enrutar la respuesta al buzón privado `buzón.respuestas[idCliente]`. |
| `recurso` | `Recurso` | Cliente | `ServidorES`, gestor | Recurso destinatario; el `ServidorES` lo usa para enrutar la `Peticion` al `buzón.recurso.*` correcto. |
| `operacion` | `Operacion` | Cliente | Gestor | Operación concreta a ejecutar (por ejemplo `LECTURA` para el disco). |
| `prioridad` | `Prioridad` | Cliente | `ServidorES` | Prioridad asignada por el cliente; coincide con el buzón de origen y fija el umbral de vencimiento. |
| `tamBloques` | `entero` | Cliente | Gestor | Tamaño del dato asociado a la petición, en bloques (rango `MIN_BLOQUES..MAX_BLOQUES`). |
| `instanteEnvio` | `InstanteTiempo` | Cliente | `ServidorES` | Instante en el que el cliente depositó la `Peticion` en el buzón de prioridad; base del cálculo de vencimiento. |

Cuando `tipo = TERMINACION`, solo el campo `tipo` es significativo; los
demás campos se rellenan con valores convencionales y el receptor los
ignora.

**`Respuesta`** — circula por el buzón compartido `buzón.respuestas.servidor`
y, tras el enrutado del `ServidorES`, por el buzón privado
`buzón.respuestas[idCliente]`.

| Campo | Tipo | Lo escribe | Lo lee | Significado |
|---|---|---|---|---|
| `tipo` | `TipoMensaje` | Gestor / proceso terminador | `ServidorES` y cliente | Discrimina respuesta ordinaria (`NORMAL`) de píldora (`TERMINACION`). |
| `idPeticion` | `entero` | Gestor (copiado de la `Peticion`) | `ServidorES`, cliente | Permite emparejar con la `Peticion` original. |
| `idCliente` | `entero` | Gestor (copiado de la `Peticion`) | `ServidorES` | Cliente destinatario; usado para enrutar al `buzón.respuestas[idCliente]`. |
| `recurso` | `Recurso` | Gestor | Cliente | Recurso atendido. |
| `prioridad` | `Prioridad` | Gestor (copiado de la `Peticion`) | `ServidorES` | Prioridad original; el `ServidorES` la usa para elegir el `TIEMPO_MAX_*` contra el que comparar. |
| `instanteEnvio` | `InstanteTiempo` | Gestor (copiado de la `Peticion`) | `ServidorES` | Instante de envío original; el `ServidorES` calcula el tiempo total como `ahora − instanteEnvio`. |
| `tiempoServicio` | `duración` | Gestor | Cliente | Tiempo que el gestor dedicó al procesamiento. |
| `vencida` | `booleano` | `ServidorES` | Cliente | El `ServidorES` lo fija a `verdadero` si el tiempo total supera el umbral asociado a la prioridad; `falso` en caso contrario. |

Cuando `tipo = TERMINACION`, solo el campo `tipo` es significativo.

> **Importante.** La estructura de los mensajes se proporciona ya cerrada
> para garantizar la uniformidad entre equipos y permitir los tests de
> corrección. El equipo **no debe añadir, renombrar ni eliminar campos**.
> Todo el diseño del equipo (ramas del `select`, política anti-inanición,
> detección de vencimientos y terminación) debe apoyarse únicamente en los
> campos aquí descritos.

### 2.2 Diseño del `select` del `ServidorES`

*(El `ServidorES` es el único proceso que centraliza la comunicación del
sistema y debe resolver, mediante la construcción `select`, la recepción
simultánea de los tres buzones de prioridad —y, si tu diseño lo requiere,
también de `buzón.respuestas.servidor`—. Completa los apartados
siguientes.)*

**Ramas del `select`.** *(Enumera las ramas que compondrán el `select` del
`ServidorES`. Para cada rama: buzón del que recibe, guarda asociada,
acciones que ejecuta tras el `recibir`.)*

**Variables locales del `ServidorES` que sostienen las guardas.** *(Indica
los contadores, marcas de tiempo o banderas que la política requiere
mantener en el estado local del `ServidorES`. Para cada variable: tipo,
valor inicial, cuándo se actualiza y en qué rama del `select` interviene.)*

**Política de desambiguación.** *(Explica qué criterio se aplica cuando
varias ramas están habilitadas simultáneamente y por qué ese criterio
garantiza progreso.)*

Ramas del select:
El select del ServidorES estará compuesto por 4 ramas (una para las respuestas de los gestores y tres para las peticiones de los clientes):

**Rama Respuestas:**

Buzón: buzón.respuestas.servidor

Guarda: verdadero (Siempre habilitada para evitar bloqueos y liberar recursos lo antes posible).

Acciones: Reenviar la respuesta al buzón privado del cliente (buzón.respuestas[idCliente]), calculando antes el tiempo total para actualizar el flag vencida si procede.

Rama Peticiones Alta:

Buzón: buzón.peticiones.alta

Guarda: atendidasAlta < MAX_ALTA o (vacio(buzón.peticiones.normal) y vacio(buzón.peticiones.baja))

Acciones: Enrutar la petición al gestor correspondiente (buzón.recurso.X). Incrementar el contador atendidasAlta.

Rama Peticiones Normal:

Buzón: buzón.peticiones.normal

Guarda: atendidasNormal < MAX_NORMAL o vacio(buzón.peticiones.baja)

Acciones: Enrutar la petición al gestor correspondiente. Incrementar el contador atendidasNormal y reiniciar a cero el contador atendidasAlta. (Nota: Al atender una normal, devolvemos la cuota a la prioridad alta).

Rama Peticiones Baja:

Buzón: buzón.peticiones.baja

Guarda: verdadero (Siempre habilitada, es el último eslabón).

Acciones: Enrutar la petición al gestor correspondiente. Reiniciar a cero los contadores atendidasAlta y atendidasNormal.

Variables locales del ServidorES que sostienen las guardas:
Para implementar este sistema de cuotas, el estado local del ServidorES mantendrá las siguientes variables:

MAX_ALTA (constante entera): Límite de peticiones de prioridad alta que se pueden atender consecutivamente cuando hay peticiones de menor prioridad esperando (por ejemplo, 3).

MAX_NORMAL (constante entera): Límite de peticiones de prioridad normal que se pueden atender consecutivamente cuando hay peticiones de prioridad baja esperando (por ejemplo, 2).

atendidasAlta (entero, valor inicial 0): Cuenta cuántas peticiones de prioridad alta se han procesado de forma ininterrumpida. Interviene en la guarda de la Rama Alta.

atendidasNormal (entero, valor inicial 0): Cuenta cuántas peticiones de prioridad normal se han procesado de forma ininterrumpida frente a las de baja. Interviene en la guarda de la Rama Normal.

Política de desambiguación:
Si varias ramas están simultáneamente habilitadas (es decir, su guarda es cierta y su buzón no está vacío), el select aplicará un orden de prioridad estricto en la evaluación:

Prioridad 1: buzón.respuestas.servidor (Evita cuellos de botella desalojando las respuestas ya procesadas).

Prioridad 2: buzón.peticiones.alta (Máxima prioridad de atención).

Prioridad 3: buzón.peticiones.normal

Prioridad 4: buzón.peticiones.baja

Justificación de progreso: Esta desambiguación, combinada con las guardas de cuota, garantiza el progreso: la prioridad rige normalmente, pero las guardas inhabilitan temporalmente las ramas superiores cuando se agota su cuota, obligando a la desambiguación a elegir las ramas inferiores, evitando así la inanición.

### 2.3 Política anti-inanición

*(Describe la política concreta que garantiza que ninguna petición queda
sin atender indefinidamente, aun en presencia de flujo continuo de
peticiones de mayor prioridad. Puede ser envejecimiento —las peticiones
antiguas promocionan automáticamente—, cuotas —se obliga a atender un
número mínimo de peticiones de niveles inferiores por cada bloque de
peticiones de mayor prioridad—, turnos rotatorios con corrección por
prioridad, o cualquier otro mecanismo que el equipo considere adecuado.
Debe ser expresable íntegramente mediante las guardas del `select` de la
subsección anterior.)*

Para garantizar que ninguna petición sufra inanición, hemos diseñado una política basada en cuotas dinámicas, expresada íntegramente mediante las guardas del select del ServidorES.

El mecanismo funciona de la siguiente manera:

Atención por defecto a la máxima prioridad: El servidor siempre prefiere atender las peticiones de prioridad Alta, luego Normal y finalmente Baja (desambiguación estricta).

Límite de abusos (Cuotas): Para evitar que un flujo continuo de peticiones de prioridad Alta monopolice el sistema, se establece un límite máximo de atenciones consecutivas (MAX_ALTA).

Inhabilitación temporal: Si el contador atendidasAlta alcanza MAX_ALTA y hay peticiones esperando en los buzones Normal o Baja, la guarda de la rama Alta se evalúa a falso. Esto inhabilita temporalmente la recepción de prioridad Alta, obligando al select a mirar a las ramas inferiores.

Reseteo de cuotas: En cuanto el servidor atiende una petición de prioridad Normal, el contador atendidasAlta se reinicia a cero, devolviendo el turno a la prioridad Alta. La misma lógica se aplica en cascada entre la prioridad Normal y la prioridad Baja mediante el contador atendidasNormal y el límite MAX_NORMAL.

Aprovechamiento de huecos: Si las colas inferiores están vacías (vacio(buzón) == verdadero), la guarda permite seguir consumiendo de la prioridad superior ignorando el límite de la cuota, maximizando así el rendimiento del sistema cuando no hay riesgo de inanición.

Este mecanismo garantiza formalmente que toda petición, sin importar lo baja que sea su prioridad, será atendida en un número finito y acotado de iteraciones del servidor, eliminando cualquier posibilidad de inanición.

### 2.4 Detección de peticiones vencidas

*(Define cómo el `ServidorES` sella cada petición con la hora de envío,
cómo calcula el tiempo total transcurrido al recibir la respuesta
correspondiente y cómo lo contrasta contra el umbral asociado a la
prioridad —`TIEMPO_MAX_ALTA`, `TIEMPO_MAX_NORMAL`, `TIEMPO_MAX_BAJA`—.
Indica en qué momento del ciclo de vida de la petición se realiza cada
paso y qué información adicional, si procede, se añade al mensaje de
respuesta para que el cliente pueda distinguir entre una petición
completada dentro de plazo y una petición vencida.)*

El mecanismo de detección de vencimientos se integra de forma natural en el flujo de comunicación centralizado en el ServidorES, aprovechando el sellado de tiempo en origen y la inmutabilidad de los mensajes. El proceso se desglosa en los siguientes pasos:

Sellado de tiempo (Origen): En el momento de la generación de la petición, el ProcesoUsuario captura el instante actual (Instant.now()) y lo asigna al campo instanteEnvio de la estructura Peticion. Este sello permanece inalterado durante todo el tránsito por el sistema.

Cálculo del tiempo total (ServidorES): Cuando el ServidorES extrae una respuesta del buzón compartido buzón.respuestas.servidor, captura el instante de recepción actual (instanteRetorno). El tiempo total de tránsito se calcula como la diferencia entre este instante y el instanteEnvio contenido en la respuesta (el cual fue copiado de la petición original por el gestor).

Contraste con el umbral de prioridad: El ServidorES utiliza el campo prioridad de la respuesta para determinar el umbral máximo permitido, consultando las constantes correspondientes:

Si prioridad es ALTA: se compara contra TIEMPO_MAX_ALTA_SEG (4s).

Si prioridad es NORMAL: se compara contra TIEMPO_MAX_NORMAL_SEG (10s).

Si prioridad es BAJA: se compara contra TIEMPO_MAX_BAJA_SEG (30s).

Marcado y distribución:

Si el tiempo total transcurrido supera el umbral, el ServidorES incrementa su contador local de respuestas vencidas.

Dado que la estructura Respuesta es un record inmutable, el servidor genera una copia de la respuesta utilizando el método respuesta.conVencida(true) si ha expirado, o false en caso contrario.

Esta nueva instancia de la respuesta, ya sellada, es la que se envía al buzón privado del cliente (buzón.respuestas[idCliente]).

Este diseño garantiza que el cliente reciba siempre la información de si su petición fue atendida en plazo, permitiendo al sistema monitorizar la calidad del servicio de forma centralizada sin que los gestores (que solo deben preocuparse de ejecutar la operación) tengan que conocer las políticas de tiempo del sistema operativo.

### 2.5 Terminación ordenada

*(Define cómo finaliza la simulación de forma que todos los procesos
terminen limpiamente, ningún mensaje quede pendiente en los buzones y
ningún proceso quede bloqueado indefinidamente en un `recibir` o en un
`select`. Si utilizas el patrón de píldora envenenada, especifica: qué
proceso o procesos generan los mensajes de terminación, a qué buzones se
envían, en qué orden y cómo cada receptor distingue la píldora de un
mensaje ordinario. Razona también el efecto sobre las guardas del `select`
cuando el `ServidorES` recibe su señal de terminación.)*

Para garantizar que todos los procesos terminen limpiamente sin interbloqueos ni pérdida de mensajes, el sistema utiliza el patrón de la píldora envenenada (poison pill) apoyándose en el campo tipo de las estructuras Peticion y Respuesta.

Terminación natural de los Clientes:
Los ProcesoUsuario (clientes) no requieren píldora envenenada. Cada cliente conoce desde su inicio el número de peticiones que debe generar (peticionesObjetivo). Su terminación es natural: una vez que ha enviado todas sus peticiones y ha recibido todas sus respuestas correspondientes en su buzón privado, el proceso sale de su bucle principal y termina.

Generación de las píldoras envenenadas:
Una vez que todos los clientes han terminado, un proceso externo de control (en la implementación, los orquestadores) se encarga de inyectar los mensajes de terminación (tipo == TERMINACION) en el resto de los buzones del sistema.

Buzones de destino y orden:
Se inyecta un mensaje de terminación en los siguientes buzones, permitiendo que cada proceso bloqueado en un recibir despierte:

Al ServidorES: Se envía una píldora a buzón.peticiones.alta, buzón.peticiones.normal, buzón.peticiones.baja y buzón.respuestas.servidor.

A los Gestores: Se envía una píldora a buzón.recurso.disco, buzón.recurso.impresora y buzón.recurso.red.

Recepción e identificación:
Cualquier proceso (ServidorES o gestores) que extrae un mensaje de su buzón evalúa inmediatamente el campo discriminador. Si mensaje.tipo == TERMINACION, el proceso sabe que es la señal de apagado. Ignora el resto de los campos del mensaje, rompe su bucle principal, cierra sus recursos y finaliza su ejecución de forma ordenada.

Efecto sobre las guardas del select:
El ServidorES puede estar bloqueado en su select esperando mensajes. Al inyectar la píldora en cualquiera de los buzones que observa (prioridades o respuestas), la rama correspondiente se habilita. El servidor extrae el mensaje, detecta que es una píldora de terminación y rompe el bucle del select. Para garantizar que no queden mensajes remanentes en los buzones, el servidor vaciará las píldoras restantes en la fase de limpieza antes de finalizar por completo.

---

## Sección 3 — Pseudocódigo

*(Presenta el pseudocódigo completo de todos los procesos del sistema.
Utiliza únicamente las construcciones del modelo formal: `enviar`,
`recibir`, `vacio` y `select`. Distingue claramente variables locales y
mensajes; utiliza los nombres de los buzones y de las estructuras de
mensaje tal como los definiste en la Sección 2. La coherencia entre
Sección 2 y pseudocódigo es imprescindible: cada buzón y cada campo de
mensaje referenciado aquí debe estar descrito en la Sección 2.)*

### 3.1 Cliente `ProcesoUsuario`

```
proceso ProcesoUsuario(id: entero, peticionesObjetivo: entero):
    // Variables locales
    contadorPeticiones: entero    ← 0
    contadorId: entero            ← 0
    pet:  Peticion
    resp: Respuesta
    buzonSalida: referencia_buzon

    mientras contadorPeticiones < peticionesObjetivo hacer

        // --- 1. Generar la petición ---
        pet.tipo          ← NORMAL
        pet.idPeticion    ← id * MAX_PETICIONES_CLIENTE + contadorId
        pet.idCliente     ← id
        pet.recurso       ← elegir_aleatorio({DISCO, IMPRESORA, RED})
        pet.operacion     ← según pet.recurso:
                                DISCO:     elegir_aleatorio({LECTURA, ESCRITURA})
                                IMPRESORA: IMPRESION
                                RED:       OPERACION_RED
        pet.prioridad     ← elegir_aleatorio({ALTA, NORMAL, BAJA})
        pet.tamBloques    ← aleatorio_entero(MIN_BLOQUES, MAX_BLOQUES)
        pet.instanteEnvio ← ahora()

        // --- 2. Enviar al buzón de prioridad correspondiente ---
        según pet.prioridad:
            ALTA:   buzonSalida ← buzón.peticiones.alta
            NORMAL: buzonSalida ← buzón.peticiones.normal
            BAJA:   buzonSalida ← buzón.peticiones.baja
        enviar(buzonSalida, pet)

        // --- 3. Esperar respuesta en el buzón privado ---
        resp ← recibir(buzón.respuestas[id])
        // resp.vencida indica si la petición fue atendida dentro del plazo
        // (calculado por el ServidorES; el cliente solo lo consume)

        // --- 4. Espera entre peticiones ---
        esperar(aleatorio_real(ESPERA_MIN_CLIENTE_SEG, ESPERA_MAX_CLIENTE_SEG))

        contadorPeticiones ← contadorPeticiones + 1
        contadorId         ← contadorId + 1

    fin mientras
    // Terminación natural: el proceso finaliza al agotar sus peticionesObjetivo.
    // No necesita píldora envenenada: el cliente sabe exactamente cuántas
    // respuestas espera y termina solo tras recibirlas todas.
```

### 3.2 Servidor `ServidorES`

```
proceso ServidorES():
    // --- Variables locales de la política anti-inanición (Sección 2.2) ---
    atendidasAlta:   entero ← 0   // peticiones alta atendidas consecutivamente
    atendidasNormal: entero ← 0   // peticiones normal atendidas consecutivamente
    MAX_ALTA:        entero ← 3   // cuota máxima consecutiva para prioridad alta
    MAX_NORMAL:      entero ← 2   // cuota máxima consecutiva para prioridad normal

    // --- Tabla para emparejar petición con su instante de envío ---
    // (el instanteEnvio ya viene en la Peticion; se propaga en la Respuesta)

    terminando: booleano ← falso
    pet:  Peticion
    resp: Respuesta
    buzonRecurso: referencia_buzon
    tiempoMax: duracion
    tiempoTotal: duracion

    mientras no terminando hacer

        select
            // --- Rama 1: respuestas de los gestores (prioridad de desambiguación 1) ---
            when verdadero, recibir(buzón.respuestas.servidor) → resp:
                si resp.tipo = TERMINACION entonces
                    terminando ← verdadero
                sino
                    // Calcular tiempo total transcurrido
                    tiempoTotal ← ahora() - resp.instanteEnvio

                    // Determinar umbral según prioridad original
                    según resp.prioridad:
                        ALTA:   tiempoMax ← TIEMPO_MAX_ALTA_SEG
                        NORMAL: tiempoMax ← TIEMPO_MAX_NORMAL_SEG
                        BAJA:   tiempoMax ← TIEMPO_MAX_BAJA_SEG

                    // Marcar si la petición ha vencido
                    si tiempoTotal > tiempoMax entonces
                        resp ← resp.conVencida(verdadero)
                    sino
                        resp ← resp.conVencida(falso)

                    // Distribuir respuesta al buzón privado del cliente
                    enviar(buzón.respuestas[resp.idCliente], resp)
                fin si

            // --- Rama 2: peticiones de prioridad ALTA (prioridad de desambiguación 2) ---
            when (atendidasAlta < MAX_ALTA)
                  o (vacio(buzón.peticiones.normal) y vacio(buzón.peticiones.baja)),
                  recibir(buzón.peticiones.alta) → pet:
                si pet.tipo = TERMINACION entonces
                    terminando ← verdadero
                sino
                    buzonRecurso ← buzon_recurso(pet.recurso)
                    enviar(buzonRecurso, pet)
                    atendidasAlta   ← atendidasAlta + 1
                fin si

            // --- Rama 3: peticiones de prioridad NORMAL (prioridad de desambiguación 3) ---
            when (atendidasNormal < MAX_NORMAL)
                  o vacio(buzón.peticiones.baja),
                  recibir(buzón.peticiones.normal) → pet:
                si pet.tipo = TERMINACION entonces
                    terminando ← verdadero
                sino
                    buzonRecurso ← buzon_recurso(pet.recurso)
                    enviar(buzonRecurso, pet)
                    atendidasAlta   ← 0               // resetea cuota alta
                    atendidasNormal ← atendidasNormal + 1
                fin si

            // --- Rama 4: peticiones de prioridad BAJA (prioridad de desambiguación 4) ---
            when verdadero,
                  recibir(buzón.peticiones.baja) → pet:
                si pet.tipo = TERMINACION entonces
                    terminando ← verdadero
                sino
                    buzonRecurso ← buzon_recurso(pet.recurso)
                    enviar(buzonRecurso, pet)
                    atendidasAlta   ← 0               // resetea cuota alta
                    atendidasNormal ← 0               // resetea cuota normal
                fin si

        end select

    fin mientras
    // Al salir del bucle el ServidorES termina limpiamente.
    // Las píldoras restantes en los demás buzones serán consumidas
    // por los gestores en su propia fase de terminación.

// Función auxiliar: devuelve el buzón de recurso según el tipo
función buzon_recurso(r: Recurso): referencia_buzon
    según r:
        DISCO:     devolver buzón.recurso.disco
        IMPRESORA: devolver buzón.recurso.impresora
        RED:       devolver buzón.recurso.red
```

### 3.3 `GestorDisco` — lectores–escritores con prioridad a lectores

```
proceso GestorDisco():
    terminando: booleano ← falso
    pet: Peticion
    // Usamos concurrencia interna para no bloquear la recepción JMS
    // Asumimos un monitor/cerrojo que prioriza a los lectores
    cerrojoRW: CerrojoLectoresEscritores(prioridad_lectores)
    
    mientras no terminando hacer
        pet ← recibir(buzón.recurso.disco)
        
        si pet.tipo = TERMINACION entonces
            terminando ← verdadero
        sino
            // Delegamos el trabajo a un hilo interno (ExecutorService)
            // para poder seguir recibiendo peticiones JMS
            lanzar_hilo_interno(procesarDisco(pet, cerrojoRW))
        fin si
    fin mientras
    esperar_hilos_activos() // Espera limpia antes de cerrar
    // Terminación completada, se registra el FIN.

proceso_interno procesarDisco(pet: Peticion, cerrojoRW: CerrojoLectoresEscritores):
    tiempoServicio: duracion
    
    si pet.operacion = LECTURA entonces
        cerrojoRW.bloquearLectura()
        tiempoServicio ← simular_tiempo(SERVICIO_MIN_LECTURA_SEG, SERVICIO_MAX_LECTURA_SEG)
        cerrojoRW.desbloquearLectura()
    sino // ESCRITURA
        cerrojoRW.bloquearEscritura()
        tiempoServicio ← simular_tiempo(SERVICIO_MIN_ESCRITURA_SEG, SERVICIO_MAX_ESCRITURA_SEG)
        cerrojoRW.desbloquearEscritura()
    fin si
    
    resp ← Respuesta(NORMAL, pet.idPeticion, pet.idCliente, pet.recurso, 
                     pet.prioridad, pet.instanteEnvio, tiempoServicio, falso)
    enviar(buzón.respuestas.servidor, resp)
```

### 3.4 `GestorImpresora` — exclusivo FIFO

```
proceso GestorImpresora():
    terminando: booleano ← falso
    pet: Peticion
    tiempoServicio: duracion
    
    mientras no terminando hacer
        // Al ser FIFO estricto y exclusivo, la propia recepción bloqueante 
        // serializa el trabajo de forma natural. No hacen falta hilos internos.
        pet ← recibir(buzón.recurso.impresora)
        
        si pet.tipo = TERMINACION entonces
            terminando ← verdadero
        sino
            tiempoServicio ← simular_tiempo(SERVICIO_MIN_IMPRESION_SEG, SERVICIO_MAX_IMPRESION_SEG)
            
            resp ← Respuesta(NORMAL, pet.idPeticion, pet.idCliente, pet.recurso, 
                             pet.prioridad, pet.instanteEnvio, tiempoServicio, falso)
            enviar(buzón.respuestas.servidor, resp)
        fin si
    fin mientras
```

### 3.5 `GestorRed` — compartido acotado

```
proceso GestorRed():
    terminando: booleano ← falso
    pet: Peticion
    // Un semáforo interno controla el aforo sin bloquear la lectura JMS indefinidamente
    semaforoRed: Semaforo(valor_inicial = K_CONEXIONES)
    
    mientras no terminando hacer
        pet ← recibir(buzón.recurso.red)
        
        si pet.tipo = TERMINACION entonces
            terminando ← verdadero
        sino
            semaforoRed.adquirir() // Espera si hay K conexiones activas
            lanzar_hilo_interno(procesarRed(pet, semaforoRed))
        fin si
    fin mientras
    esperar_hilos_activos() 

proceso_interno procesarRed(pet: Peticion, semaforoRed: Semaforo):
    tiempoServicio ← simular_tiempo(SERVICIO_MIN_RED_SEG, SERVICIO_MAX_RED_SEG)
    
    resp ← Respuesta(NORMAL, pet.idPeticion, pet.idCliente, pet.recurso, 
                     pet.prioridad, pet.instanteEnvio, tiempoServicio, falso)
    enviar(buzón.respuestas.servidor, resp)
    
    semaforoRed.liberar() // Deja hueco para otra petición
```

### 3.6 Procesos auxiliares *(si los hubiera)*

*(Si tu diseño requiere algún proceso auxiliar —por ejemplo, un proceso
dedicado al control de vencimientos, un proceso que genere las píldoras de
terminación al cumplirse la duración de la simulación, etc.—, descríbelo
aquí y aporta su pseudocódigo. Si no procede, indica «No se requieren
procesos auxiliares».)*

No se requieren procesos auxiliares. El ServidorES resuelve la detección de vencimientos de forma síncrona en el momento del reenvío aprovechando la inmutabilidad de los mensajes. La concurrencia de los gestores se resuelve mediante pools de hilos internos (java.util.concurrent), por lo que no es necesario modelar procesos concurrentes adicionales a nivel de JMS.

---

## Sección 4 — Justificación

*(Argumenta cada decisión de diseño relevante. Para cada aspecto, la
justificación debe explicar no solo qué se hace sino qué ocurriría en su
ausencia.)*

### 4.1 Diseño del `select` del `ServidorES`

*(¿Por qué las ramas elegidas cubren todas las situaciones en las que el
`ServidorES` debe intervenir? ¿Qué ocurriría si faltara alguna? ¿Por qué
las guardas y la política de desambiguación evitan que varias ramas
simultáneamente habilitadas provoquen un comportamiento incorrecto?)*

El diseño de ramas elegido observa de forma exhaustiva los cuatro buzones entrantes del ServidorES. Si faltara la rama de respuestas, el sistema sufriría un interbloqueo masivo (las respuestas se quedarían atascadas mientras los clientes bloquean esperando). Si faltara alguna prioridad, esas peticiones se perderían por inanición infinita.
La regla de desambiguación aplicada otorga prioridad estricta a la rama de respuestas para desalojar rápidamente el trabajo ya completado, liberando recursos del sistema y entregando las respuestas a los clientes lo antes posible. Si el sistema de desambiguación no fuera así y primara las peticiones nuevas, el servidor colapsaría inyectando trabajo a los gestores sin llegar a repartir los resultados.

### 4.2 Política anti-inanición

*(¿Por qué las guardas del `select` garantizan que ninguna petición queda
sin atender indefinidamente? Aporta un argumento informal de corrección:
para toda secuencia finita de peticiones, toda petición acaba siendo
atendida en un número finito de iteraciones del bucle del `ServidorES`.)*

Las guardas del select aplican una política de "cuotas dinámicas" que limitan el monopolio de las prioridades altas (MAX_ALTA) y normales (MAX_NORMAL).
Argumento de corrección: Para cualquier secuencia infinita de peticiones Alta, un mensaje en el buzón Normal esperará, como máximo, a que se procesen MAX_ALTA mensajes antes de que la guarda inahabilite la rama Alta. Análogamente, un mensaje en el buzón Baja esperará como máximo MAX_ALTA + MAX_NORMAL ciclos. Dado que las cuotas son finitas y deterministas, toda petición alojada en un buzón será extraída en un número finito de iteraciones, garantizando la ausencia de inanición en todos los niveles.

### 4.3 Detección de vencimientos

*(¿Por qué el mecanismo elegido detecta correctamente todas las peticiones
que superan su umbral? ¿Por qué no marca como vencidas peticiones que sí
cumplieron el plazo? ¿En qué puntos del flujo se decide?)*

A diferencia de otras soluciones que mantienen tablas de estado en el ServidorES, nuestro diseño delega el almacenamiento temporal en el propio mensaje. El instanteEnvio viaja con la Peticion y el gestor lo copia fielmente en la Respuesta.
La detección es correcta porque se calcula justo en el instante en el que el ServidorES recibe la respuesta y va a redirigirla al cliente (tiempoTotal = ahora() - resp.instanteEnvio). No se marcan prematuramente, ya que la evaluación solo se produce cuando el gestor ha terminado su trabajo. Este enfoque carece de estado (stateless), por lo que es inmune a desincronizaciones o pérdidas de memoria.

### 4.4 Terminación ordenada

*(¿Por qué el patrón elegido garantiza que todos los procesos terminan?
¿Qué evita que un proceso quede bloqueado indefinidamente en un `recibir`
o en un `select`? ¿Qué evita que se pierdan mensajes en los buzones al
terminar?)*

El patrón de la píldora envenenada (TERMINACION) permite finalizar limpiamente sin recurrir al arriesgado Thread.interrupt().

Asegura el término porque las píldoras viajan por los mismos canales JMS que los mensajes normales, garantizando que todo el trabajo pendiente se procesa antes de leer la señal de fin.

Evita el bloqueo indefinido porque el ServidorES (en su select) y los gestores (en su recibir bloqueante) reaccionan inmediatamente al identificar pet.tipo = TERMINACION, rompiendo sus bucles de control.

En los gestores Disco y Red, la inclusión de una fase de esperar_hilos_activos() antes de morir garantiza que ningún proceso interno quede a medias.

### 4.5 Centralización en el `ServidorES`

*(Confirma que el diseño no introduce ningún atajo entre clientes y
gestores y que todo mensaje del sistema pasa por el `ServidorES`. Cita las
primitivas `enviar` y `recibir` del pseudocódigo que evidencian esta
centralización.)*


El diseño asegura un enrutamiento en estrella donde el ServidorES es el único nodo central.
Evidencias en el pseudocódigo:

El cliente emite con enviar(buzón.peticiones.X, pet) y bloquea con recibir(buzón.respuestas[id]). Nunca envía a buzón.recurso.X.

Los gestores leen con recibir(buzón.recurso.X) y devuelven el resultado con enviar(buzón.respuestas.servidor, resp). Nunca envían a buzón.respuestas[id].

El ServidorES actúa como puente exclusivo, trasladando de peticiones a recursos, y de respuestas.servidor a respuestas[id]. No existe, por tanto, comunicación directa entre un ProcesoUsuario y un Gestor.