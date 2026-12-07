package es.ujaen.ssccdd2026.gestorarchivos;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Constantes simbólicas, tipos enumerados y formatos de evento de la
 * simulación de gestión de archivos concurrente con el algoritmo del
 * banquero.
 *
 * <p>Esta interfaz centraliza tres categorías de elementos:</p>
 *
 * <ol>
 *   <li><strong>Constantes del escenario por defecto.</strong>
 *   Definen la configuración concreta que se utiliza como ejemplo en
 *   el enunciado y en los tests de escenario completo: número de
 *   secciones, vector de recursos totales, número de procesos,
 *   matrices de máximos, solicitudes por proceso y rangos de
 *   temporización. Los tests unitarios y de concurrencia pueden
 *   usar valores diferentes mediante los parámetros de las factorías.
 *   El código del alumno debe utilizar estas constantes en lugar de
 *   valores literales cuando corresponda al escenario por defecto.
 *   Por ejemplo, al configurar la simulación estándar, debe
 *   referirse a {@code TOTAL_RECURSOS} y no escribir
 *   {@code {10, 5, 7}} directamente.</li>
 *
 *   <li><strong>Enumerados de evento.</strong> Dos enumerados
 *   ({@link EventoProceso} y {@link EventoGestor}) definen los
 *   formatos normalizados de los eventos que se registran durante
 *   la simulación. Cada constante encapsula la cadena de formato
 *   con marcadores ({@code %d}, {@code %s}) y ofrece dos métodos:
 *   {@code registrar(Object... args)} para generar la cadena de
 *   evento completa, y {@code patron(...)} para obtener un prefijo
 *   de búsqueda utilizable en los tests.</li>
 *
 *   <li><strong>Generador aleatorio.</strong> El método estático
 *   {@link #aleatorioEntre(int, int)} genera un entero aleatorio
 *   en un rango, basado en {@link ThreadLocalRandom} para
 *   garantizar un uso seguro desde múltiples hilos sin
 *   contención.</li>
 * </ol>
 *
 * <p>Las clases que participan en la simulación pueden implementar
 * esta interfaz para acceder directamente a las constantes,
 * enumerados y eventos, o bien referenciarlos de forma cualificada
 * ({@code Constantes.TOTAL_RECURSOS},
 * {@code Constantes.EventoProceso.SOLICITUD}).</p>
 */
public interface Constantes {

    // ---------------------------------------------------------------
    // Secciones del archivo y recursos del sistema
    // ---------------------------------------------------------------

    /** Número de secciones en las que se divide el archivo compartido. */
    int NUM_SECCIONES = 3;

    /**
     * Vector de recursos totales del sistema: capacidad máxima de
     * accesos simultáneos a cada sección.
     *
     * <p>En el escenario por defecto: S₀ = 10, S₁ = 5, S₂ = 7.</p>
     *
     * <p><strong>Importante:</strong> este array se comparte como
     * referencia. El código que lo utilice no debe modificar su
     * contenido. Los métodos de las interfaces devuelven copias
     * defensivas cuando es necesario.</p>
     */
    int[] TOTAL_RECURSOS = {10, 5, 7};

    // ---------------------------------------------------------------
    // Procesos del escenario por defecto
    // ---------------------------------------------------------------

    /** Número de procesos en el escenario por defecto. */
    int NUM_PROCESOS = 5;

    /**
     * Matriz de máximos del escenario por defecto. Cada fila
     * {@code MAXIMOS[i]} es el vector de máximos declarados por
     * el proceso {@code i}: el número máximo de accesos que podría
     * necesitar a cada sección a lo largo de su vida.
     *
     * <pre>
     *          S₀  S₁  S₂
     *   P₀  [  7,  5,  3 ]
     *   P₁  [  3,  2,  2 ]
     *   P₂  [  9,  0,  2 ]
     *   P₃  [  2,  2,  2 ]
     *   P₄  [  4,  3,  3 ]
     * </pre>
     *
     * <p><strong>Importante:</strong> este array se comparte como
     * referencia. No modificar su contenido.</p>
     */
    int[][] MAXIMOS = {
        {7, 5, 3},   // P₀
        {3, 2, 2},   // P₁
        {9, 0, 2},   // P₂
        {2, 2, 2},   // P₃
        {4, 3, 3}    // P₄
    };

    // ---------------------------------------------------------------
    // Solicitudes por proceso en el escenario por defecto
    // ---------------------------------------------------------------

    /**
     * Número de solicitudes que cada proceso realiza durante su fase
     * de trabajo en el escenario por defecto.
     *
     * <p>{@code SOLICITUDES_POR_PROCESO[i]} indica cuántas
     * solicitudes de recursos (ciclos solicitud-trabajo-liberación)
     * ejecutará el proceso {@code i}.</p>
     *
     * <p><strong>Importante:</strong> este array se comparte como
     * referencia. No modificar su contenido.</p>
     */
    int[] SOLICITUDES_POR_PROCESO = {3, 2, 4, 2, 3};

    // ---------------------------------------------------------------
    // Temporización de la simulación
    // ---------------------------------------------------------------

    /**
     * Duración mínima del tiempo de trabajo de un proceso entre
     * la concesión de acceso y la liberación de recursos, en
     * segundos.
     *
     * <p>Este valor se multiplica por el factor de escala temporal
     * para obtener la duración real del {@code sleep}.</p>
     */
    int MIN_TIEMPO_TRABAJO_SEG = 2;

    /**
     * Duración máxima del tiempo de trabajo de un proceso entre
     * la concesión de acceso y la liberación de recursos, en
     * segundos.
     *
     * <p>Este valor se multiplica por el factor de escala temporal
     * para obtener la duración real del {@code sleep}.</p>
     */
    int MAX_TIEMPO_TRABAJO_SEG = 5;

    // ---------------------------------------------------------------
    // Tipos enumerados del dominio
    // ---------------------------------------------------------------

    /**
     * Tipo de petición que un proceso deposita en el monitor para
     * que el Gestor de Archivos la procese.
     *
     * <p>Cuando un proceso invoca un método del monitor
     * ({@code registrar} o {@code solicitarRecursos}), la petición
     * se encola internamente con un tipo que indica al Gestor qué
     * evaluación debe realizar. Este enumerado identifica las dos
     * categorías posibles.</p>
     *
     * <p>Se utiliza como atributo de la petición interna que el
     * monitor entrega al Gestor mediante {@code obtenerPeticion()},
     * para que este determine cómo resolver cada caso.</p>
     */
    enum TipoPeticion {

        /**
         * El proceso solicita registrarse en el sistema declarando
         * su vector de máximos.
         *
         * <p>El Gestor debe ejecutar el control de admisión:
         * comprobar si la incorporación del proceso mantendría el
         * sistema en estado seguro. Si la admisión es segura, el
         * proceso se registra y puede continuar a la fase de
         * trabajo. En caso contrario, el proceso es rechazado.</p>
         */
        REGISTRO,

        /**
         * El proceso solicita accesos adicionales a secciones del
         * archivo durante su fase de trabajo.
         *
         * <p>El Gestor debe ejecutar el algoritmo del banquero:
         * verificar si conceder la solicitud mantendría el estado
         * seguro. Si lo es, los recursos se conceden
         * inmediatamente. Si no lo es, el proceso queda bloqueado
         * en una variable de condición del monitor hasta que una
         * liberación de recursos por parte de otro proceso cambie
         * el estado del sistema.</p>
         */
        SOLICITUD_RECURSOS
    }

    /**
     * Resultado de la evaluación de una petición por parte del
     * Gestor de Archivos.
     *
     * <p>Tras evaluar cada petición recibida a través de
     * {@code obtenerPeticion()}, el Gestor comunica su decisión
     * al proceso mediante {@code resolverPeticion(...)}, indicando
     * una de las resoluciones posibles. El monitor utiliza esta
     * resolución para desbloquear al proceso y, en su caso,
     * actualizar las estructuras internas.</p>
     *
     * <p>Las dos primeras resoluciones ({@link #ACEPTADO},
     * {@link #RECHAZADO}) corresponden a peticiones de tipo
     * {@link TipoPeticion#REGISTRO}. Las dos últimas
     * ({@link #CONCEDIDA}, {@link #BLOQUEADA}) corresponden a
     * peticiones de tipo
     * {@link TipoPeticion#SOLICITUD_RECURSOS}.</p>
     */
    enum Resolucion {

        /**
         * El Gestor acepta el registro del proceso.
         *
         * <p>La incorporación del proceso al sistema mantiene
         * el estado seguro. El proceso pasa a la fase de trabajo
         * y puede comenzar a solicitar recursos.</p>
         */
        ACEPTADO,

        /**
         * El Gestor rechaza el registro del proceso.
         *
         * <p>La incorporación del proceso haría que el sistema
         * entrara en un estado potencialmente inseguro. El
         * proceso no se registra y debe finalizar
         * inmediatamente.</p>
         */
        RECHAZADO,

        /**
         * El Gestor concede la solicitud de recursos.
         *
         * <p>La concesión mantiene el estado seguro. Las
         * matrices del monitor se actualizan y el proceso
         * recibe los accesos solicitados.</p>
         */
        CONCEDIDA,

        /**
         * El Gestor bloquea la solicitud de recursos.
         *
         * <p>La concesión llevaría a un estado inseguro. El
         * proceso permanece bloqueado en una variable de
         * condición del monitor hasta que una liberación de
         * recursos por parte de otro proceso permita reevaluar
         * la solicitud.</p>
         */
        BLOQUEADA
    }

    // ---------------------------------------------------------------
    // Formatos de evento — Proceso
    // ---------------------------------------------------------------

    /**
     * Formatos normalizados de los eventos que registra cada proceso
     * durante su ciclo de vida.
     *
     * <p>Cada constante contiene la cadena de formato con marcadores
     * {@code %d} y {@code %s} que se completan con los valores
     * concretos mediante el método {@link #registrar}.</p>
     *
     * <p>El ciclo de vida completo de un proceso <strong>aceptado</strong>
     * produce la siguiente secuencia de eventos:</p>
     * <pre>
     * REGISTRO → ACEPTADO → (SOLICITUD → (BLOQUEADO)? →
     *   ACCESO_CONCEDIDO → LIBERACION)* → BAJA → FIN
     * </pre>
     *
     * <p>Un proceso <strong>rechazado</strong> produce:</p>
     * <pre>
     * REGISTRO → RECHAZADO → FIN
     * </pre>
     *
     * <p><strong>Uso típico:</strong></p>
     * <pre>{@code
     * // Registrar una solicitud de recursos del proceso 0
     * eventos.add(
     *     EventoProceso.SOLICITUD.registrar(0, "{1,0,2}")
     * );
     * // Resultado: "[PROCESO-0] SOLICITUD: solicitud={1,0,2}"
     * }</pre>
     *
     * <p><strong>Uso en tests:</strong></p>
     * <pre>{@code
     * // Contar las solicitudes del proceso 0
     * long solicitudes = eventos.stream()
     *     .filter(e -> e.contains(EventoProceso.SOLICITUD.patron(0)))
     *     .count();
     *
     * // Verificar que algún proceso fue rechazado
     * boolean hayRechazo = eventos.stream()
     *     .anyMatch(e -> e.contains(EventoProceso.RECHAZADO.name()));
     * }</pre>
     */
    enum EventoProceso {

        /**
         * El proceso solicita registrarse en el monitor declarando
         * su vector de máximos.
         * <p>Parámetros: idProceso, representación textual del
         * vector de máximos (por ejemplo, {@code "{7,5,3}"}).</p>
         */
        REGISTRO("[PROCESO-%d] REGISTRO: maximos=%s"),

        /**
         * El Gestor acepta al proceso; puede continuar a la fase
         * de trabajo.
         * <p>Parámetros: idProceso.</p>
         */
        ACEPTADO("[PROCESO-%d] ACEPTADO"),

        /**
         * El Gestor rechaza al proceso porque su admisión haría
         * inseguro el sistema.
         * <p>Parámetros: idProceso.</p>
         */
        RECHAZADO("[PROCESO-%d] RECHAZADO"),

        /**
         * El proceso solicita accesos adicionales a secciones del
         * archivo.
         * <p>Parámetros: idProceso, representación textual del
         * vector de solicitud (por ejemplo, {@code "{1,0,2}"}).</p>
         */
        SOLICITUD("[PROCESO-%d] SOLICITUD: solicitud=%s"),

        /**
         * El proceso queda bloqueado porque la concesión llevaría
         * a un estado inseguro.
         * <p>Parámetros: idProceso.</p>
         */
        BLOQUEADO("[PROCESO-%d] BLOQUEADO"),

        /**
         * Se conceden los accesos solicitados.
         * <p>Parámetros: idProceso, representación textual del
         * vector de asignación actual del proceso (por ejemplo,
         * {@code "{3,1,2}"}).</p>
         */
        ACCESO_CONCEDIDO("[PROCESO-%d] ACCESO_CONCEDIDO: asignacion=%s"),

        /**
         * El proceso libera accesos a secciones del archivo.
         * <p>Parámetros: idProceso, representación textual del
         * vector de liberación (por ejemplo, {@code "{1,0,1}"}).</p>
         */
        LIBERACION("[PROCESO-%d] LIBERACION: liberacion=%s"),

        /**
         * El proceso se da de baja del sistema.
         * <p>Parámetros: idProceso.</p>
         */
        BAJA("[PROCESO-%d] BAJA"),

        /**
         * El proceso finaliza su ejecución (salida final con
         * resumen). Este evento debe registrarse siempre, tanto
         * al terminar normalmente como al ser interrumpido.
         * <p>Parámetros: idProceso, solicitudesCompletadas,
         * aceptado ({@code true}/{@code false}).</p>
         */
        FIN("[PROCESO-%d] FIN: solicitudes_completadas=%d, aceptado=%s");

        private final String formato;

        EventoProceso(String formato) {
            this.formato = formato;
        }

        /**
         * Genera la cadena de evento completa sustituyendo los
         * marcadores de formato por los valores proporcionados.
         *
         * @param args valores a insertar en el formato, en el orden
         *             indicado en la documentación de cada constante
         *             (el primero es siempre el idProceso)
         * @return cadena de evento lista para registrar
         */
        public String registrar(Object... args) {
            return String.format(formato, args);
        }

        /**
         * Devuelve un patrón de búsqueda para filtrar eventos de este
         * tipo generados por un proceso concreto. Útil en los tests
         * para contar o localizar eventos de un proceso específico.
         *
         * @param idProceso identificador del proceso
         * @return patrón, por ejemplo {@code "[PROCESO-0] SOLICITUD"}
         */
        public String patron(int idProceso) {
            return String.format("[PROCESO-%d] %s", idProceso, name());
        }
    }

    // ---------------------------------------------------------------
    // Formatos de evento — Gestor de Archivos
    // ---------------------------------------------------------------

    /**
     * Formatos normalizados de los eventos que registra el Gestor
     * de Archivos durante su ejecución.
     *
     * <p>El Gestor opera como un servidor: recoge las peticiones
     * que los procesos depositan en el monitor, evalúa la seguridad
     * del estado resultante ejecutando el algoritmo del banquero,
     * y comunica la resolución al proceso.</p>
     *
     * <p><strong>Uso típico:</strong></p>
     * <pre>{@code
     * eventos.add(
     *     EventoGestor.PROCESO_REGISTRADO.registrar(idProceso, numRegistrados)
     * );
     * // Resultado: "[GESTOR] PROCESO_REGISTRADO: proceso=0, registrados=1"
     * }</pre>
     *
     * <p><strong>Uso en tests:</strong></p>
     * <pre>{@code
     * long seguros = eventos.stream()
     *     .filter(e -> e.contains(EventoGestor.ESTADO_SEGURO.patron()))
     *     .count();
     *
     * boolean gestorInicio = eventos.stream()
     *     .anyMatch(e -> e.contains(EventoGestor.INICIO.patron()));
     * }</pre>
     */
    enum EventoGestor {

        /**
         * El Gestor inicia su ejecución.
         * <p>Parámetros: representación textual del vector de
         * recursos totales (por ejemplo, {@code "{10,5,7}"}).</p>
         */
        INICIO("[GESTOR] INICIO: total=%s"),

        /**
         * Un proceso se registra con éxito en el sistema.
         * <p>Parámetros: idProceso, número de procesos
         * actualmente registrados.</p>
         */
        PROCESO_REGISTRADO("[GESTOR] PROCESO_REGISTRADO: proceso=%d, registrados=%d"),

        /**
         * Un proceso es rechazado en el control de admisión porque
         * su incorporación haría inseguro el sistema.
         * <p>Parámetros: idProceso.</p>
         */
        PROCESO_RECHAZADO("[GESTOR] PROCESO_RECHAZADO: proceso=%d"),

        /**
         * El Gestor evalúa una solicitud de recursos de un proceso.
         * <p>Parámetros: idProceso, resultado de la evaluación
         * (cadena {@code "CONCEDIDA"} o {@code "BLOQUEADA"}).</p>
         */
        SOLICITUD_EVALUADA("[GESTOR] SOLICITUD_EVALUADA: proceso=%d, resultado=%s"),

        /**
         * Se ha verificado que el estado del sistema es seguro y se
         * ha obtenido la secuencia segura. Este evento se registra
         * cada vez que se ejecuta el algoritmo de seguridad con
         * resultado positivo.
         * <p>Parámetros: representación textual de la secuencia
         * segura (por ejemplo, {@code "{P1,P3,P0,P2,P4}"}).</p>
         */
        ESTADO_SEGURO("[GESTOR] ESTADO_SEGURO: secuencia=%s"),

        /**
         * Un proceso libera recursos. Se registra tras actualizar
         * las matrices del monitor.
         * <p>Parámetros: idProceso, representación textual del
         * vector de disponibles tras la liberación
         * (por ejemplo, {@code "{5,3,4}"}).</p>
         */
        RECURSOS_LIBERADOS("[GESTOR] RECURSOS_LIBERADOS: proceso=%d, disponible=%s"),

        /**
         * Un proceso se da de baja del sistema.
         * <p>Parámetros: idProceso, número de procesos
         * registrados restantes.</p>
         */
        PROCESO_BAJA("[GESTOR] PROCESO_BAJA: proceso=%d, registrados=%d"),

        /**
         * El Gestor finaliza su ejecución (salida final con
         * resumen). Debe registrarse siempre, incluso al ser
         * interrumpido.
         * <p>Parámetros: procesosAtendidos (aceptados +
         * rechazados), solicitudesEvaluadas.</p>
         */
        FIN("[GESTOR] FIN: procesos_atendidos=%d, solicitudes_evaluadas=%d");

        private final String formato;

        EventoGestor(String formato) {
            this.formato = formato;
        }

        /**
         * Genera la cadena de evento completa sustituyendo los
         * marcadores de formato por los valores proporcionados.
         *
         * @param args valores a insertar en el formato, en el orden
         *             indicado en la documentación de cada constante
         * @return cadena de evento lista para registrar
         */
        public String registrar(Object... args) {
            return String.format(formato, args);
        }

        /**
         * Devuelve un patrón de búsqueda para filtrar eventos de
         * este tipo. Útil en los tests para contar o localizar
         * eventos del Gestor.
         *
         * @return patrón, por ejemplo
         *         {@code "[GESTOR] PROCESO_REGISTRADO"}
         */
        public String patron() {
            return "[GESTOR] " + name();
        }
    }

    // ---------------------------------------------------------------
    // Generador de identificadores únicos de proceso
    // ---------------------------------------------------------------

    /**
     * Conjunto concurrente de identificadores ya asignados.
     *
     * <p>Utilizado internamente por {@link #siguienteIdProceso()}
     * para garantizar que cada identificador generado sea único.
     * Se implementa como vista de conjunto sobre un
     * {@link ConcurrentHashMap}, que es thread-safe y lock-free
     * para las operaciones de inserción.</p>
     */
    Set<Integer> IDS_ASIGNADOS =
        ConcurrentHashMap.newKeySet();

    /**
     * Genera un identificador entero único y no secuencial para
     * un proceso.
     *
     * <p>El identificador se genera aleatoriamente en el rango
     * [1, {@link Integer#MAX_VALUE}] y se verifica que no haya
     * sido asignado previamente. Al ser aleatorio y no secuencial,
     * el alumno no puede asumir que el ID sirva como índice de
     * un array, forzando el uso de estructuras asociativas
     * ({@link java.util.Map}) para gestionar los datos por
     * proceso.</p>
     *
     * <p>El método es seguro para su uso concurrente: la
     * unicidad se garantiza mediante {@link Set#add(Object)}
     * sobre un conjunto respaldado por
     * {@link ConcurrentHashMap}.</p>
     *
     * <p><strong>Uso típico:</strong></p>
     * <pre>{@code
     * int miId = Constantes.siguienteIdProceso();
     * // miId es un valor aleatorio único, NO un índice secuencial
     * }</pre>
     *
     * @return un entero positivo único que identifica al proceso
     */
    static int siguienteIdProceso() {
        boolean asignado = false;
        int id = 0;
        while (!asignado) {
            id = ThreadLocalRandom.current()
                .nextInt(1, Integer.MAX_VALUE);
            if (IDS_ASIGNADOS.add(id)) {
                asignado = true;
            }
        }
        return id;
    }

    // ---------------------------------------------------------------
    // Generador de números aleatorios
    // ---------------------------------------------------------------

    /**
     * Genera un entero aleatorio en el rango [min, max] (ambos
     * inclusive).
     *
     * <p>Utiliza {@link ThreadLocalRandom}, que es seguro para su
     * uso concurrente desde múltiples hilos sin necesidad de
     * sincronización externa ni contención entre hilos.</p>
     *
     * @param min límite inferior del rango (inclusive)
     * @param max límite superior del rango (inclusive)
     * @return un entero aleatorio en [min, max]
     * @throws IllegalArgumentException si min &gt; max
     */
    static int aleatorioEntre(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException(
                "min (" + min + ") no puede ser mayor que max (" + max + ")");
        }
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }
}
