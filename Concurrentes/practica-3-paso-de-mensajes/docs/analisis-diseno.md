# Parte I — Análisis y Diseño

## Instrucciones de trabajo

### Rama de trabajo

Todo el trabajo de esta entrega se realiza en la rama `analisis-diseno` del
repositorio. Antes de empezar a trabajar, ambos miembros deben cambiar a su
respectiva rama personal `dev-nombre-apellido` (como se describe en el
[README principal](../README.md)); la rama `analisis-diseno` recibe únicamente
los commits consolidados mediante *merge* al finalizar el trabajo.

**Cambiar de rama en IntelliJ.** En la esquina inferior derecha de la ventana
de IntelliJ, haz clic sobre el nombre de la rama activa. En el desplegable,
busca tu rama personal `dev-nombre-apellido` bajo **Local Branches** o
**Remote Branches → origin/dev-nombre-apellido**. Selecciónala y pulsa
**Checkout**.

**Fichero a completar.** En la rama `analisis-diseno` encontrarás el fichero
`solucion-analisis-diseno.md` con la plantilla que el equipo debe completar.
La plantilla incluye, como punto de partida, la identificación de los
componentes concurrentes del sistema y la topología inicial de buzones tal
como se describe en el [README principal](../README.md). Las secciones
restantes las completa el equipo: diseño detallado de buzones y mensajes,
pseudocódigo de todos los procesos y justificación de las decisiones.

**Commits frecuentes y coordinación.** Se recomienda hacer commits con
frecuencia en la rama personal a medida que cada miembro avanza en su parte,
en lugar de un único commit al final. Antes de integrar el trabajo en
`analisis-diseno`, ambos miembros deben revisar conjuntamente el resultado
para garantizar la coherencia entre las secciones que haya desarrollado cada
uno.

### Cómo subir el trabajo al repositorio compartido

El procedimiento detallado está en el [README principal](../README.md). En
resumen:

1. Verifica que estás en tu rama personal `dev-nombre-apellido` (esquina
   inferior derecha de IntelliJ).
2. Abre la ventana de commit con **Git → Commit** (o `Ctrl+K`).
3. Selecciona los ficheros modificados, escribe un mensaje descriptivo y
   pulsa **Commit**.
4. Envía los commits al repositorio compartido con **Git → Push**
   (o `Ctrl+Shift+K`). Verifica que el destino es
   `origin/dev-nombre-apellido`.

Cuando el trabajo de la Parte I esté revisado por ambos miembros, seguid los
pasos descritos en el README para integrarlo en la rama `analisis-diseno`.

### Entrega en PLATEA

Además de subir el trabajo al repositorio compartido en
`http://suleiman.ujaen.es:8011`, **cada miembro de la pareja debe completar
de forma individual la entrega en PLATEA**. Aunque el trabajo es grupal y el
repositorio es único, la entrega en PLATEA es individual: si solo uno de los
dos miembros entrega, el otro no figurará como entregado y el equipo no será
evaluado. Ambas entregas deben apuntar al mismo repositorio y a la misma
rama.

Cada miembro sube en la actividad correspondiente de PLATEA un documento PDF
con el enlace al repositorio compartido de la pareja, indicando que la
solución de la Parte I se encuentra en la rama `analisis-diseno` y los
nombres completos de los dos miembros del equipo. La nomenclatura del
fichero debe ser `Apellido1Nombre1-Apellido2Nombre2-Prac3AD.pdf`,
manteniendo los apellidos en el mismo orden en ambos PDF para que sean
trazables como una única entrega de pareja. Sin esta entrega en PLATEA por
parte de ambos miembros, la práctica no se considerará entregada aunque el
repositorio contenga la solución completa.

---

## Qué se pide

El equipo debe resolver el problema descrito en el
[README principal](../README.md) como un ejercicio de concurrencia y
comunicación teórico, utilizando exclusivamente **paso de mensajes asíncronos
entre procesos** como única herramienta de coordinación. La solución debe
demostrar la comprensión del problema y la capacidad de diseñar una topología
de buzones y un conjunto de procesos correctos antes de escribir código.

La plantilla `solucion-analisis-diseno.md` contiene cuatro secciones. La
primera —análisis de los componentes concurrentes— se proporciona
parcialmente como punto de partida. Las tres restantes debe completarlas el
equipo.

### Sección 1 — Análisis: componentes concurrentes *(proporcionada parcialmente)*

Esta sección identifica los componentes concurrentes del sistema y establece
el punto de partida del diseño. Se proporcionan como referencia:

**Los procesos del sistema.** La solución involucra tres tipos de procesos
concurrentes: los `ProcesoUsuario` (clientes) que generan peticiones de E/S,
el `ServidorES` que centraliza todos los intercambios, y los tres gestores de
recurso (`GestorDisco`, `GestorImpresora`, `GestorRed`). Todos se describen en
el [README principal](../README.md). El equipo debe diseñar el ciclo de vida
completo de cada uno de ellos en las secciones posteriores.

**Los buzones de la topología.** Los buzones del sistema, con sus emisores y
receptores permitidos, están fijados por el enunciado y no son una decisión de
diseño del equipo: `buzón.peticiones.{alta, normal, baja}` (tres buzones, uno
por prioridad; emisor cualquier cliente, receptor el `ServidorES`),
`buzón.recurso.{disco, impresora, red}` (uno por recurso; emisor el
`ServidorES`, receptor el gestor correspondiente), `buzón.respuestas.servidor`
(único; emisores los tres gestores, receptor el `ServidorES`) y
`buzón.respuestas[id]` (uno por cliente; emisor el `ServidorES`, receptor el
cliente con identificador `id`). **Todos los buzones se suponen de capacidad
ilimitada**: la primitiva `enviar` nunca se bloquea por falta de hueco. Esta
simplificación permite centrar el diseño en la coordinación y las políticas
del `ServidorES` sin complicarlo con la gestión de capacidades de los
buzones.

**Restricciones estructurales.** El paso de mensajes es el único mecanismo de
coordinación permitido; no se permiten variables compartidas entre procesos.
El `ServidorES` centraliza todos los intercambios: los clientes no se
comunican nunca directamente con los gestores, ni los gestores con los
clientes. Esta centralización es estructural del problema.

### Sección 2 — Diseño de la topología de paso de mensajes

Esta es la sección más importante de la práctica. El equipo debe especificar
con precisión el diseño de la comunicación y la coordinación entre los
procesos, utilizando las abstracciones del modelo formal de paso de mensajes
(buzones de capacidad ilimitada y mensajes tipados) y las construcciones del
modelo, sin descender a detalles de la plataforma JMS ni del lenguaje de
implementación. Las construcciones disponibles son:

- **`enviar(buzón, mensaje)`** — deposita un mensaje en el buzón indicado.
  Como los buzones se suponen de capacidad ilimitada, `enviar` **no se
  bloquea nunca** por falta de hueco y retorna inmediatamente.
- **`recibir(buzón)`** — extrae y devuelve el siguiente mensaje del buzón.
  Se bloquea si el buzón está vacío, hasta que otro proceso deposite un
  mensaje.
- **`vacio(buzón)`** — devuelve `verdadero` si el buzón no contiene
  mensajes en el instante de la consulta y `falso` en caso contrario.
  Es una primitiva **no bloqueante** y sin efectos secundarios: permite
  al proceso inspeccionar el estado del buzón sin extraer mensajes.
  Útil en los procesos que no utilizan `select` (clientes y gestores)
  para, por ejemplo, condicionar la terminación o combinar comprobaciones
  antes de un `recibir` bloqueante.
- **`select`** — construcción de espera múltiple con guardas. Permite que
  un proceso espere simultáneamente sobre varios buzones y elija, entre
  los que tienen mensajes disponibles, cuál atender a continuación en
  función de las guardas que acompañan a cada rama. La forma general es:

  ```
  select
      when <guarda₁>, recibir(buzón₁) → <acciones₁>
      when <guarda₂>, recibir(buzón₂) → <acciones₂>
      ...
      when <guardaₙ>, recibir(buzónₙ) → <accionesₙ>
  end select
  ```

  Semántica: una rama está **habilitada** si su guarda es cierta *y* el
  buzón contiene al menos un mensaje. Si ninguna rama está habilitada, el
  proceso se bloquea hasta que alguna lo esté. Si hay varias habilitadas,
  se elige una conforme a la política del diseño (prioridad entre ramas,
  turno rotatorio, etc.) y se ejecuta su `recibir` seguido de sus
  acciones. Esta es la construcción central del `ServidorES` para
  implementar su política de recepción, tanto entre los tres buzones de
  prioridad como entre estos y `buzón.respuestas.servidor`.

La plantilla incluye subsecciones para cada aspecto del diseño.

**Buzones del sistema.** Para cada uno de los buzones descritos en la Sección
1, el equipo debe precisar: (i) el **tipo de mensajes** que transporta (solo
peticiones, solo respuestas, mixto con marcadores de terminación, etc.); y
(ii) qué procesos leen y escriben sobre él, consistentes con la topología
del enunciado. La capacidad no es objeto de diseño: todos los buzones se
suponen ilimitados (véase la Sección 1).

**Estructura de los mensajes.** La estructura de los mensajes **está
fijada por el enunciado** y se proporciona íntegramente en la plantilla
`solucion-analisis-diseno.md` (Sección 2.1). El equipo no decide los
campos de los mensajes. Esta decisión, que normalmente sería parte del
diseño, se cierra desde el principio por dos motivos:

- **Uniformidad entre equipos.** Los tests de corrección construyen,
  inyectan e inspeccionan mensajes por los buzones. Deben poder hacerlo
  sin conocer las decisiones particulares de cada equipo.
- **Correspondencia con el código.** En la Parte II, cada estructura se
  materializa como una clase Java (record inmutable) que el profesor
  suministra ya implementada en la plantilla de la rama `implementacion`,
  junto con una utilidad de **serialización JSON** que traduce cada
  instancia al contenido textual del mensaje JMS (`TextMessage`) y
  viceversa. El equipo no construye ni modifica ni las clases ni el JSON.

La tarea del equipo es diseñar la **lógica** de los procesos apoyándose en
los campos que las estructuras proporcionadas ofrecen; no añadir ni
renombrar campos.

**Política anti-inanición mediante `select`.** El `ServidorES` es el único
proceso que centraliza la comunicación del sistema, y debe resolver con la
construcción `select` el problema de atender simultáneamente a los tres
buzones de prioridad (y, si el diseño lo requiere, también al buzón
`buzón.respuestas.servidor`). El equipo debe:

- **Diseñar las ramas del `select`** que resuelven la recepción en el
  `ServidorES`: una rama por cada buzón del que el servidor consume,
  indicando para cada una su guarda, la primitiva `recibir` asociada y
  las acciones que siguen a la recepción.
- **Formular las guardas** que expresan la política anti-inanición, de
  forma que ninguna petición quede sin atender indefinidamente aun en
  presencia de flujo continuo de peticiones de mayor prioridad. El
  equipo elige el mecanismo concreto —envejecimiento (*aging*) que
  promociona peticiones antiguas, cuotas que obligan a atender un
  número mínimo de peticiones de niveles inferiores por cada bloque de
  prioridad superior, turnos rotatorios con prioridad corregida, u
  otro— y lo codifica como guardas sobre variables locales del
  servidor (contadores de cuota, marcas de tiempo, banderas de
  promoción) que se actualizan en las acciones de cada rama.
- **Justificar la desambiguación** cuando varias ramas estén habilitadas
  simultáneamente: qué criterio de selección aplica la política y por
  qué garantiza progreso para toda petición.

La Sección 4 debe justificar la corrección del mecanismo elegido.

**Detección de peticiones vencidas.** El equipo debe definir cómo el
`ServidorES` sella cada petición con la hora de envío, cómo calcula el tiempo
total transcurrido cuando recibe la respuesta del gestor, y cómo contrasta ese
tiempo contra el umbral asociado a la prioridad de la petición. Debe
precisarse en qué momento del ciclo de vida de la petición se realiza cada
uno de estos pasos y qué información adicional (si procede) se añade al
mensaje de respuesta para que el cliente pueda distinguir entre una petición
completada dentro de plazo y una petición vencida.

**Terminación ordenada.** El equipo debe definir cómo finaliza la simulación
de forma que todos los procesos terminen limpiamente, ningún mensaje quede
pendiente en los buzones, y ningún proceso quede bloqueado indefinidamente en
una primitiva `recibir`. El patrón recomendado es el de la **píldora
envenenada** (*poison pill*): un mensaje distinguido que, depositado en un
buzón, señaliza al receptor que debe terminar su bucle. El diseño debe
especificar: (i) qué proceso genera los mensajes de terminación; (ii) a qué
buzones se envían; (iii) en qué orden; y (iv) cómo cada receptor distingue la
píldora de un mensaje ordinario y responde a ella.

### Sección 3 — Pseudocódigo

El equipo debe presentar el pseudocódigo completo de todos los procesos del
sistema. Para cada proceso se desarrollará la lógica interna utilizando las
primitivas y construcciones del modelo formal —`enviar(buzón, mensaje)`,
`recibir(buzón)`, `vacio(buzón)` y, en el `ServidorES`, la sentencia
`select` con las guardas que implementen la política definida en la
Sección 2—, las estructuras de datos locales necesarias y la manipulación
de los campos de los mensajes definidos en la Sección 2. La coherencia
entre la Sección 2 y el pseudocódigo es imprescindible: cada buzón
declarado debe utilizarse en al menos un proceso, y cada buzón referenciado
en el pseudocódigo debe estar descrito en la Sección 2.

Los procesos a desarrollar son:

```
proceso ProcesoUsuario(id, ...):
    // Ciclo de vida completo: a diseñar por el equipo
    // Debe generar peticiones, enviarlas al buzón de la prioridad
    // correspondiente y esperar la respuesta en su buzón privado.

proceso ServidorES(...):
    // Bucle principal: a diseñar por el equipo
    // Recepción con anti-inanición, enrutado a gestores, recogida de
    // respuestas, detección de vencimientos y distribución al cliente.

proceso GestorDisco(...):
proceso GestorImpresora(...):
proceso GestorRed(...):
    // Para cada gestor: bucle que recibe del buzón de su recurso,
    // respeta la semántica de acceso del recurso (ver README) y
    // deposita las respuestas en buzón.respuestas.servidor.
```

Si el diseño del equipo requiere algún proceso auxiliar (por ejemplo, un
proceso dedicado al control de vencimientos o un proceso que genere los
mensajes de terminación al cumplirse el tiempo de simulación), deberá incluir
también su pseudocódigo.

El pseudocódigo debe cubrir la finalización ordenada de todos los procesos
conforme al patrón definido en la Sección 2.

### Sección 4 — Justificación

El equipo debe argumentar cada decisión de diseño relevante. Para cada
aspecto, la justificación debe explicar no solo qué se hace sino qué
ocurriría en su ausencia.

- **Diseño del `select` del `ServidorES`.** Por qué las ramas y las guardas
  elegidas cubren todas las situaciones en las que el servidor debe
  intervenir (recepción de peticiones de las tres prioridades y, si el
  diseño lo requiere, recogida de respuestas de los gestores). Qué
  ocurriría si faltara alguna rama o si las guardas no desambiguaran
  correctamente el caso de varias ramas simultáneamente habilitadas.
- **Política anti-inanición.** Por qué las guardas del `select` garantizan
  que ninguna petición queda sin atender indefinidamente. Debe presentarse
  un argumento informal de corrección: para toda secuencia finita de
  peticiones, toda petición acaba siendo atendida en un número finito de
  iteraciones del bucle del `ServidorES`.
- **Detección de vencimientos.** Por qué el mecanismo elegido detecta
  correctamente todas las peticiones que superan su umbral y no marca como
  vencidas peticiones que sí cumplieron el plazo.
- **Terminación ordenada.** Por qué el patrón elegido garantiza que todos los
  procesos terminan, que ningún proceso queda bloqueado indefinidamente en
  una primitiva `recibir`, y que no se pierden mensajes en los buzones.
- **Centralización en el `ServidorES`.** Confirmación de que el diseño no
  introduce ningún atajo entre clientes y gestores, y que todo mensaje del
  sistema pasa por el `ServidorES`.

---

## Evaluación

La calificación de esta primera parte se basa en los siguientes criterios.

### Corrección del diseño de coordinación (35 %)

El `select` del `ServidorES` está bien formado: cubre todos los buzones
que debe observar, las guardas y las acciones asociadas a cada rama son
correctas, y la política de desambiguación entre ramas simultáneamente
habilitadas está justificada. La política anti-inanición queda codificada
íntegramente mediante las guardas del `select` y las primitivas del
modelo. El mecanismo de detección de peticiones vencidas es correcto y se
integra de forma natural con los campos `instanteEnvio`, `prioridad` y
`vencida` de las estructuras proporcionadas. La terminación ordenada
garantiza que todos los procesos terminan sin bloqueos indefinidos ni
pérdidas de mensajes.

### Diseño de los procesos (20 %)

Se ha definido el ciclo de vida completo de los tres tipos de procesos
(clientes, `ServidorES` y gestores) con claridad. La división de
responsabilidades entre procesos respeta la centralización en el `ServidorES`
y el modo de acceso de cada recurso. Cada proceso realiza únicamente las
tareas que le corresponden, sin invadir las responsabilidades de los demás.
Cualquier proceso auxiliar introducido por el equipo está justificado.

### Completitud del pseudocódigo (20 %)

El pseudocódigo cubre todos los escenarios del enunciado: generación y envío
de peticiones por los clientes, recepción con prioridad y anti-inanición en
el `ServidorES`, enrutado a gestores, procesamiento respetando el modo de
cada recurso, devolución de respuestas, detección de vencimientos,
distribución al cliente solicitante y terminación ordenada. El pseudocódigo
distingue claramente las variables locales de cada proceso, utiliza las
primitivas de paso de mensajes de forma precisa y es coherente con los
buzones y mensajes definidos en la Sección 2.

### Calidad de la justificación (15 %)

Cada decisión tiene una justificación clara que demuestra comprensión del
problema de comunicación y coordinación que resuelve. Las justificaciones
son técnicamente precisas y explican no solo qué hace cada elemento sino qué
ocurriría en su ausencia (pérdida de mensajes, bloqueos indefinidos,
inanición, incorrección en la detección de vencimientos). La demostración
informal de corrección de la política anti-inanición y del patrón de
terminación es convincente.

### Claridad y presentación (10 %)

El documento está bien organizado, utiliza notación consistente, y el
pseudocódigo es legible y no ambiguo. Se distinguen claramente los buzones,
los mensajes y las variables locales de cada proceso. La estructura del
documento sigue la plantilla proporcionada.
