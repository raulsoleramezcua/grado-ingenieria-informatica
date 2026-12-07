package es.ujaen.ssccdd2026.mensajes.tareas;

import es.ujaen.ssccdd2026.mensajes.Constantes;
import es.ujaen.ssccdd2026.mensajes.Constantes.Recurso;

import java.util.List;

/**
 * Interfaz que define el contrato del proceso {@code GestorRed}.
 *
 * El gestor de red consume peticiones del buzón
 * {@link Constantes#colaRecursoRed()} y las atiende en modo
 * <strong>compartido acotado</strong>: hasta {@code kConexiones}
 * peticiones simultáneas (por defecto, {@link Constantes#K_CONEXIONES}).
 * Las peticiones son independientes entre sí; no requieren
 * coordinación mutua, sólo limitar la concurrencia interna.
 *
 * Cada respuesta se publica en el buzón
 * {@link Constantes#colaRespuestasServidor()} con
 * {@code vencida = false}: marcar la respuesta como vencida es
 * responsabilidad exclusiva del ServidorES.
 *
 * La acotación a {@code kConexiones} se implementa internamente con
 * los mecanismos de {@code java.util.concurrent} adecuados (por
 * ejemplo, {@link java.util.concurrent.Semaphore} o un
 * {@link java.util.concurrent.ExecutorService} con tamaño fijo); la
 * frontera JMS afecta sólo a la comunicación con el resto de
 * procesos.
 *
 * Los eventos se registran mediante
 * {@link Constantes.EventoGestor} con primer parámetro
 * {@link Recurso#RED}.
 */
public interface GestorRed extends Runnable {

    // ---------------------------------------------------------------
    // Métodos factoría
    // ---------------------------------------------------------------

    /**
     * Crea un gestor de red con la concurrencia por defecto
     * {@link Constantes#K_CONEXIONES}.
     *
     * @param urlBroker    URL del intermediario JMS (no nula ni vacía)
     * @param factorTiempo factor de escala temporal (> 0)
     * @return nueva instancia de GestorRed
     * @throws IllegalArgumentException si los parámetros son inválidos
     */
    static GestorRed crear(String urlBroker, double factorTiempo) {
        return new TareaGestorRed(urlBroker, factorTiempo);
    }

    /**
     * Crea un gestor de red con una concurrencia explícita, útil
     * para tests con configuraciones distintas a la del escenario
     * estándar.
     *
     * @param urlBroker    URL del intermediario JMS (no nula ni vacía)
     * @param factorTiempo factor de escala temporal (> 0)
     * @param kConexiones  número máximo de peticiones concurrentes (> 0)
     * @return nueva instancia de GestorRed
     * @throws IllegalArgumentException si los parámetros son inválidos
     */
    static GestorRed crear(String urlBroker, double factorTiempo,
                           int kConexiones) {
        return new TareaGestorRed(urlBroker, factorTiempo, kConexiones);
    }

    // ---------------------------------------------------------------
    // Métodos del contrato
    // ---------------------------------------------------------------

    /**
     * Indica si el gestor llegó a ejecutar su método {@code run()}.
     *
     * @return {@code true} si {@code run()} se ejecutó al menos
     *         parcialmente
     */
    boolean haEjecutado();

    /**
     * Devuelve el número máximo de peticiones que el gestor puede
     * tener en curso simultáneamente.
     *
     * @return cota de concurrencia
     */
    int getKConexiones();

    /**
     * Devuelve el número total de peticiones que el gestor ha
     * procesado y respondido.
     *
     * @return peticiones procesadas
     */
    int getPeticionesProcesadas();

    /**
     * Devuelve la lista local de eventos del gestor.
     *
     * @return lista de eventos (nunca null)
     */
    List<String> getEventos();
}
