package es.ujaen.ssccdd2026.mensajes.tareas;

import es.ujaen.ssccdd2026.mensajes.Constantes;
import es.ujaen.ssccdd2026.mensajes.Constantes.Recurso;

import java.util.List;

/**
 * Interfaz que define el contrato del proceso {@code GestorDisco}.
 *
 * El gestor de disco consume peticiones del buzón
 * {@link Constantes#colaRecursoDisco()} y las atiende respetando la
 * política de <strong>lectores–escritores con prioridad a lectores</strong>:
 * varias {@link Constantes.Operacion#LECTURA} pueden ejecutarse en
 * paralelo, pero una {@link Constantes.Operacion#ESCRITURA} es
 * mutuamente excluyente con cualquier otro acceso. Si al liberar el
 * recurso hay lectores y escritores esperando, los lectores pasan
 * primero.
 *
 * Cada respuesta se publica en el buzón
 * {@link Constantes#colaRespuestasServidor()} con
 * {@code vencida = false}: marcar la respuesta como vencida es
 * responsabilidad exclusiva del ServidorES.
 *
 * La coordinación interna entre los hilos de lectura concurrente y
 * de exclusión con la escritura puede apoyarse libremente en
 * {@code java.util.concurrent} (la frontera JMS es sólo hacia fuera).
 *
 * Los eventos se registran mediante
 * {@link Constantes.EventoGestor} con primer parámetro
 * {@link Recurso#DISCO}.
 */
public interface GestorDisco extends Runnable {

    // ---------------------------------------------------------------
    // Método factoría
    // ---------------------------------------------------------------

    /**
     * Crea un gestor de disco con los parámetros indicados.
     *
     * @param urlBroker    URL del intermediario JMS (no nula ni vacía)
     * @param factorTiempo factor de escala temporal (> 0; 1.0 = tiempo real)
     * @return nueva instancia de GestorDisco
     * @throws IllegalArgumentException si los parámetros son inválidos
     */
    static GestorDisco crear(String urlBroker, double factorTiempo) {
        return new TareaGestorDisco(urlBroker, factorTiempo);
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
     * procesado y respondido. Debe coincidir con el número de eventos
     * {@link Constantes.EventoGestor#PETICION_PROCESADA} registrados.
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
