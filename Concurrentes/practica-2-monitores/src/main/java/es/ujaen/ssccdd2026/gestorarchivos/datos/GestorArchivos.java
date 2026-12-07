package es.ujaen.ssccdd2026.gestorarchivos.datos;

import es.ujaen.ssccdd2026.gestorarchivos.Constantes;
import es.ujaen.ssccdd2026.gestorarchivos.tareas
    .TareaGestorArchivos;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Interfaz del Gestor de Archivos.
 *
 * <p>Define el contrato del componente que simula el
 * comportamiento del sistema operativo en la gestión de
 * recursos. Extiende {@link Runnable}: su lógica se
 * implementa en el método {@link #run()}, que ejecuta un
 * bucle de procesamiento de peticiones de los procesos a
 * través del monitor.</p>
 *
 * <p>El Gestor es el componente que <strong>toma las
 * decisiones</strong> de admisión y asignación. Opera como
 * un servidor: recoge las peticiones que los procesos
 * depositan en el monitor (mediante
 * {@link InterfaceMonitorRecursos#obtenerPeticion()}), evalúa la
 * seguridad del estado resultante ejecutando el algoritmo
 * del banquero, y comunica la resolución al proceso a
 * través del monitor (mediante
 * {@link InterfaceMonitorRecursos#resolverPeticion(int,
 * Constantes.Resolucion)}).</p>
 *
 * <p>Todas las evaluaciones del algoritmo del banquero son
 * responsabilidad exclusiva del Gestor; el monitor se limita
 * a proporcionar la infraestructura de sincronización.</p>
 *
 * <p>El Gestor debe poder finalizarse limpiamente mediante
 * interrupción del hilo. Antes de terminar, debe garantizar
 * que no existen solicitudes pendientes sin resolver en el
 * monitor, y registrar su evento
 * {@link Constantes.EventoGestor#FIN} con el resumen de su
 * actividad.</p>
 *
 * <p>La clase de implementación se encuentra en el paquete
 * {@code es.ujaen.ssccdd2026.gestorarchivos.tareas} con el
 * nombre {@code TareaGestorArchivos}. El método factoría
 * {@link #crear(InterfaceMonitorRecursos, CopyOnWriteArrayList)}
 * instancia dicha clase.</p>
 *
 * @see InterfaceMonitorRecursos
 * @see Proceso
 * @see Constantes.EventoGestor
 */
public interface GestorArchivos extends Runnable {

    /**
     * Devuelve el número total de procesos que el Gestor
     * procesó en el control de admisión (tanto aceptados como
     * rechazados).
     *
     * @return número de procesos atendidos
     */
    int getProcesosAtendidos();

    /**
     * Devuelve el número total de solicitudes de recursos que
     * el Gestor evaluó.
     *
     * @return número de solicitudes evaluadas
     */
    int getSolicitudesEvaluadas();

    /**
     * Indica si el estado actual del sistema es seguro
     * (existe al menos una secuencia de finalización).
     *
     * <p>El Gestor es el responsable de ejecutar el algoritmo
     * de comprobación de seguridad de Dijkstra. Un sistema
     * sin procesos registrados es trivialmente seguro.</p>
     *
     * @return {@code true} si el estado es seguro;
     *         {@code false} en caso contrario
     */
    boolean esEstadoSeguro();

    /**
     * Devuelve la secuencia segura actual: lista de
     * identificadores de procesos en orden de finalización
     * segura.
     *
     * <p>Si el estado no es seguro, devuelve una lista
     * vacía.</p>
     *
     * @return lista de identificadores de procesos en orden
     *         seguro, o lista vacía si el estado es inseguro
     */
    List<Integer> getSecuenciaSegura();

    /**
     * Devuelve la referencia a la lista de eventos compartida.
     *
     * @return lista de eventos de la simulación
     */
    List<String> getEventos();

    // -----------------------------------------------------------
    // Método factoría
    // -----------------------------------------------------------

    /**
     * Crea un Gestor de Archivos vinculado al monitor indicado.
     *
     * @param monitor monitor de recursos compartido (no nulo)
     * @param eventos lista de eventos compartida (no nula)
     * @return nueva instancia de {@link GestorArchivos}
     * @throws IllegalArgumentException si algún parámetro es
     *         nulo
     */
    static GestorArchivos crear(
            InterfaceMonitorRecursos monitor,
            CopyOnWriteArrayList<String> eventos) {
        return new TareaGestorArchivos(monitor, eventos);
    }
}
