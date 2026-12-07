package es.ujaen.ssccdd2026.mensajes;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Constantes simbólicas, tipos enumerados y formatos de evento de la
 * simulación del sistema de gestión de E/S por paso de mensajes.
 *
 * Esta interfaz centraliza todos los valores numéricos del problema,
 * la topología de buzones JMS, los enumerados que aparecen como campos
 * de los mensajes (definidos en la Sección 2.1 del análisis y diseño)
 * y los formatos normalizados de los eventos que cada rol registra
 * durante la simulación.
 *
 * Las clases que participan en la simulación pueden implementar esta
 * interfaz para acceder directamente a las constantes y enumerados, o
 * bien referenciarlos de forma cualificada
 * ({@code Constantes.NUM_CLIENTES},
 * {@code Constantes.Prioridad.ALTA},
 * {@code Constantes.EventoCliente.PETICION_ENVIADA}).
 *
 * <h2>Punto de definición único</h2>
 *
 * El código de la implementación <strong>no debe contener literales
 * numéricos dispersos</strong>: cada parámetro debe referenciarse por
 * su nombre simbólico desde aquí. Modificar el escenario consiste, por
 * tanto, en cambiar el valor en una única línea de este fichero.
 */
public interface Constantes {

    // ---------------------------------------------------------------
    // URLs del intermediario (escenarios A–D del documento de entorno)
    // ---------------------------------------------------------------

    /** Broker local arrancado por Docker Compose (escenario A). */
    String URL_BROKER_LOCAL = "tcp://localhost:61616";

    /** Broker del compañero en la red local (escenario B).
     *  Sustituir la IP por la del anfitrión dentro de la red local. */
    String URL_BROKER_LAN = "tcp://192.168.1.50:61616";

    /** Broker del compañero expuesto por túnel cifrado (escenario C).
     *  Sustituir por la dirección que proporcione Tailscale, ngrok, etc. */
    String URL_BROKER_TUNEL = "tcp://100.64.12.5:61616";

    /** Broker del servidor de entrega de la asignatura (escenario D). */
    String URL_BROKER_REMOTO = "tcp://sinbad2.ujaen.es:8030";

    /** URL activa. Cambiar esta línea para alternar de escenario.
     *  <strong>Antes de la entrega debe valer {@link #URL_BROKER_REMOTO}.</strong> */
    String URL_BROKER = URL_BROKER_LOCAL;

    // ---------------------------------------------------------------
    // Identificación del grupo
    // ---------------------------------------------------------------

    /**
     * Nombre del grupo que entrega la práctica.
     *
     * <strong>Cada equipo debe sustituir este valor por el nombre o
     * código identificativo de su pareja</strong> (por ejemplo,
     * {@code "ssccdd-2026-G07"} o {@code "garcia-lopez"}). Todos los
     * destinos JMS de la práctica se prefijan con este nombre, de
     * forma que la solución de un equipo nunca colisiona con la de
     * otro cuando ambos ejecutan contra el mismo broker compartido
     * —por ejemplo, durante la corrección automática contra el
     * servidor de la asignatura {@code sinbad2.ujaen.es:8030}—.
     *
     * El valor debe estar formado por caracteres ASCII sin espacios:
     * típicamente letras, dígitos, puntos, guiones o subrayados. No
     * debe ser nulo ni vacío.
     */
    String NOMBRE_GRUPO = "vico-soler";

    /**
     * Devuelve el prefijo de destino que corresponde al grupo activo.
     * Todos los nombres de cola de la práctica empiezan por este
     * prefijo, separados por un punto del sufijo lógico del buzón.
     *
     * @return prefijo del grupo en la forma {@code "<grupo>."}
     */
    static String prefijoGrupo() {
        return NOMBRE_GRUPO + ".";
    }

    // ---------------------------------------------------------------
    // Topología de buzones JMS (Sección 2 del análisis y diseño)
    // ---------------------------------------------------------------

    /** Sufijo lógico del buzón de peticiones de prioridad alta. */
    String SUFIJO_BUZON_PETICIONES_ALTA = "buzon.peticiones.alta";

    /** Sufijo lógico del buzón de peticiones de prioridad normal. */
    String SUFIJO_BUZON_PETICIONES_NORMAL = "buzon.peticiones.normal";

    /** Sufijo lógico del buzón de peticiones de prioridad baja. */
    String SUFIJO_BUZON_PETICIONES_BAJA = "buzon.peticiones.baja";

    /** Sufijo lógico del buzón de entrada del gestor de disco. */
    String SUFIJO_BUZON_RECURSO_DISCO = "buzon.recurso.disco";

    /** Sufijo lógico del buzón de entrada del gestor de impresora. */
    String SUFIJO_BUZON_RECURSO_IMPRESORA = "buzon.recurso.impresora";

    /** Sufijo lógico del buzón de entrada del gestor de red. */
    String SUFIJO_BUZON_RECURSO_RED = "buzon.recurso.red";

    /** Sufijo lógico del buzón compartido al que los tres gestores
     *  depositan sus respuestas y del que el ServidorES las recoge. */
    String SUFIJO_BUZON_RESPUESTAS_SERVIDOR = "buzon.respuestas.servidor";

    /** Sufijo lógico común a los buzones privados de respuesta de
     *  los clientes; se completa con el identificador del cliente. */
    String SUFIJO_BUZON_RESPUESTAS_CLIENTE_PREFIJO = "buzon.respuestas.cliente.";

    /** @return nombre completo del buzón de peticiones de prioridad alta. */
    static String colaPeticionesAlta() {
        return prefijoGrupo() + SUFIJO_BUZON_PETICIONES_ALTA;
    }

    /** @return nombre completo del buzón de peticiones de prioridad normal. */
    static String colaPeticionesNormal() {
        return prefijoGrupo() + SUFIJO_BUZON_PETICIONES_NORMAL;
    }

    /** @return nombre completo del buzón de peticiones de prioridad baja. */
    static String colaPeticionesBaja() {
        return prefijoGrupo() + SUFIJO_BUZON_PETICIONES_BAJA;
    }

    /** @return nombre completo del buzón de entrada del gestor de disco. */
    static String colaRecursoDisco() {
        return prefijoGrupo() + SUFIJO_BUZON_RECURSO_DISCO;
    }

    /** @return nombre completo del buzón de entrada del gestor de impresora. */
    static String colaRecursoImpresora() {
        return prefijoGrupo() + SUFIJO_BUZON_RECURSO_IMPRESORA;
    }

    /** @return nombre completo del buzón de entrada del gestor de red. */
    static String colaRecursoRed() {
        return prefijoGrupo() + SUFIJO_BUZON_RECURSO_RED;
    }

    /** @return nombre completo del buzón compartido de respuestas. */
    static String colaRespuestasServidor() {
        return prefijoGrupo() + SUFIJO_BUZON_RESPUESTAS_SERVIDOR;
    }

    /**
     * Devuelve el nombre completo del buzón privado de respuestas
     * del cliente indicado, ya prefijado con el grupo activo.
     *
     * @param idCliente identificador del cliente (>= 0)
     * @return nombre del buzón JMS correspondiente
     */
    static String colaRespuestasCliente(int idCliente) {
        return prefijoGrupo() + SUFIJO_BUZON_RESPUESTAS_CLIENTE_PREFIJO
                + idCliente;
    }

    // ---------------------------------------------------------------
    // Configuración de la simulación
    // ---------------------------------------------------------------

    /** Procesos cliente activos simultáneamente. */
    int NUM_CLIENTES = 10;

    /** Concurrencia máxima en el gestor de red. */
    int K_CONEXIONES = 2;

    /** Duración de la simulación, en minutos. */
    int DURACION_SIMULACION_MIN = 3;

    /** Duración derivada de la simulación, en milisegundos. */
    long DURACION_SIMULACION_MS = DURACION_SIMULACION_MIN * 60_000L;

    /** Número mínimo de peticiones que un cliente genera durante
     *  toda su vida. */
    int MIN_PETICIONES_CLIENTE = 15;

    /** Número máximo de peticiones que un cliente genera durante
     *  toda su vida. */
    int MAX_PETICIONES_CLIENTE = 20;

    /** Espera mínima entre dos peticiones consecutivas de un
     *  mismo cliente, en segundos. */
    int ESPERA_MIN_CLIENTE_SEG = 1;

    /** Espera máxima entre dos peticiones consecutivas de un
     *  mismo cliente, en segundos. */
    int ESPERA_MAX_CLIENTE_SEG = 3;

    /** Tiempo máximo de respuesta aceptable para prioridad alta,
     *  en segundos. */
    int TIEMPO_MAX_ALTA_SEG = 4;

    /** Tiempo máximo de respuesta aceptable para prioridad normal,
     *  en segundos. */
    int TIEMPO_MAX_NORMAL_SEG = 10;

    /** Tiempo máximo de respuesta aceptable para prioridad baja,
     *  en segundos. */
    int TIEMPO_MAX_BAJA_SEG = 30;

    /** Tamaño mínimo del dato asociado a una petición, en bloques. */
    int MIN_BLOQUES = 1;

    /** Tamaño máximo del dato asociado a una petición, en bloques. */
    int MAX_BLOQUES = 8;

    /** Tiempo mínimo de servicio para una LECTURA de disco, en segundos. */
    int SERVICIO_MIN_LECTURA_SEG = 2;

    /** Tiempo máximo de servicio para una LECTURA de disco, en segundos. */
    int SERVICIO_MAX_LECTURA_SEG = 3;

    /** Tiempo mínimo de servicio para una ESCRITURA de disco, en segundos. */
    int SERVICIO_MIN_ESCRITURA_SEG = 3;

    /** Tiempo máximo de servicio para una ESCRITURA de disco, en segundos. */
    int SERVICIO_MAX_ESCRITURA_SEG = 5;

    /** Tiempo mínimo de servicio de impresión, en segundos. */
    int SERVICIO_MIN_IMPRESION_SEG = 2;

    /** Tiempo máximo de servicio de impresión, en segundos. */
    int SERVICIO_MAX_IMPRESION_SEG = 6;

    /** Tiempo mínimo de servicio de red, en segundos. */
    int SERVICIO_MIN_RED_SEG = 1;

    /** Tiempo máximo de servicio de red, en segundos. */
    int SERVICIO_MAX_RED_SEG = 4;

    /** Factor de escala temporal por defecto: 1.0 = tiempo real. */
    double FACTOR_TIEMPO_DEFECTO = 1.0;

    // ---------------------------------------------------------------
    // Enumerados de los mensajes (Sección 2.1 del análisis y diseño)
    // ---------------------------------------------------------------

    /**
     * Prioridad de una petición. Determina el buzón de origen
     * ({@link #colaPeticionesAlta()}, {@link #colaPeticionesNormal()}
     * o {@link #colaPeticionesBaja()}) y el umbral de vencimiento que
     * el ServidorES aplica al recibir la respuesta correspondiente.
     */
    enum Prioridad {

        /** Prioridad alta: umbral {@link #TIEMPO_MAX_ALTA_SEG}. */
        ALTA(TIEMPO_MAX_ALTA_SEG, SUFIJO_BUZON_PETICIONES_ALTA),

        /** Prioridad normal: umbral {@link #TIEMPO_MAX_NORMAL_SEG}. */
        NORMAL(TIEMPO_MAX_NORMAL_SEG, SUFIJO_BUZON_PETICIONES_NORMAL),

        /** Prioridad baja: umbral {@link #TIEMPO_MAX_BAJA_SEG}. */
        BAJA(TIEMPO_MAX_BAJA_SEG, SUFIJO_BUZON_PETICIONES_BAJA);

        private final int tiempoMaxSeg;
        private final String sufijoBuzon;

        Prioridad(int tiempoMaxSeg, String sufijoBuzon) {
            this.tiempoMaxSeg = tiempoMaxSeg;
            this.sufijoBuzon = sufijoBuzon;
        }

        /** Tiempo máximo de respuesta aceptable, en segundos. */
        public int getTiempoMaxSeg() {
            return tiempoMaxSeg;
        }

        /** Tiempo máximo de respuesta como {@link Duration}. */
        public Duration getTiempoMax() {
            return Duration.ofSeconds(tiempoMaxSeg);
        }

        /** Nombre completo del buzón JMS de este nivel de prioridad,
         *  ya prefijado con el grupo activo. */
        public String getBuzon() {
            return prefijoGrupo() + sufijoBuzon;
        }
    }

    /**
     * Recurso al que se dirige una petición. Determina el buzón de
     * recurso al que el ServidorES enruta la petición tras extraerla
     * de uno de los buzones de prioridad.
     */
    enum Recurso {

        /** Disco con política lectores–escritores y prioridad a lectores. */
        DISCO(SUFIJO_BUZON_RECURSO_DISCO),

        /** Impresora con política exclusiva FIFO. */
        IMPRESORA(SUFIJO_BUZON_RECURSO_IMPRESORA),

        /** Red con política compartida acotada a {@link #K_CONEXIONES}. */
        RED(SUFIJO_BUZON_RECURSO_RED);

        private final String sufijoBuzon;

        Recurso(String sufijoBuzon) {
            this.sufijoBuzon = sufijoBuzon;
        }

        /** Nombre completo del buzón JMS de entrada del gestor de
         *  este recurso, ya prefijado con el grupo activo. */
        public String getBuzon() {
            return prefijoGrupo() + sufijoBuzon;
        }
    }

    /**
     * Operación concreta que se solicita sobre un recurso. Cada
     * operación condiciona el rango de tiempo de servicio que el
     * gestor correspondiente debe simular.
     */
    enum Operacion {

        /** Lectura de bloques de disco. */
        LECTURA,

        /** Escritura de bloques de disco. */
        ESCRITURA,

        /** Trabajo de impresión. */
        IMPRESION,

        /** Operación de red (envío/recepción genérico). */
        OPERACION_RED
    }

    /**
     * Discriminador entre mensajes ordinarios y píldora envenenada de
     * terminación. Aparece como primer campo de las dos estructuras de
     * mensaje, permitiendo a los receptores distinguir un mensaje
     * normal de la señal de terminación sin necesidad de canales o
     * estructuras adicionales.
     */
    enum TipoMensaje {

        /** Mensaje ordinario; todos los campos son significativos. */
        NORMAL,

        /** Píldora envenenada de terminación; sólo el campo
         *  {@code tipo} es significativo. */
        TERMINACION
    }

    // ---------------------------------------------------------------
    // Formatos de evento — Cliente (ProcesoUsuario)
    // ---------------------------------------------------------------

    /**
     * Formatos normalizados de los eventos que cada cliente registra
     * durante su ciclo de vida.
     *
     * <p><strong>Uso típico:</strong></p>
     * <pre>{@code
     * eventos.add(EventoCliente.PETICION_ENVIADA.registrar(
     *     idCliente, idPeticion, recurso, operacion, prioridad, tamBloques));
     * }</pre>
     *
     * <p><strong>Uso en tests:</strong></p>
     * <pre>{@code
     * long enviadas = eventos.stream()
     *     .filter(e -> e.contains(EventoCliente.PETICION_ENVIADA.patron(idCliente)))
     *     .count();
     * }</pre>
     */
    enum EventoCliente {

        /** El cliente arranca su sesión JMS y queda listo para emitir.
         *  <p>Parámetros: idCliente, peticionesObjetivo</p> */
        INICIO("[CLIENTE-%d] INICIO: peticiones_objetivo=%d"),

        /** El cliente publica una petición en el buzón de su prioridad.
         *  <p>Parámetros: idCliente, idPeticion, recurso, operacion,
         *  prioridad, tamBloques</p> */
        PETICION_ENVIADA("[CLIENTE-%d] PETICION_ENVIADA: id_peticion=%d, "
                + "recurso=%s, operacion=%s, prioridad=%s, tam_bloques=%d"),

        /** El cliente recibe la respuesta de su petición por su
         *  buzón privado.
         *  <p>Parámetros: idCliente, idPeticion, recurso, vencida,
         *  tiempoTotalMs</p> */
        RESPUESTA_RECIBIDA("[CLIENTE-%d] RESPUESTA_RECIBIDA: id_peticion=%d, "
                + "recurso=%s, vencida=%s, tiempo_total_ms=%d"),

        /** El cliente recibe por su buzón privado una respuesta
         *  inesperada (id de petición desconocido o duplicado, recurso
         *  que no coincide con la petición original, etc.) y la
         *  descarta sin abortar su ejecución. Permite verificar la
         *  robustez del cliente frente a respuestas espurias inyectadas
         *  por los tests del Bloque 2.
         *  <p>Parámetros: idCliente, idPeticion, motivo</p> */
        RESPUESTA_DESCARTADA("[CLIENTE-%d] RESPUESTA_DESCARTADA: "
                + "id_peticion=%d, motivo=%s"),

        /** El cliente recibe en su buzón privado un mensaje que no es
         *  una respuesta válida (JSON malformado, tipo de mensaje JMS
         *  incorrecto, enumerado desconocido, etc.). Lo registra y
         *  continúa.
         *  <p>Parámetros: idCliente, motivo</p> */
        MENSAJE_INVALIDO("[CLIENTE-%d] MENSAJE_INVALIDO: motivo=%s"),

        /** El cliente termina su ejecución (salida final).
         *  <p>Parámetros: idCliente, enviadas, recibidas, vencidas</p> */
        FIN("[CLIENTE-%d] FIN: enviadas=%d, recibidas=%d, vencidas=%d");

        private final String formato;

        EventoCliente(String formato) {
            this.formato = formato;
        }

        /** Genera la cadena de evento sustituyendo los marcadores
         *  por los valores indicados, en el orden documentado para
         *  cada constante. */
        public String registrar(Object... args) {
            return String.format(formato, args);
        }

        /** Patrón de búsqueda para localizar este tipo de evento
         *  emitido por un cliente concreto. */
        public String patron(int idCliente) {
            return String.format("[CLIENTE-%d] %s", idCliente, name());
        }
    }

    // ---------------------------------------------------------------
    // Formatos de evento — ServidorES
    // ---------------------------------------------------------------

    /**
     * Formatos normalizados de los eventos que el ServidorES registra
     * durante el bucle del {@code select} y el reenvío de respuestas.
     */
    enum EventoServidor {

        /** El ServidorES arranca su sesión JMS y queda listo. */
        INICIO("[SERVIDOR] INICIO"),

        /** Recibe una petición de un buzón de prioridad y la enruta
         *  al buzón del recurso correspondiente.
         *  <p>Parámetros: idPeticion, prioridad, recurso, idCliente</p> */
        PETICION_ENRUTADA("[SERVIDOR] PETICION_ENRUTADA: id_peticion=%d, "
                + "prioridad=%s, recurso=%s, cliente=%d"),

        /** La política anti-inanición promociona una petición de
         *  prioridad inferior por encima de las de mayor prioridad.
         *  <p>Parámetros: idPeticion, prioridad, recurso, idCliente</p> */
        PETICION_PROMOCIONADA("[SERVIDOR] PETICION_PROMOCIONADA: id_peticion=%d, "
                + "prioridad=%s, recurso=%s, cliente=%d"),

        /** Recibe una respuesta de un gestor por el buzón compartido
         *  de respuestas y la reenvía al buzón privado del cliente
         *  solicitante, sellándola con la marca de vencimiento si
         *  procede.
         *  <p>Parámetros: idPeticion, idCliente, recurso, vencida,
         *  tiempoTotalMs</p> */
        RESPUESTA_REENVIADA("[SERVIDOR] RESPUESTA_REENVIADA: id_peticion=%d, "
                + "cliente=%d, recurso=%s, vencida=%s, tiempo_total_ms=%d"),

        /** Recibe en uno de los buzones de prioridad una petición
         *  que no es enrutable (recurso desconocido, identificador
         *  de cliente fuera de rango, etc.) y la descarta sin
         *  abortar el bucle del {@code select}. Permite verificar
         *  la robustez del ServidorES frente a peticiones espurias
         *  inyectadas por los tests del Bloque 2.
         *  <p>Parámetros: idPeticion, motivo</p> */
        PETICION_DESCARTADA("[SERVIDOR] PETICION_DESCARTADA: "
                + "id_peticion=%d, motivo=%s"),

        /** Recibe en el buzón compartido de respuestas una respuesta
         *  cuyo {@code idPeticion} no coincide con ninguna petición
         *  enrutada previamente. La descarta y continúa.
         *  <p>Parámetros: idPeticion, recurso, motivo</p> */
        RESPUESTA_DESCARTADA("[SERVIDOR] RESPUESTA_DESCARTADA: "
                + "id_peticion=%d, recurso=%s, motivo=%s"),

        /** Recibe en una de sus colas un mensaje que no es una
         *  {@code Peticion} ni una {@code Respuesta} válida (JSON
         *  malformado, tipo JMS inesperado, enumerado desconocido,
         *  etc.). Lo registra y sigue procesando el resto de
         *  mensajes.
         *  <p>Parámetros: cola, motivo</p> */
        MENSAJE_INVALIDO("[SERVIDOR] MENSAJE_INVALIDO: cola=%s, motivo=%s"),

        /** El ServidorES termina su ejecución (salida final).
         *  <p>Parámetros: peticionesEnrutadas, respuestasReenviadas,
         *  vencidas</p> */
        FIN("[SERVIDOR] FIN: peticiones_enrutadas=%d, "
                + "respuestas_reenviadas=%d, vencidas=%d");

        private final String formato;

        EventoServidor(String formato) {
            this.formato = formato;
        }

        public String registrar(Object... args) {
            return String.format(formato, args);
        }

        /** Patrón de búsqueda para localizar este tipo de evento. */
        public String patron() {
            return "[SERVIDOR] " + name();
        }
    }

    // ---------------------------------------------------------------
    // Formatos de evento — Gestores de recurso
    // ---------------------------------------------------------------

    /**
     * Formatos normalizados de los eventos que cada gestor de recurso
     * registra durante su bucle principal.
     *
     * El identificador del recurso aparece como primer parámetro de
     * todos los eventos: con un único enumerado se cubren los tres
     * gestores (disco, impresora y red).
     */
    enum EventoGestor {

        /** El gestor arranca su sesión JMS y queda listo.
         *  <p>Parámetros: recurso</p> */
        INICIO("[GESTOR-%s] INICIO"),

        /** El gestor procesa una petición respetando la política del
         *  recurso y deposita la respuesta en
         *  {@link #colaRespuestasServidor()}.
         *  <p>Parámetros: recurso, idPeticion, operacion,
         *  tiempoServicioMs</p> */
        PETICION_PROCESADA("[GESTOR-%s] PETICION_PROCESADA: id_peticion=%d, "
                + "operacion=%s, tiempo_servicio_ms=%d"),

        /** El gestor recibe en su cola una petición incompatible
         *  con el recurso (operación que el recurso no soporta,
         *  recurso de la petición distinto del propio, parámetros
         *  fuera de rango, etc.) y la descarta sin abortar.
         *  Permite verificar la robustez del gestor frente a
         *  peticiones espurias inyectadas por los tests del Bloque 2.
         *  <p>Parámetros: recurso, idPeticion, motivo</p> */
        PETICION_DESCARTADA("[GESTOR-%s] PETICION_DESCARTADA: "
                + "id_peticion=%d, motivo=%s"),

        /** El gestor recibe en su cola un mensaje que no es una
         *  {@code Peticion} válida (JSON malformado, tipo JMS
         *  inesperado, enumerado desconocido, etc.). Lo registra y
         *  continúa.
         *  <p>Parámetros: recurso, motivo</p> */
        MENSAJE_INVALIDO("[GESTOR-%s] MENSAJE_INVALIDO: motivo=%s"),

        /** El gestor termina su ejecución (salida final).
         *  <p>Parámetros: recurso, peticionesProcesadas</p> */
        FIN("[GESTOR-%s] FIN: peticiones_procesadas=%d");

        private final String formato;

        EventoGestor(String formato) {
            this.formato = formato;
        }

        public String registrar(Object... args) {
            return String.format(formato, args);
        }

        /** Patrón de búsqueda para localizar este tipo de evento
         *  emitido por el gestor del recurso indicado. */
        public String patron(Recurso recurso) {
            return String.format("[GESTOR-%s] %s", recurso, name());
        }
    }

    // ---------------------------------------------------------------
    // Formatos de evento — Orquestadores
    // ---------------------------------------------------------------

    /**
     * Formatos normalizados de los eventos que registra cada
     * orquestador especializado (clientes, servidor o gestores).
     *
     * La práctica define un orquestador <strong>distinto por cada
     * tipo de tarea</strong>: cada uno gestiona su propio
     * {@link java.util.concurrent.ExecutorService} y puede arrancarse
     * o detenerse independientemente del resto. Este enumerado se
     * comparte por todos: el primer parámetro de los eventos es la
     * <em>etiqueta</em> que identifica al orquestador concreto
     * ({@code CLIENTES}, {@code SERVIDOR}, {@code GESTOR-DISCO},
     * {@code GESTOR-IMPRESORA}, {@code GESTOR-RED}).
     */
    enum EventoOrquestador {

        /** El orquestador arranca y queda listo para lanzar tareas.
         *  <p>Parámetros: etiqueta</p> */
        INICIO("[ORQUESTADOR-%s] INICIO"),

        /** El orquestador lanza una tarea sobre su executor.
         *  <p>Parámetros: etiqueta, idTarea</p> */
        TAREA_LANZADA("[ORQUESTADOR-%s] TAREA_LANZADA: id_tarea=%d"),

        /** El orquestador inicia la terminación ordenada de sus
         *  tareas (envío de píldoras envenenadas).
         *  <p>Parámetros: etiqueta</p> */
        TERMINACION_INICIADA("[ORQUESTADOR-%s] TERMINACION_INICIADA"),

        /** El orquestador termina su ejecución y libera el executor.
         *  <p>Parámetros: etiqueta, tareasCompletadas</p> */
        FIN("[ORQUESTADOR-%s] FIN: tareas_completadas=%d");

        private final String formato;

        EventoOrquestador(String formato) {
            this.formato = formato;
        }

        public String registrar(Object... args) {
            return String.format(formato, args);
        }

        /** Patrón de búsqueda para localizar este tipo de evento
         *  emitido por el orquestador con la etiqueta indicada. */
        public String patron(String etiqueta) {
            return String.format("[ORQUESTADOR-%s] %s", etiqueta, name());
        }
    }

    // ---------------------------------------------------------------
    // Etiquetas de orquestador
    // ---------------------------------------------------------------

    /** Etiqueta del orquestador de clientes. */
    String ETIQUETA_ORQUESTADOR_CLIENTES = "CLIENTES";

    /** Etiqueta del orquestador del ServidorES. */
    String ETIQUETA_ORQUESTADOR_SERVIDOR = "SERVIDOR";

    /** Etiqueta del orquestador del gestor de disco. */
    String ETIQUETA_ORQUESTADOR_GESTOR_DISCO = "GESTOR-DISCO";

    /** Etiqueta del orquestador del gestor de impresora. */
    String ETIQUETA_ORQUESTADOR_GESTOR_IMPRESORA = "GESTOR-IMPRESORA";

    /** Etiqueta del orquestador del gestor de red. */
    String ETIQUETA_ORQUESTADOR_GESTOR_RED = "GESTOR-RED";

    // ---------------------------------------------------------------
    // Generador de números aleatorios
    // ---------------------------------------------------------------

    /**
     * Genera un entero aleatorio en el rango [min, max], ambos
     * inclusive. Utiliza {@link ThreadLocalRandom} para no requerir
     * sincronización externa entre hilos.
     *
     * @param min límite inferior del rango (inclusive)
     * @param max límite superior del rango (inclusive)
     * @return entero aleatorio en {@code [min, max]}
     * @throws IllegalArgumentException si {@code min > max}
     */
    static int aleatorioEntre(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException(
                    "min (" + min + ") no puede ser mayor que max (" + max + ")");
        }
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }
}
