package es.ujaen.ssccdd2026.mensajes.tareas;

import es.ujaen.ssccdd2026.mensajes.Constantes;

import java.util.List;

/**
 * Interfaz que define el contrato del proceso {@code ServidorES} de
 * la simulación.
 *
 * El ServidorES es el único punto por el que pasa cualquier mensaje
 * del sistema. En su bucle principal:
 * <ul>
 *   <li>Aplica una sentencia {@code select} (en JMS, sin sondeo) sobre
 *       los tres buzones de prioridad y, según el diseño del equipo,
 *       también sobre el buzón compartido de respuestas. La política
 *       que rige las guardas debe coincidir con la diseñada en la
 *       Sección 2.2 del análisis y diseño.</li>
 *   <li>Enruta cada petición al buzón del recurso correspondiente.</li>
 *   <li>Recoge las respuestas de los gestores del buzón compartido,
 *       calcula el tiempo total y marca la respuesta como vencida si
 *       supera el umbral asociado a la prioridad
 *       ({@link Constantes#TIEMPO_MAX_ALTA_SEG},
 *       {@link Constantes#TIEMPO_MAX_NORMAL_SEG} o
 *       {@link Constantes#TIEMPO_MAX_BAJA_SEG}).</li>
 *   <li>Reenvía cada respuesta al buzón privado del cliente solicitante.</li>
 *   <li>Aplica el patrón de terminación diseñado en la Sección 2.5
 *       (típicamente, píldora envenenada por los buzones correspondientes).</li>
 * </ul>
 *
 * La clase que implemente esta interfaz debe registrar sus eventos
 * mediante {@link Constantes.EventoServidor}, sin escribir en
 * {@code System.out} ni {@code System.err}.
 */
public interface Servidor extends Runnable {

    // ---------------------------------------------------------------
    // Método factoría
    // ---------------------------------------------------------------

    /**
     * Crea un ServidorES con los parámetros indicados.
     *
     * @param urlBroker    URL del intermediario JMS (no nula ni vacía)
     * @param factorTiempo factor de escala temporal (> 0; 1.0 = tiempo real)
     * @return nueva instancia de Servidor
     * @throws IllegalArgumentException si los parámetros son inválidos
     */
    static Servidor crear(String urlBroker, double factorTiempo) {
        return new TareaServidor(urlBroker, factorTiempo);
    }

    // ---------------------------------------------------------------
    // Métodos del contrato
    // ---------------------------------------------------------------

    /**
     * Indica si el servidor llegó a ejecutar su método {@code run()}.
     *
     * @return {@code true} si {@code run()} se ejecutó al menos
     *         parcialmente
     */
    boolean haEjecutado();

    /**
     * Devuelve el número de peticiones que el servidor ha extraído
     * de los tres buzones de prioridad y enrutado a los buzones de
     * recurso. Debe coincidir con el número de eventos
     * {@link Constantes.EventoServidor#PETICION_ENRUTADA} registrados.
     *
     * @return peticiones enrutadas
     */
    int getPeticionesEnrutadas();

    /**
     * Devuelve el número de respuestas que el servidor ha recogido
     * del buzón compartido de respuestas y reenviado al cliente
     * correspondiente. Debe coincidir con el número de eventos
     * {@link Constantes.EventoServidor#RESPUESTA_REENVIADA} registrados.
     *
     * @return respuestas reenviadas
     */
    int getRespuestasReenviadas();

    /**
     * Devuelve el número de respuestas reenviadas que el servidor ha
     * detectado como vencidas (tiempo total superior al umbral de la
     * prioridad asociada a la petición).
     *
     * @return respuestas vencidas detectadas
     */
    int getRespuestasVencidas();

    /**
     * Devuelve la lista local de eventos del servidor. La lista debe
     * ser una {@code CopyOnWriteArrayList} para soportar lectura
     * concurrente desde los tests mientras el servidor sigue activo.
     *
     * @return lista de eventos del servidor (nunca null)
     */
    List<String> getEventos();
}
