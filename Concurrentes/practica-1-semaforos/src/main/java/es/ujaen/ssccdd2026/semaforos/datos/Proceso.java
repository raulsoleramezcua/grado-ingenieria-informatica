package es.ujaen.ssccdd2026.semaforos.datos;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Interfaz que define el contrato de un proceso de la simulación.
 *
 * Un proceso simula el comportamiento de un proceso del sistema operativo
 * que necesita marcos de memoria para ejecutarse. Su ciclo de vida comprende
 * tres fases: inicio (solicitar marcos iniciales al gestor y esperar),
 * ejecución (ciclos con posibles fallos de página) y finalización (liberar
 * todos los marcos asignados).
 *
 * La clase que implemente esta interfaz debe registrar todos los eventos
 * significativos de su ejecución en la lista de eventos compartida,
 * utilizando los enumerados de formato definidos en Constantes
 * (EventoProceso). Esta lista sustituye completamente a la salida
 * por consola: ningún proceso debe escribir en System.out ni System.err.
 */
public interface Proceso extends Runnable {

    // ---------------------------------------------------------------
    // Métodos factoría
    // ---------------------------------------------------------------

    /**
     * Crea un proceso con marcos lógicos y ciclos aleatorios.
     *
     * @param id           identificador único del proceso (>= 0)
     * @param datos        contenedor de variables compartidas
     * @param semaforos    contenedor de semáforos
     * @param eventos      lista de eventos compartida
     * @param factorTiempo factor de escala temporal (> 0)
     * @return nueva instancia de Proceso
     * @throws IllegalArgumentException si los parámetros son
     *                                  inválidos
     */
    static Proceso crear(int id,
                         DatosCompartidos datos,
                         Semaforos semaforos,
                         CopyOnWriteArrayList<String> eventos,
                         double factorTiempo) {
        // TODO: sustituir por new TareaProceso(...)
        return new es.ujaen.ssccdd2026.semaforos.tareas.TareaProceso(semaforos, datos, id, eventos, factorTiempo);
    }

    /**
     * Crea un proceso con marcos lógicos y ciclos deterministas,
     * útil para tests que requieren valores concretos.
     *
     * @param id                 identificador único (>= 0)
     * @param datos              contenedor de variables compartidas
     * @param semaforos          contenedor de semáforos
     * @param eventos            lista de eventos compartida
     * @param factorTiempo       factor de escala temporal (> 0)
     * @param totalMarcosLogicos marcos lógicos del proceso (4–8)
     * @param numEjecuciones     ciclos de ejecución (8–12)
     * @return nueva instancia de Proceso
     * @throws IllegalArgumentException si los parámetros son
     *                                  inválidos
     */
    static Proceso crear(int id,
                         DatosCompartidos datos,
                         Semaforos semaforos,
                         CopyOnWriteArrayList<String> eventos,
                         double factorTiempo,
                         int totalMarcosLogicos,
                         int numEjecuciones) {
        // TODO: sustituir por new TareaProceso(...)
        return new es.ujaen.ssccdd2026.semaforos.tareas.TareaProceso(semaforos, datos, id, eventos, factorTiempo, totalMarcosLogicos, numEjecuciones);
    }

    /**
     * Crea un proceso con secuencia determinista de accesos a marcos.
     *
     * A diferencia de las otras sobrecargas, esta permite especificar
     * la secuencia exacta de marcos lógicos que el proceso accederá
     * en cada ciclo de ejecución. El número de ciclos se deduce de la
     * longitud del array. Esto elimina toda aleatoriedad del
     * comportamiento del proceso, permitiendo tests 100% deterministas
     * sobre la política de reemplazo FIFO.
     *
     * @param id                      identificador único (>= 0)
     * @param datos                   contenedor de variables compartidas
     * @param semaforos                contenedor de semáforos
     * @param eventos                 lista de eventos compartida
     * @param factorTiempo            factor de escala temporal (> 0)
     * @param totalMarcosLogicos      marcos lógicos del proceso (4–8)
     * @param secuenciaAccesosMarcos  secuencia de marcos lógicos a
     *                                acceder; longitud en [8, 12],
     *                                cada elemento en
     *                                [1, totalMarcosLogicos]
     * @return nueva instancia de Proceso
     * @throws IllegalArgumentException si los parámetros son inválidos
     */
    static Proceso crear(int id,
                         DatosCompartidos datos,
                         Semaforos semaforos,
                         CopyOnWriteArrayList<String> eventos,
                         double factorTiempo,
                         int totalMarcosLogicos,
                         int[] secuenciaAccesosMarcos) {
        // TODO: sustituir por new TareaProceso(...)
        return new es.ujaen.ssccdd2026.semaforos.tareas.TareaProceso(semaforos, datos, id, eventos, factorTiempo, totalMarcosLogicos, secuenciaAccesosMarcos);
    }

    // ---------------------------------------------------------------
    // Métodos del contrato
    // ---------------------------------------------------------------

    /**
     * Indica si el proceso llegó a ejecutar su método {@code run()}.
     * Un proceso cancelado antes de arrancar (por ejemplo, mediante
     * {@code Future.cancel(true)} antes de que el executor inicie
     * su ejecución) devuelve {@code false}.
     *
     * @return {@code true} si {@code run()} se ejecutó al menos
     *         parcialmente
     */
    boolean haEjecutado();

    /**
     * Devuelve el identificador único del proceso.
     *
     * @return identificador del proceso (entero no negativo)
     */
    int getId();

    /**
     * Devuelve el número total de marcos lógicos que este proceso
     * necesita para su ejecución completa.
     * Este valor se determina aleatoriamente al crear el proceso
     * y permanece constante durante toda su vida.
     *
     * @return número de marcos lógicos (entre 4 y 8)
     */
    int getTotalMarcosLogicos();

    /**
     * Devuelve el número total de ciclos de ejecución que debe completar
     * este proceso.
     * Este valor se determina aleatoriamente al crear el proceso
     * y permanece constante durante toda su vida.
     *
     * @return número de ciclos (entre 8 y 12)
     */
    int getTotalCiclos();

    /**
     * Devuelve el número de ciclos de ejecución completados hasta el momento.
     * Comienza en 0 y se incrementa con cada ciclo que el proceso completa.
     * Al finalizar la ejecución, debe coincidir con getTotalCiclos().
     *
     * @return número de ciclos completados
     */
    int getCiclosCompletados();

    /**
     * Devuelve el número de fallos de página acumulados durante la ejecución.
     * Comienza en 0 y se incrementa cada vez que el proceso accede a un
     * marco lógico que no está cargado en memoria.
     *
     * @return número de fallos de página
     */
    int getFallosPagina();

    /**
     * Devuelve una copia de la lista de marcos lógicos actualmente cargados
     * en memoria física.
     * El orden de la lista refleja el orden de carga: el primer elemento
     * es el marco más antiguo (el primero que se reemplazaría según la
     * política FIFO).
     * Al finalizar la ejecución, esta lista debe estar vacía (todos los
     * marcos liberados).
     *
     * @return copia de la lista de marcos en memoria (nunca null)
     */
    List<Integer> getMarcosEnMemoria();

    /**
     * Devuelve la referencia a la lista de eventos compartida del sistema.
     * Es la misma lista compartida por todos los procesos, el gestor y
     * el proceso sistema. Se utiliza como sustituto completo de la
     * salida por consola: todos los mensajes que el proceso generaría
     * por pantalla se registran en esta lista mediante los enumerados
     * de formato de Constantes.
     *
     * @return lista de eventos compartida (nunca null)
     */
    List<String> getEventos();
}
