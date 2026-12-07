# Entorno de ejecución con Apache ActiveMQ

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)

> Este documento describe cómo preparar el entorno de ejecución necesario para
> desarrollar y probar la **Parte II — Implementación (JMS)** de la práctica.
> La práctica se realiza en **pareja**, por lo que en el apartado 4 se detallan
> distintas configuraciones del intermediario según dónde se encuentren los
> dos miembros del equipo.
>
> **Antes de la entrega final, la aplicación debe ejecutarse contra el servidor
> de la asignatura en `sinbad2.ujaen.es:8030`.** Los escenarios locales (A, B y
> C) son únicamente para el desarrollo y las pruebas previas.

---

## Índice

1. [Introducción](#1-introducción)
2. [Requisitos previos](#2-requisitos-previos)
3. [Arranque del intermediario local](#3-arranque-del-intermediario-local)
4. [Escenarios de trabajo para la pareja](#4-escenarios-de-trabajo-para-la-pareja)
   - [4.1 Escenario A — Desarrollo individual](#41-escenario-a--desarrollo-individual)
   - [4.2 Escenario B — Broker compartido en red local](#42-escenario-b--broker-compartido-en-red-local)
   - [4.3 Escenario C — Broker compartido por Internet](#43-escenario-c--broker-compartido-por-internet)
   - [4.4 Escenario D — Servidor de entrega (obligatorio antes de entregar)](#44-escenario-d--servidor-de-entrega-obligatorio-antes-de-entregar)
5. [Cambio de broker desde la clase `Constantes`](#5-cambio-de-broker-desde-la-clase-constantes)
6. [Detención del intermediario y limpieza](#6-detención-del-intermediario-y-limpieza)
7. [Diagnóstico de problemas frecuentes](#7-diagnóstico-de-problemas-frecuentes)

---

## 1. Introducción

La Parte II de la práctica sustituye el canal del modelo formal de paso de
mensajes por una **cola JMS** (`javax.jms.Queue`) gestionada por un
intermediario de mensajes. El intermediario elegido para la asignatura es
[**Apache ActiveMQ Classic**](https://activemq.apache.org/components/classic/)
versión 5.18.6. Los procesos emisores publican sus peticiones de E/S en esa
cola mediante `MessageProducer.send()`; los procesos receptores las retiran
mediante `MessageConsumer.receive()`. El broker se encarga del almacenamiento
intermedio y del orden de entrega de los mensajes; cualquier acotación o
control de capacidad relevante para la lógica de la práctica se resuelve en
el código del equipo, no en la configuración del broker.

El proyecto incluye los ficheros necesarios para arrancar un intermediario
**local** mediante Docker Compose: `docker-compose.yml` en la raíz y la
configuración del broker en `broker-conf/activemq.xml`. Con una única orden
se levanta un contenedor que reproduce fielmente el entorno del servidor de
la asignatura, lo que permite al equipo desarrollar y depurar sin depender de
la red universitaria.

![Arquitectura del entorno local con Docker][img-entorno-local]

Dado que la práctica es en pareja, ambos miembros necesitan probar la
solución contra el **mismo** intermediario para verificar que los emisores y
receptores cooperan correctamente. Por ese motivo, este documento presenta
cuatro escenarios de despliegue: desde el trabajo individual hasta el
despliegue definitivo en el servidor de la asignatura.

![Escenarios de despliegue del broker para la pareja][img-escenarios]

---

## 2. Requisitos previos

Cada miembro del equipo debe disponer del siguiente software instalado en su
máquina de desarrollo:

- [**Docker Desktop**](https://www.docker.com/products/docker-desktop/)
  (macOS, Windows) o Docker Engine + Docker Compose (Linux). El intermediario
  se ejecutará dentro de un contenedor, por lo que no es necesario instalar
  ActiveMQ directamente en el sistema.
- **Java 25** (JDK), coherente con el resto de la asignatura y con el
  `pom.xml` proporcionado.
- **Maven 3.9+** (integrado en IntelliJ, o instalación independiente).
- Un cliente de Git (IntelliJ incorpora uno; también vale la línea de
  comandos).

Verificad cada herramienta desde un terminal:

```bash
docker --version
docker compose version
java --version
mvn --version
```

Si alguno de los comandos falla, detened el trabajo e instalad la herramienta
correspondiente antes de continuar.

---

## 3. Arranque del intermediario local

Desde la **raíz del proyecto** (la carpeta que contiene `docker-compose.yml`),
ejecutad:

```bash
docker compose up -d
```

Este comando realiza las siguientes operaciones:

1. Descarga la imagen `apache/activemq-classic:5.18.6` desde Docker Hub
   (únicamente la primera vez; en ejecuciones posteriores se usa la imagen
   local cacheada).
2. Crea y arranca un contenedor llamado `activemq-practica3`.
3. Monta el fichero `broker-conf/activemq.xml` dentro del contenedor en modo
   solo lectura, de forma que cualquier cambio en la configuración se
   aplique con reiniciar el contenedor, sin reconstruir la imagen.
4. Expone en la máquina anfitriona los puertos `61616` (protocolo OpenWire
   para la conexión JMS desde Java) y `8161` (consola web de administración).
5. Crea un volumen nombrado `activemq-practica3-datos` para la persistencia
   de los mensajes en disco (KahaDB).

Para comprobar que el contenedor está en ejecución:

```bash
docker compose ps
```

Debe aparecer una línea con el servicio `activemq` en estado `running` o
`healthy`. Si queréis seguir los logs del intermediario en directo (útil
para diagnosticar problemas), ejecutad:

```bash
docker compose logs -f
```

### Verificación desde la consola web

Una vez arrancado el contenedor, abrid en el navegador:

```
http://localhost:8161
```

Las credenciales por defecto son `admin` / `admin`. Desde la consola podréis
ver en todo momento las colas y temas activos, el número de mensajes
pendientes y consumidos, y los productores y consumidores conectados. Es una
herramienta indispensable durante el desarrollo para validar que los
emisores están publicando y los receptores están consumiendo según lo
esperado.

### Verificación desde la aplicación Java

La URL de conexión JMS desde la aplicación es:

```
tcp://localhost:61616
```

Este valor es el que debe tener la constante `URL_BROKER` de la clase
`Constantes` durante el desarrollo local. El apartado 5 detalla cómo alternar
entre el broker local y el servidor de entrega.

---

## 4. Escenarios de trabajo para la pareja

Al ser la práctica en pareja, los dos miembros del equipo necesitan
coordinar sus pruebas contra un intermediario **común**. A continuación se
describen cuatro escenarios posibles, ordenados de menor a mayor alcance.
Cada equipo elige el escenario que mejor se adapta a su situación (misma
casa, redes distintas, etc.), pero el **Escenario D es obligatorio antes de
cada entrega**.

### 4.1 Escenario A — Desarrollo individual

Cada miembro arranca su propio contenedor en su máquina y conecta su
aplicación Java a `tcp://localhost:61616`. Ambos trabajan de forma
independiente, sobre colas que residen en brokers distintos y que no se
comunican entre sí.

**Cuándo usarlo.** Al principio, mientras cada uno explora la API JMS,
escribe los primeros productores/consumidores y comprueba que su clase
compila y envía o recibe un mensaje suelto. No sirve para validar la
simulación completa, porque los emisores y receptores están en brokers
distintos.

**Configuración.** No requiere nada adicional: basta con `docker compose up
-d` en la máquina de cada miembro y `URL_BROKER = URL_BROKER_LOCAL`.

### 4.2 Escenario B — Broker compartido en red local

Uno de los dos miembros (lo llamaremos **anfitrión**) arranca el contenedor
en su máquina; el otro (**invitado**) apunta su aplicación Java a la
dirección IP del anfitrión dentro de la red local. Ambos trabajan sobre
**el mismo broker** y, por tanto, sobre **las mismas colas**.

**Cuándo usarlo.** Cuando los dos miembros se encuentran físicamente en el
mismo sitio (laboratorio, piso compartido, misma Wi-Fi) y necesitan probar
la simulación completa (emisores de un miembro, receptores del otro, por
ejemplo).

**Pasos en la máquina del anfitrión:**

1. Arrancar el contenedor con `docker compose up -d`. La configuración
   proporcionada ya escucha en `0.0.0.0:61616`, por lo que el broker acepta
   conexiones desde otras máquinas de la red.
2. Averiguar la dirección IP local. En macOS y Linux:

   ```bash
   ipconfig getifaddr en0        # macOS (Wi-Fi)
   hostname -I                   # Linux
   ```

   En Windows, desde PowerShell:

   ```powershell
   Get-NetIPAddress -AddressFamily IPv4
   ```

   Anotad la dirección (por ejemplo, `192.168.1.50`).
3. Permitir el tráfico entrante en el puerto `61616` en el cortafuegos del
   sistema operativo. En macOS: *Ajustes del sistema → Red → Firewall*.
   En Windows: *Firewall de Windows Defender → Reglas de entrada → Nueva
   regla*. En Linux (Ubuntu/Fedora): `sudo ufw allow 61616/tcp` o el
   equivalente con `firewalld`.

**Pasos en la máquina del invitado:**

En `Constantes.java`, definir una constante adicional con la IP del
anfitrión y hacer que `URL_BROKER` apunte a ella durante las pruebas
compartidas:

```java
public static final String URL_BROKER_COMPAÑERO =
        "tcp://192.168.1.50:61616";

public static final String URL_BROKER = URL_BROKER_COMPAÑERO;
```

**Limitaciones.** Ambos miembros deben estar en la misma red (idealmente la
misma Wi-Fi o el mismo conmutador). Si el router aísla clientes entre sí
(*client isolation*) o si alguno está en una red corporativa o de la
universidad, este escenario no funcionará; en ese caso, pasad al Escenario
C.

### 4.3 Escenario C — Broker compartido por Internet

Uno de los dos miembros arranca el contenedor en su máquina y **expone** el
puerto `61616` a Internet mediante un túnel seguro. El otro miembro conecta
su aplicación a la dirección pública que proporciona el túnel. Ambos
trabajan sobre el mismo broker, igual que en el escenario B, pero sin
necesidad de estar en la misma red.

> **⚠ Aviso de seguridad.** No abráis el puerto `61616` directamente en el
> router (port forwarding) ni publiquéis la dirección pública en ningún
> sitio. La configuración del broker no incluye autenticación para el
> protocolo OpenWire, así que cualquiera que la conozca podría publicar
> mensajes. Usad siempre un túnel cifrado y terminadlo cuando acabéis las
> pruebas.

Se recomiendan, por orden de sencillez, las siguientes opciones:

**Opción C.1 — Tailscale (recomendada).** Tailscale es una red privada
virtual (VPN) de malla, gratuita para uso personal, que no requiere abrir
puertos del router. Ambos miembros instalan el cliente de Tailscale, inician
sesión con la misma cuenta (o se invitan mutuamente a una red compartida) y
obtienen una IP privada estable en el rango `100.x.y.z`. A partir de ese
momento, la IP del anfitrión dentro de Tailscale funciona exactamente igual
que una IP de red local: el invitado apunta su `URL_BROKER` a
`tcp://100.x.y.z:61616` y el tráfico viaja cifrado por Internet. Enlace:
<https://tailscale.com/>.

**Opción C.2 — ngrok TCP.** ngrok es un servicio de túneles que, en su plan
gratuito, permite exponer un puerto TCP arbitrario a Internet. Tras
registrarse y obtener un token, el anfitrión ejecuta:

```bash
ngrok tcp 61616
```

ngrok devuelve una dirección pública del tipo `tcp://0.tcp.eu.ngrok.io:12345`.
El invitado usa esa dirección como `URL_BROKER`. Enlace:
<https://ngrok.com/>.

**Opción C.3 — Cloudflare Tunnel (cloudflared).** Alternativa gratuita sin
límites de sesión, algo más laboriosa de configurar. Enlace:
<https://developers.cloudflare.com/cloudflare-one/connections/connect-networks/>.

**Configuración en el invitado (igual que en el escenario B, pero con la
dirección del túnel):**

```java
public static final String URL_BROKER_TUNEL =
        "tcp://100.64.12.5:61616";           // ejemplo con Tailscale

public static final String URL_BROKER = URL_BROKER_TUNEL;
```

### 4.4 Escenario D — Servidor de entrega (obligatorio antes de entregar)

El departamento tiene desplegado un intermediario ActiveMQ accesible desde
la red universitaria y desde Internet:

| Parámetro | Valor |
|---|---|
| **URL de conexión JMS** | `tcp://sinbad2.ujaen.es:8030` |
| **Autenticación** | No se requiere usuario ni contraseña |
| **Consola web** | No accesible desde fuera del servidor |

> **Obligatorio.** Antes de hacer *merge* de la rama `implementacion` con la
> rama personal y considerar la entrega finalizada, los dos miembros deben
> ejecutar la solución contra este servidor y verificar que se comporta
> como se espera. La constante `URL_BROKER` en el repositorio entregado
> **debe** apuntar al servidor de la asignatura.

El resto de la configuración (nombres de colas, tiempos, capacidades) vive
en el código del equipo y es independiente del broker utilizado: basta con
cambiar una línea en `Constantes.java` para alternar entre el broker local y
el servidor de entrega. El apartado 5 detalla el procedimiento.

---

## 5. Cambio de broker desde la clase `Constantes`

Para evitar que el equipo tenga que editar múltiples ficheros cuando cambia
de escenario, la clase `Constantes` define las distintas URL de broker y
selecciona una como la **activa**. El patrón recomendado es el siguiente:

```java
package es.ujaen.ssccdd2026;

public interface Constantes {

    // URL del intermediario local (contenedor Docker, desarrollo individual)
    String URL_BROKER_LOCAL   = "tcp://localhost:61616";

    // URL del broker del compañero en la LAN (escenario B)
    // Sustituir la IP por la del anfitrión dentro de la red local.
    String URL_BROKER_LAN     = "tcp://192.168.1.50:61616";

    // URL del broker expuesto por túnel (escenario C)
    // Sustituir por la dirección que proporcione Tailscale, ngrok, etc.
    String URL_BROKER_TUNEL   = "tcp://100.64.12.5:61616";

    // URL del servidor de entrega de la asignatura (escenario D)
    String URL_BROKER_REMOTO  = "tcp://sinbad2.ujaen.es:8030";

    // URL activa — cambiar esta línea para alternar entre escenarios.
    // ANTES DE LA ENTREGA debe valer URL_BROKER_REMOTO.
    String URL_BROKER         = URL_BROKER_LOCAL;

    // ... resto de constantes de la práctica (NUM_EMISORES, CAPACIDAD_CANAL, etc.)
}
```

Con esta estructura, alternar entre escenarios consiste en modificar
**únicamente** el valor asignado a `URL_BROKER`. No se permite que el
código de emisores, receptores o del proceso sistema contenga la URL como
literal: debe referenciarse siempre mediante `Constantes.URL_BROKER`.

> **Recordatorio para la entrega.** Antes de hacer *merge* de la rama
> `implementacion` a la rama de entrega, comprobad que `URL_BROKER` apunta
> a `URL_BROKER_REMOTO`. De lo contrario, los tests de corrección del
> profesor no podrán conectarse al broker esperado.

---

## 6. Detención del intermediario y limpieza

Para detener el contenedor **conservando los datos persistentes** (los
mensajes almacenados en KahaDB y el volumen Docker):

```bash
docker compose down
```

Para detener el contenedor **y eliminar también el volumen de datos**,
dejándolo todo como al principio:

```bash
docker compose down -v
```

Esta segunda forma es útil cuando queréis arrancar una sesión limpia, sin
mensajes residuales de ejecuciones previas (por ejemplo, después de una
prueba fallida que dejó mensajes atascados en la cola).

La configuración del broker ya incluye mecanismos de limpieza automática
(eliminación de destinos inactivos cada 10 segundos y tiempo de vida por
mensaje fijado desde el productor), de modo que durante el desarrollo
normal rara vez hace falta recurrir a `down -v`.

---

## 7. Diagnóstico de problemas frecuentes

**«La aplicación no conecta con `localhost:61616`».** Comprobad que el
contenedor está en ejecución con `docker compose ps`. Si aparece en estado
`exited`, revisad los logs con `docker compose logs` para localizar el
error. Otro motivo habitual es que otro proceso esté usando el puerto
61616 en la máquina (por ejemplo, un segundo contenedor de Sesion 11):
ejecutad `lsof -i :61616` (macOS/Linux) o `netstat -ano | findstr 61616`
(Windows) para averiguarlo.

**«En el escenario B, el invitado no consigue conectar con la IP del
anfitrión».** Primero, comprobad que ambos están realmente en la misma red:
desde el invitado, `ping 192.168.1.50` debería responder. Si el ping
funciona pero la conexión JMS no, es casi seguro que el cortafuegos del
anfitrión está bloqueando el puerto 61616. Revisad los pasos del escenario
B. En redes universitarias o empresariales, es frecuente que haya *client
isolation* configurado en el router, en cuyo caso no hay forma de
establecer la conexión y habrá que pasar al escenario C.

**«Mi túnel de Tailscale/ngrok se desconecta al cerrar el portátil».** Los
túneles sólo están activos mientras la herramienta del anfitrión se está
ejecutando. Si el anfitrión suspende el portátil, reinicia o cierra ngrok,
la conexión se corta y el invitado verá un error de JMS. Coordinad con
vuestra pareja los periodos en los que el túnel está activo.

**«Los tests contra `sinbad2.ujaen.es:8030` fallan con tiempo de espera».**
Comprobad primero que tenéis acceso a la red de la universidad (VPN UJA si
estáis fuera del campus). El servidor no requiere usuario ni contraseña,
pero sí conectividad con `sinbad2.ujaen.es` en el puerto 8030. Desde el
terminal:

```bash
nc -zv sinbad2.ujaen.es 8030
```

Si el comando responde `succeeded!`, la red es correcta; si da tiempo de
espera, el problema está fuera de vuestro código.

---

[img-entorno-local]: img/entorno-local.svg "Entorno local con Docker y ActiveMQ"
[img-escenarios]: img/escenarios-despliegue.svg "Escenarios de despliegue del broker"
