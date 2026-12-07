package es.ujaen.ssccdd2026.gestorarchivos.datos;

import es.ujaen.ssccdd2026.gestorarchivos.Constantes;
import es.ujaen.ssccdd2026.gestorarchivos.tareas.TareaProceso;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Interfaz de un proceso de la simulación.
 *
 * <p>Define el contrato de un proceso que accede
 * concurrentemente al sistema de archivos. Extiende
 * {@link Runnable}: la lógica del ciclo de vida completo
 * (registro, solicitudes, liberaciones, baja) se implementa
 * en el método {@link #run()}.</p>
 *
 * <p>El ciclo de vida de un proceso
 * <strong>aceptado</strong> produce la siguiente secuencia
 * de eventos:</p>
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
 * <p>Si un proceso es interrumpido durante cualquier fase
 * de su ciclo de vida (incluido el bloqueo dentro de
 * {@link InterfaceMonitorRecursos#solicitarRecursos(int, int[])}),
 * debe finalizar de forma ordenada: liberar todos los
 * recursos asignados a través del monitor, registrar el
 * evento {@link Constantes.EventoProceso#FIN} con el resumen
 * de su actividad, y garantizar que la invariante de
 * conservación del sistema se mantiene.</p>
 *
 * <p>La clase de implementación se encuentra en el paquete
 * {@code es.ujaen.ssccdd2026.gestorarchivos.tareas} con el
 * nombre {@code TareaProceso}. Los métodos factoría
 * instancian dicha clase.</p>
 *
 * @see InterfaceMonitorRecursos
 * @see GestorArchivos
 * @see Constantes.EventoProceso
 */
public interface Proceso extends Runnable {

    /**
     * Devuelve el identificador único del proceso.
     *
     * @return identificador del proceso (entero positivo)
     */
    int getId();

    /**
     * Devuelve una copia del vector de máximos declarado en
     * la creación del proceso.
     *
     * @return copia defensiva del vector de máximos
     */
    int[] getMaximos();

    /**
     * Devuelve el número total de solicitudes que el proceso
     * debe realizar durante su fase de trabajo.
     *
     * @return número de solicitudes configuradas
     */
    int getNumSolicitudes();

    /**
     * Devuelve el número de solicitudes completadas hasta el
     * momento.
     *
     * <p>Al finalizar un proceso aceptado, debe coincidir
     * con {@link #getNumSolicitudes()}.</p>
     *
     * @return número de solicitudes completadas
     */
    int getSolicitudesCompletadas();

    /**
     * Indica si el Gestor aceptó el registro del proceso.
     *
     * <p>Solo es significativo tras la fase de inicio.
     * Devuelve {@code false} si el proceso fue rechazado o
     * si aún no ha sido evaluado.</p>
     *
     * @return {@code true} si fue aceptado;
     *         {@code false} en caso contrario
     */
    boolean isAceptado();

    /**
     * Indica si el método {@link #run()} se ejecutó al menos
     * parcialmente.
     *
     * <p>Un proceso cancelado antes de arrancar devuelve
     * {@code false}. Para que funcione correctamente,
     * {@code run()} debe marcar el proceso como ejecutado al
     * inicio de su ejecución (antes de cualquier otra
     * operación), y el campo debe ser {@code volatile} para
     * garantizar la visibilidad entre hilos.</p>
     *
     * @return {@code true} si {@code run()} se ejecutó;
     *         {@code false} en caso contrario
     */
    boolean haEjecutado();

    /**
     * Devuelve la referencia a la lista de eventos compartida.
     *
     * @return lista de eventos de la simulación
     */
    List<String> getEventos();

    // -----------------------------------------------------------
    // Métodos factoría
    // -----------------------------------------------------------

    /**
     * Crea un proceso con solicitudes generadas
     * aleatoriamente durante la fase de trabajo.
     *
     * <p>En cada ciclo, el proceso genera un vector de
     * solicitud donde cada componente es un valor aleatorio
     * en el rango válido (sin exceder la necesidad restante),
     * y un vector de liberación coherente con la asignación
     * actual.</p>
     *
     * @param id             identificador único del proceso
     *                       (entero no negativo)
     * @param monitor        monitor de recursos compartido
     *                       (no nulo)
     * @param maximos        vector de máximos declarados (no
     *                       nulo, sin componentes negativos)
     * @param numSolicitudes número de solicitudes a realizar
     *                       (mayor que cero)
     * @param eventos        lista de eventos compartida
     *                       (no nula)
     * @param factorTiempo   factor de escala temporal
     *                       (positivo)
     * @return nueva instancia de {@link Proceso}
     * @throws IllegalArgumentException si algún parámetro es
     *         inválido: identificador negativo, referencias
     *         nulas, factor no positivo, máximos con
     *         componentes negativos o número de solicitudes
     *         menor o igual a cero
     */
    static Proceso crear(
            int id,
            InterfaceMonitorRecursos monitor,
            int[] maximos,
            int numSolicitudes,
            CopyOnWriteArrayList<String> eventos,
            double factorTiempo) {
        return new TareaProceso(
            id, monitor, maximos,
            numSolicitudes, eventos, factorTiempo);
    }

    /**
     * Crea un proceso con secuencias deterministas de
     * solicitudes y liberaciones.
     *
     * <p>Cada fila de {@code secuenciaSolicitudes[k]} es el
     * vector de solicitud para el ciclo k-ésimo; cada fila
     * de {@code secuenciaLiberaciones[k]} es el vector de
     * liberación correspondiente. Ambos arrays deben tener
     * longitud igual a {@code numSolicitudes}, y cada vector
     * debe tener longitud igual al número de secciones
     * (determinado por {@code maximos.length}). Permite
     * tests 100&nbsp;% deterministas sobre el comportamiento
     * del algoritmo.</p>
     *
     * @param id                    identificador único del
     *                              proceso (entero no
     *                              negativo)
     * @param monitor               monitor de recursos
     *                              compartido (no nulo)
     * @param maximos               vector de máximos
     *                              declarados (no nulo, sin
     *                              componentes negativos)
     * @param numSolicitudes        número de solicitudes a
     *                              realizar (mayor que cero)
     * @param secuenciaSolicitudes  matriz de solicitudes
     *                              predefinidas (no nula,
     *                              longitud igual a
     *                              {@code numSolicitudes})
     * @param secuenciaLiberaciones matriz de liberaciones
     *                              predefinidas (no nula,
     *                              longitud igual a
     *                              {@code numSolicitudes},
     *                              sin componentes negativos)
     * @param eventos               lista de eventos
     *                              compartida (no nula)
     * @param factorTiempo          factor de escala temporal
     *                              (positivo)
     * @return nueva instancia de {@link Proceso}
     * @throws IllegalArgumentException si algún parámetro es
     *         inválido: identificador negativo, referencias
     *         nulas, factor no positivo, máximos con
     *         componentes negativos, número de solicitudes
     *         menor o igual a cero, secuencias con longitud
     *         incorrecta, valores que exceden los máximos
     *         declarados, o vectores de liberación con
     *         componentes negativos
     */
    static Proceso crear(
            int id,
            InterfaceMonitorRecursos monitor,
            int[] maximos,
            int numSolicitudes,
            int[][] secuenciaSolicitudes,
            int[][] secuenciaLiberaciones,
            CopyOnWriteArrayList<String> eventos,
            double factorTiempo) {
        return new TareaProceso(
            id, monitor, maximos, numSolicitudes,
            secuenciaSolicitudes,
            secuenciaLiberaciones,
            eventos, factorTiempo);
    }
}
