package es.ujaen.ssccdd2026.semaforos.datos;

import java.util.List;

/**
 * Interfaz que define el contrato del proceso sistema de la simulación.
 *
 * El proceso sistema es el orquestador de la simulación completa. Se
 * encarga de crear y lanzar el gestor de memoria, crear progresivamente
 * los procesos a intervalos aleatorios, y gestionar la finalización
 * ordenada de todos los procesos cuando se cumple el tiempo de simulación.
 *
 * La clase que implemente esta interfaz debe registrar todos los eventos
 * significativos de su ejecución en la lista de eventos compartida,
 * utilizando los enumerados de formato definidos en Constantes
 * (EventoSistema). Esta lista sustituye completamente a la salida
 * por consola: el proceso sistema no debe escribir en System.out ni
 * System.err.
 *
 * Para la ejecución de los hilos, el proceso sistema debe utilizar un
 * ExecutorService obtenido mediante las factorías de la clase Executors.
 * No se deben crear hilos directamente mediante new Thread().
 */
public interface SistemaSimulacion extends Runnable {

    // ---------------------------------------------------------------
    // Método factoría
    // ---------------------------------------------------------------

    /**
     * Crea el proceso sistema con la configuración indicada.
     * El sistema crea internamente los {@link DatosCompartidos},
     * los {@link Semaforos}, la lista de eventos y el gestor de
     * memoria.
     *
     * @param factorTiempo factor de escala temporal (> 0;
     *                     1.0 = tiempo real, valores menores
     *                     aceleran la simulación)
     * @param maxProcesos  número máximo de procesos a crear (> 0)
     * @return nueva instancia de SistemaSimulacion
     * @throws IllegalArgumentException si los parámetros son
     *                                  inválidos
     */
    static SistemaSimulacion crear(double factorTiempo,
                                   int maxProcesos) {
        // TODO: sustituir por new TareaSistemaSimulacion(...)
        return new es.ujaen.ssccdd2026.semaforos.tareas.TareaSistemaSimulacion(factorTiempo, maxProcesos);
    }

    // ---------------------------------------------------------------
    // Métodos del contrato
    // ---------------------------------------------------------------

    /**
     * Devuelve los datos compartidos del sistema.
     * Esta referencia permite a los tests acceder al estado del sistema
     * para verificar invariantes como la consistencia de marcos.
     *
     * @return instancia de DatosCompartidos (nunca null)
     */
    DatosCompartidos getDatosCompartidos();

    /**
     * Devuelve la lista de procesos creados durante la ejecución.
     * Los procesos aparecen en orden de creación. La lista puede
     * estar vacía si se consulta antes de que el sistema haya
     * creado algún proceso, y crece a medida que se crean nuevos.
     *
     * @return lista de procesos creados (nunca null)
     */
    List<Proceso> getProcesosCreados();

    /**
     * Devuelve la referencia al gestor de memoria del sistema.
     * El gestor se crea durante la construcción del sistema y
     * está disponible desde antes de iniciar la ejecución.
     *
     * @return instancia de GestorMemoria (nunca null)
     */
    GestorMemoria getGestorMemoria();

    /**
     * Devuelve la lista de eventos registrados durante la simulación.
     * Es la misma referencia compartida por todos los procesos y el
     * gestor, y es el mecanismo principal de verificación de los tests.
     * Es una CopyOnWriteArrayList, thread-safe para lecturas y
     * escrituras concurrentes.
     *
     * @return lista de eventos (nunca null)
     */
    List<String> getEventos();
}
