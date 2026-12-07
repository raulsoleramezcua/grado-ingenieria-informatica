package es.ujaen.ssccdd2026.gestorarchivos.datos;

import es.ujaen.ssccdd2026.gestorarchivos.Constantes;
import es.ujaen.ssccdd2026.gestorarchivos.monitor.MonitorRecursos;

/**
 * Interfaz del monitor de control de recursos del sistema de
 * archivos.
 *
 * <p>Define el contrato del monitor que encapsula las
 * estructuras de datos compartidas del sistema (las matrices
 * del algoritmo del banquero) y proporciona la sincronización
 * entre los procesos y el Gestor de Archivos. Es un
 * <strong>objeto pasivo</strong> (no extiende
 * {@code Runnable}): los hilos-proceso y el hilo-gestor
 * invocan directamente sus métodos sincronizados.</p>
 *
 * <p>El monitor proporciona la infraestructura de
 * sincronización necesaria (exclusión mutua y variables de
 * condición) pero <strong>no toma decisiones</strong> sobre
 * admisión ni seguridad, ni ejecuta el algoritmo del
 * banquero: todas esas evaluaciones son responsabilidad
 * exclusiva del {@link GestorArchivos}.</p>
 *
 * <p>Los métodos se organizan en tres grupos:</p>
 * <ol>
 *   <li><strong>Métodos invocados por los
 *       procesos-cliente</strong>:
 *       {@link #registrar(int, int[])},
 *       {@link #solicitarRecursos(int, int[])},
 *       {@link #liberarRecursos(int, int[])},
 *       {@link #darDeBaja(int)}.</li>
 *   <li><strong>Métodos invocados por el Gestor de
 *       Archivos</strong>:
 *       {@link #obtenerPeticion()},
 *       {@link #resolverPeticion(int,
 *       Constantes.Resolucion)}.
 *   </li>
 *   <li><strong>Métodos de inspección</strong> (para tests):
 *       {@link #getDisponible()},
 *       {@link #getAsignacion(int)},
 *       {@link #getNecesidad(int)},
 *       {@link #getAsignacionTotal()},
 *       {@link #getNumProcesosRegistrados()}.</li>
 * </ol>
 *
 * <p>Los métodos de inspección devuelven <strong>copias
 * defensivas</strong> (no referencias internas) para evitar
 * que los tests alteren el estado del monitor. Los métodos
 * que acceden al estado del monitor deben estar sincronizados
 * con el mismo mecanismo que protege las operaciones, para
 * garantizar una vista consistente.</p>
 *
 * <p>El alumno debe completar la clase
 * {@link MonitorRecursos}, que proporciona el esqueleto de
 * la implementación. El método factoría
 * {@link #crear(int[])} instancia dicha clase.</p>
 *
 * @see MonitorRecursos
 * @see GestorArchivos
 * @see Proceso
 * @see Peticion
 * @see Constantes
 */
public interface InterfaceMonitorRecursos {

    // -----------------------------------------------------------
    // Métodos invocados por los procesos-cliente
    // -----------------------------------------------------------

    /**
     * Deposita una solicitud de registro declarando el vector
     * de máximos y espera a que el Gestor resuelva la admisión.
     *
     * <p>El proceso queda bloqueado dentro del monitor hasta
     * que el Gestor de Archivos evalúe la petición mediante
     * {@link #resolverPeticion(int, Constantes.Resolucion)} y
     * comunique su decisión
     * ({@link Constantes.Resolucion#ACEPTADO} o
     * {@link Constantes.Resolucion#RECHAZADO}).</p>
     *
     * @param proceso identificador único del proceso
     * @param maximos vector de máximos declarados (una
     *                componente por sección)
     * @return {@code true} si el Gestor acepta al proceso;
     *         {@code false} si lo rechaza
     * @throws InterruptedException si el hilo es interrumpido
     *         durante la espera
     */
    boolean registrar(int proceso, int[] maximos)
        throws InterruptedException;

    /**
     * Deposita una solicitud de accesos adicionales a las
     * secciones indicadas y espera a que el Gestor la resuelva.
     *
     * <p>Si la concesión llevaría a un estado inseguro, el
     * proceso permanece bloqueado en una variable de condición
     * del monitor hasta que una liberación de recursos por
     * parte de otro proceso cambie el estado del sistema y el
     * Gestor determine que la concesión es segura.</p>
     *
     * @param proceso   identificador del proceso
     * @param solicitud vector de accesos adicionales
     *                  solicitados (una componente por sección)
     * @throws IllegalArgumentException si la solicitud excede
     *         la necesidad declarada del proceso
     * @throws InterruptedException si el hilo es interrumpido
     *         durante la espera
     */
    void solicitarRecursos(int proceso, int[] solicitud)
        throws InterruptedException;

    /**
     * Libera los accesos indicados, actualiza las matrices
     * del monitor ({@code Asignacion}, {@code Necesidad},
     * {@code Disponible}) y señaliza a los procesos que
     * puedan estar bloqueados esperando recursos.
     *
     * @param proceso    identificador del proceso
     * @param liberacion vector de accesos a liberar (una
     *                   componente por sección, sin negativos)
     */
    void liberarRecursos(int proceso, int[] liberacion);

    /**
     * Da de baja al proceso: libera todos los recursos que
     * tenga asignados, lo elimina del registro y señaliza a
     * procesos bloqueados.
     *
     * <p>Tras esta operación, las filas del proceso en las
     * matrices {@code Max}, {@code Asignacion} y
     * {@code Necesidad} quedan eliminadas y
     * {@link #getNumProcesosRegistrados()} se decrementa.
     * Este método se invoca al finalizar la ejecución del
     * proceso, tanto en terminación normal como tras una
     * interrupción.</p>
     *
     * @param proceso identificador del proceso
     */
    void darDeBaja(int proceso);

    // -----------------------------------------------------------
    // Métodos invocados por el Gestor de Archivos
    // -----------------------------------------------------------

    /**
     * Recoge la siguiente petición pendiente depositada por
     * un proceso-cliente (ya sea de registro o de solicitud
     * de recursos).
     *
     * <p>Si no hay peticiones, el Gestor queda bloqueado en
     * una variable de condición del monitor hasta que un
     * proceso deposite una. La petición devuelta contiene
     * toda la información necesaria para que el Gestor pueda
     * evaluarla (identificador del proceso, tipo de petición,
     * datos asociados). Al retornar, el monitor queda libre
     * para que otros procesos depositen nuevas peticiones o
     * realicen liberaciones.</p>
     *
     * @return la siguiente {@link Peticion} pendiente
     * @throws InterruptedException si el hilo es interrumpido
     *         durante la espera
     */
    Peticion obtenerPeticion() throws InterruptedException;

    /**
     * Comunica al proceso la decisión del Gestor sobre su
     * petición pendiente y, en su caso, actualiza las
     * estructuras internas del monitor.
     *
     * <p>Según la resolución:</p>
     * <ul>
     *   <li>{@link Constantes.Resolucion#ACEPTADO}: se
     *       inicializan las filas del proceso en las matrices
     *       del banquero ({@code Max}, {@code Asignacion},
     *       {@code Necesidad}) y se desbloquea al proceso.
     *   </li>
     *   <li>{@link Constantes.Resolucion#RECHAZADO}: el
     *       proceso no se registra; se desbloquea para que
     *       finalice.</li>
     *   <li>{@link Constantes.Resolucion#CONCEDIDA}: se
     *       actualizan las matrices ({@code Asignacion},
     *       {@code Necesidad}, {@code Disponible}) con los
     *       datos de la solicitud y se desbloquea al proceso.
     *   </li>
     *   <li>{@link Constantes.Resolucion#BLOQUEADA}: el
     *       proceso permanece bloqueado; su petición queda
     *       pendiente de reevaluación tras futuras
     *       liberaciones de recursos.</li>
     * </ul>
     *
     * @param proceso    identificador del proceso
     * @param resolucion decisión del Gestor
     *        ({@link Constantes.Resolucion})
     */
    void resolverPeticion(
        int proceso, Constantes.Resolucion resolucion);

    // -----------------------------------------------------------
    // Métodos de inspección (para tests)
    // -----------------------------------------------------------

    /**
     * Devuelve una copia del vector de recursos disponibles.
     *
     * @return copia defensiva del vector {@code Disponible}
     */
    int[] getDisponible();

    /**
     * Devuelve una copia del vector de asignación del proceso
     * indicado.
     *
     * @param proceso identificador del proceso
     * @return copia defensiva de {@code Asignacion[proceso]}
     */
    int[] getAsignacion(int proceso);

    /**
     * Devuelve una copia del vector de necesidad del proceso
     * indicado.
     *
     * @param proceso identificador del proceso
     * @return copia defensiva de {@code Necesidad[proceso]}
     */
    int[] getNecesidad(int proceso);

    /**
     * Devuelve la suma de todas las filas de la matriz de
     * asignación.
     *
     * @return vector donde cada componente es
     *         {@code Σ Asignacion[i][j]} para todo proceso
     *         {@code i} registrado
     */
    int[] getAsignacionTotal();

    /**
     * Devuelve el número de procesos actualmente registrados
     * en el sistema.
     *
     * @return número de procesos registrados
     */
    int getNumProcesosRegistrados();

    // -----------------------------------------------------------
    // Método factoría
    // -----------------------------------------------------------

    /**
     * Crea un monitor vacío (sin procesos registrados) con el
     * vector de recursos totales indicado.
     *
     * <p>El vector {@code Disponible} se inicializa con los
     * mismos valores que {@code totalRecursos}. Las matrices
     * {@code Max}, {@code Asignacion} y {@code Necesidad}
     * están vacías.</p>
     *
     * @param totalRecursos vector de capacidades totales por
     *        sección (no nulo, no vacío, sin negativos)
     * @return nueva instancia de {@link InterfaceMonitorRecursos}
     * @throws IllegalArgumentException si el vector es nulo,
     *         vacío o contiene componentes negativos
     */
    static InterfaceMonitorRecursos crear(int[] totalRecursos) {
        return new MonitorRecursos(totalRecursos);
    }
}
