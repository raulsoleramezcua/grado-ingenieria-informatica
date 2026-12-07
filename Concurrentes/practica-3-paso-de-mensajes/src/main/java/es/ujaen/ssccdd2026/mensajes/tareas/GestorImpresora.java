package es.ujaen.ssccdd2026.mensajes.tareas;

import es.ujaen.ssccdd2026.mensajes.Constantes;
import es.ujaen.ssccdd2026.mensajes.Constantes.Recurso;

import java.util.List;

/**
 * Interfaz que define el contrato del proceso {@code GestorImpresora}.
 *
 * El gestor de impresora consume peticiones del buzón
 * {@link Constantes#colaRecursoImpresora()} y las atiende en modo
 * <strong>exclusivo FIFO</strong>: una única petición en curso en
 * cada instante y orden estricto de llegada al buzón.
 *
 * Cada respuesta se publica en el buzón
 * {@link Constantes#colaRespuestasServidor()} con
 * {@code vencida = false}: marcar la respuesta como vencida es
 * responsabilidad exclusiva del ServidorES.
 *
 * Los eventos se registran mediante
 * {@link Constantes.EventoGestor} con primer parámetro
 * {@link Recurso#IMPRESORA}.
 */
public interface GestorImpresora extends Runnable {

    // ---------------------------------------------------------------
    // Método factoría
    // ---------------------------------------------------------------

    /**
     * Crea un gestor de impresora con los parámetros indicados.
     *
     * @param urlBroker    URL del intermediario JMS (no nula ni vacía)
     * @param factorTiempo factor de escala temporal (> 0; 1.0 = tiempo real)
     * @return nueva instancia de GestorImpresora
     * @throws IllegalArgumentException si los parámetros son inválidos
     */
    static GestorImpresora crear(String urlBroker, double factorTiempo) {
        return new TareaGestorImpresora(urlBroker, factorTiempo);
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
