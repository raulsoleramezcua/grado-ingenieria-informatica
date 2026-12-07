# Práctica 3: Simulación de un Sistema de Gestión de E/S  
<div align="center">

## Paso de Mensajes y JMS

</div>

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)

> **Práctica en pareja.** Esta práctica se realiza en equipos de dos personas.
> La pareja puede formarse libremente: no es necesario pertenecer al mismo
> grupo de teoría ni al mismo grupo de prácticas. Ambos miembros son
> responsables solidarios del análisis, el diseño y la implementación.
> El repositorio de entrega es compartido; las instrucciones de colaboración
> se detallan en el paso 3 de la configuración. **La evaluación es grupal:
> para que el equipo sea evaluado, ambos miembros deben completar la entrega
> en Platea y cumplir los requisitos del repositorio en el GitLab de la
> asignatura.**

---

## Configuración del repositorio

### Paso 1. Clonar el proyecto desde GitLab

El proyecto base de la práctica está publicado en GitLab en la siguiente
dirección:

> **https://gitlab.com/ssccdd/curso2025-26/practicapasomensajes**

Para obtener una copia local, abre IntelliJ y selecciona
**File → New → Project from Version Control**. En el campo **URL**, introduce
la dirección del repositorio:
`https://gitlab.com/ssccdd/curso2025-26/practicapasomensajes.git`. En **Directory**,
elige la carpeta donde quieras guardar el proyecto. Pulsa **Clone**. Si GitLab
te solicita autenticación, introduce tus credenciales. Una vez completada la
clonación, IntelliJ abrirá automáticamente el proyecto.

### Paso 2. Verificar las ramas del proyecto

El proyecto base contiene dos ramas de entrega además de `main`:

- `analisis-diseno` — rama de entrega de la Parte I (solución teórica por paso
  de mensajes). Solo se fusiona (*merge*) en ella cuando el trabajo está listo
  para entregar; no se desarrolla directamente sobre ella.
- `implementacion` — rama de entrega de la Parte II (implementación con JMS).
  Mismo criterio: no se desarrolla directamente sobre ella.

Además de estas ramas compartidas, **cada miembro del equipo debe crear su
propia rama personal de desarrollo** antes de empezar a trabajar. El nombre de
la rama debe seguir el esquema `dev-nombre-apellido`, por ejemplo:
`dev-ana-garcia`. El trabajo del día a día se realiza sobre esta rama personal;
las ramas de entrega reciben únicamente los commits consolidados mediante
*merge*.

Para ver las ramas disponibles, mira la esquina inferior derecha de la ventana
de IntelliJ, donde aparece el nombre de la rama activa (normalmente `main`).
Haz clic sobre él y verás todas las ramas del proyecto. Las ramas remotas
aparecen bajo **Remote Branches**; al hacer clic en una y seleccionar
**Checkout**, IntelliJ crea una rama local vinculada a la remota. Para crear
vuestra rama personal, usad **Git → New Branch** e introducid el nombre
`dev-nombre-apellido`.

### Paso 3. Crear y vincular el repositorio compartido de la pareja

A diferencia de las prácticas individuales, esta práctica requiere que los dos
miembros trabajen sobre un único repositorio compartido alojado en el servidor
de la asignatura (`http://suleiman.ujaen.es:8011`).

**Crear el repositorio compartido.** Uno de los dos miembros —el que figure
como responsable del equipo— crea un proyecto vacío en su cuenta de
`http://suleiman.ujaen.es:8011`. A continuación, en la configuración del
proyecto (pestaña **Members**), añade al otro miembro con rol **Maintainer**,
de modo que ambos tengan permisos de escritura.

**Eliminar el remote original y apuntar al repositorio compartido.** En
IntelliJ, ve a **Git → Manage Remotes**. Elimina el remote `origin` que apunta
al GitLab de la asignatura. Añade un nuevo remote con nombre `origin` que
apunte a la URL de vuestro proyecto compartido, con un formato similar a
`http://suleiman.ujaen.es:8011/usuario-responsable/practicapasomensajes.git`. Confirmad
que el otro miembro también configura este mismo remote en su copia local.

**Subir las ramas al repositorio compartido.** Usad **Git → Push**
(`Ctrl+Shift+K`) y aseguraos de que se incluyen las tres ramas de la
asignatura (`main`, `analisis-diseno`, `implementacion`) y las dos ramas
personales de desarrollo (`dev-nombre-apellido` de cada miembro). Una vez
subidas, ambos miembros deben poder ver las cuatro ramas en el panel
**Remote Branches** de IntelliJ.

### Flujo de trabajo habitual

El trabajo del día a día se realiza siempre sobre la rama personal
`dev-nombre-apellido`. El esquema es el siguiente:

**Desarrollo en la rama personal.** Comprobad que tenéis activa vuestra rama
personal antes de empezar (`git switch dev-nombre-apellido` o mediante el
selector de IntelliJ). Guardad los ficheros modificados, abrid la ventana de
commit con **Git → Commit** (`Ctrl+K`), seleccionad los ficheros, escribid un
mensaje descriptivo y pulsad **Commit**. Para enviar los commits al repositorio
compartido, usad **Git → Push** (`Ctrl+Shift+K`). Podéis hacer tantos commits
como necesitéis en vuestra rama sin afectar al trabajo del otro miembro.

**Sincronización entre miembros.** Si necesitáis incorporar los cambios que el
otro miembro ha subido a su rama, usad **Git → Fetch All** para actualizar las
referencias remotas y, a continuación, haced *merge* de la rama de vuestro
compañero en la vuestra desde **Git → Merge**. Coordinaros para no modificar
los mismos ficheros simultáneamente sin haberos sincronizado antes. Ante un
conflicto de fusión, IntelliJ os guiará para resolverlo desde la herramienta
**Git → Resolve Conflicts**.

**Fusión a la rama de entrega.** Cuando el trabajo de una entrega esté
terminado y revisado por los dos miembros, hay que integrar los cambios en la
rama de entrega correspondiente. El procedimiento es el siguiente:

1. Aseguraos de que vuestra rama personal tiene todos los commits subidos al
   repositorio compartido (**Git → Push**).
2. Cambiad a la rama de entrega: `analisis-diseno` para la Parte I,
   `implementacion` para la Parte II (**Git → Branches → Checkout**).
3. Haced *merge* de la rama personal de cada miembro en la rama de entrega:
   **Git → Merge** y seleccionad `dev-nombre-apellido`. Repetid la operación
   para la rama del otro miembro.
4. Resolved los posibles conflictos desde **Git → Resolve Conflicts**.
5. Subid la rama de entrega al repositorio compartido (**Git → Push**).

Antes de considerar la entrega finalizada, revisad conjuntamente que el
contenido de la rama es correcto y completo: que el pseudocódigo o la
implementación responde a todos los requisitos del enunciado y que ambos
miembros están de acuerdo con el resultado. No editéis ficheros directamente
sobre la rama de entrega; realizad las correcciones en la rama personal y
volved a fusionar.

---

## Preparación del entorno de ejecución

La Parte II de la práctica requiere un intermediario **Apache ActiveMQ** para
el intercambio de mensajes JMS entre emisores y receptores. El proyecto
incluye un `docker-compose.yml` y la configuración del broker en
`broker-conf/`, de forma que cada miembro del equipo puede levantar una
instancia local con una única orden. Al tratarse de una práctica en pareja,
el documento detalla también cómo compartir un único broker entre los dos
miembros (red local o Internet mediante túnel) y recuerda que la **entrega
final debe apuntar al servidor de la asignatura `sinbad2.ujaen.es:8030`**.

📄 **[Instrucciones completas para preparar el entorno ActiveMQ](docs/entorno-activemq.md)**

Revisad este documento antes de abordar la parte de implementación: explica
los requisitos previos, el arranque del contenedor, los cuatro escenarios de
despliegue para la pareja y el cambio de broker desde la clase `Constantes`.

---

## Descripción del problema

### Contexto

En un sistema operativo, los procesos de usuario no acceden directamente al
hardware cuando necesitan realizar una operación de E/S: depositan una
**petición** en el núcleo y quedan bloqueados hasta que un **controlador de
dispositivo** (*device driver*) la resuelve. Los sistemas reales gestionan de
esta manera recursos muy distintos entre sí —un disco que admite múltiples
lecturas concurrentes pero escrituras excluyentes, una impresora que procesa
peticiones una a una, una red que acepta un número limitado de conexiones
simultáneas— y deben atender a la vez peticiones con distinto grado de
urgencia: las del sistema y los procesos de tiempo real priman sobre las
interactivas del usuario, y éstas sobre las peticiones diferidas (batch).

Esta práctica modela ese escenario mediante **paso de mensajes asíncronos** y
una arquitectura **cliente/servidor centralizada**: todos los intercambios del
sistema pasan por un único proceso servidor, el `ServidorES`, que actúa a la
vez como dispatcher de peticiones y como distribuidor de respuestas. La Parte I
(análisis y diseño) se resuelve exclusivamente con las primitivas formales del
modelo de paso de mensajes; la Parte II (implementación) traduce esa solución
a **Java Message Service (JMS)** con el broker **Apache ActiveMQ Classic**
desplegado en el servidor de la asignatura.

### Arquitectura general

![Arquitectura teórica del sistema](docs/img/arquitectura-general.svg)

El sistema está formado por tres tipos de procesos, ninguno de los cuales
comparte memoria con los demás: toda la coordinación se realiza mediante
**buzones** (canales asíncronos acotados o no, según el uso).

| Rol | Proceso | Multiplicidad | Responsabilidad |
|---|---|---|---|
| Cliente | `ProcesoUsuario` | `NUM_CLIENTES` | Genera peticiones de E/S dirigidas a uno de los recursos y con una prioridad determinada. Queda bloqueado en su buzón privado hasta recibir la respuesta. |
| Servidor | `ServidorES` | 1 | Único punto por el que pasa cualquier mensaje del sistema. Recibe las peticiones de los clientes respetando el orden de prioridad, las enruta al gestor del recurso adecuado, recoge después las respuestas de los gestores y las distribuye al buzón privado del cliente solicitante. Aplica la política anti-inanición y detecta las peticiones vencidas. |
| Gestor | `GestorDisco`, `GestorImpresora`, `GestorRed` | 1 por recurso | Consume las peticiones del buzón de su recurso, las ejecuta respetando el modo de acceso propio del recurso y devuelve la respuesta al `ServidorES` por el buzón compartido `buzón.respuestas.servidor`. |

**Centralización estricta.** Los clientes no se comunican nunca directamente con
los gestores, y los gestores no devuelven respuestas directamente a los
clientes. Todo mensaje del sistema atraviesa el `ServidorES`. Esta centralización
es una condición del enunciado, no una opción de diseño.

### Recursos gestionados

La descripción de cada recurso fija su **comportamiento observable** —qué
peticiones pueden ejecutarse en paralelo y cuáles se excluyen—, pero no
prescribe la estructura interna del gestor. El equipo decide cómo organizar los
procesos y buzones internos del gestor para cumplir esa semántica.

**Disco (`GestorDisco`) — modo lectores–escritores con prioridad a lectores.**
El disco admite simultáneamente múltiples peticiones de **lectura**, pero una
petición de **escritura** es mutuamente excluyente con cualquier otro acceso
(lectura o escritura). Si al liberar el recurso hay lectores y escritores
esperando, los lectores pasan primero. Esta política de preferencia a lectores
es consciente: maximiza el paralelismo a costa de admitir, en principio, la
inanición de los escritores si el flujo de lecturas no cesa.

**Impresora (`GestorImpresora`) — modo exclusivo FIFO.** La impresora procesa
una única petición en cada instante. El orden de atención respeta el orden de
llegada al buzón `buzón.recurso.impresora`.

**Red (`GestorRed`) — modo compartido acotado.** La red admite hasta
`K_CONEXIONES` peticiones simultáneas. Cuando el recurso alcanza ese límite,
las peticiones adicionales esperan en el buzón hasta que alguna termine. Las
peticiones son independientes entre sí (no requieren coordinación mutua, a
diferencia del disco).

### Niveles de prioridad

Toda petición lleva asociado uno de tres niveles de prioridad —alta, normal o
baja— que el cliente fija al generarla. La prioridad se materializa en la
topología del sistema mediante **tres buzones físicos distintos**
(`buzón.peticiones.alta`, `buzón.peticiones.normal` y `buzón.peticiones.baja`).
Cualquier cliente puede enviar a cualquiera de los tres según la prioridad de
la petición concreta que genera.

Cada nivel de prioridad tiene asociado un **tiempo máximo de respuesta**: un
umbral que, de superarse entre el envío de la petición y la recepción de su
respuesta por el cliente, convierte la petición en **vencida**. Los tiempos
máximos son más estrictos para la prioridad alta y más laxos para la baja.

### Papel del `ServidorES`

Además de centralizar los intercambios, el `ServidorES` es el responsable de
dos decisiones de diseño que el equipo debe resolver:

**Política anti-inanición.** Debe garantizar que ninguna petición queda sin
atender indefinidamente, aun en presencia de un flujo continuo de peticiones
de mayor prioridad. La estrategia concreta —envejecimiento (*aging*) que
promociona peticiones antiguas, cuotas que obligan a atender peticiones de
niveles inferiores cada cierto número de peticiones de mayor prioridad, u otro
mecanismo expresable con paso de mensajes— es una decisión de diseño del
equipo, que debe justificar en el documento de análisis.

**Detección de peticiones vencidas.** Debe sellar cada petición con su hora de
envío y, al procesar la respuesta correspondiente, contrastar el tiempo total
contra el tiempo máximo asociado a la prioridad de la petición. Cuando una
petición supera ese umbral, el `ServidorES` la contabiliza como vencida de
manera diferenciada respecto a las que finalizan dentro de plazo.

### Restricciones estructurales

La solución debe cumplir las siguientes restricciones **estructurales** del
problema, independientes del mecanismo de comunicación o lenguaje de
implementación concretos.

**Mecanismo de comunicación.** El único mecanismo permitido para la
comunicación entre procesos es el **paso de mensajes asíncronos**. No se
permiten variables compartidas entre procesos; toda la coordinación transita
por los buzones de la arquitectura.

**Centralización en el `ServidorES`.** Todos los intercambios deben pasar por
el `ServidorES`: los clientes no envían mensajes a los gestores, los gestores
no envían respuestas directamente a los clientes, ni siquiera como atajo.
Cualquier solución que incumpla esta restricción se considerará incorrecta.

**Política anti-inanición explícita.** La solución debe incluir un mecanismo
explícito —no dependiente del azar— que garantice que ninguna petición queda
sin atender indefinidamente. El mecanismo debe describirse y justificarse en
el documento de análisis y diseño.

**Detección de peticiones vencidas.** La solución debe medir el tiempo total
que cada petición pasa en el sistema y contrastarlo contra el umbral asociado
a su prioridad, contabilizando las vencidas de forma diferenciada.

Las restricciones específicas del modelo teórico (semántica de las primitivas
`enviar`/`recibir`, terminación ordenada, etc.) se detallan en el documento de
análisis y diseño. Las restricciones específicas de la plataforma de
implementación (JMS, gestión de sesiones, parámetros concretos del escenario
de evaluación) se detallan en el documento de implementación.

---

## Entregas de la práctica

La práctica se divide en dos entregas sucesivas, cada una trabajada en su
propia rama del repositorio. Ambos miembros del equipo contribuyen a las dos
entregas.

### Parte I — Análisis y diseño

En esta primera entrega, el equipo resuelve el problema como un ejercicio
teórico de paso de mensajes asíncronos: identifica los buzones necesarios,
define la estructura de los mensajes, desarrolla el pseudocódigo de los
procesos y justifica las decisiones de diseño (política anti-inanición,
detección de peticiones vencidas, terminación ordenada). El trabajo se
realiza en la rama `analisis-diseno` del repositorio.

📄 **[Instrucciones completas para el análisis y diseño](docs/analisis-diseno.md)**

### Parte II — Implementación

En esta segunda entrega, el equipo implementa en Java la solución diseñada en
la Parte I, utilizando JMS contra el broker Apache ActiveMQ. La implementación
debe ser coherente con el análisis y diseño entregado. La evaluación se
realiza mediante tests JUnit que no se proporcionan al equipo, pero cuyo
alcance se describe en detalle en el documento de implementación. El trabajo
se realiza en la rama `implementacion` del repositorio.

📄 **[Instrucciones completas para la implementación](docs/implementacion.md)**
