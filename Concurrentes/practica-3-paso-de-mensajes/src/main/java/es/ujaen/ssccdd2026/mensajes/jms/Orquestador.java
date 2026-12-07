package es.ujaen.ssccdd2026.mensajes.jms;

import es.ujaen.ssccdd2026.mensajes.Constantes;

import java.util.List;

/**
 * Contrato común de los orquestadores especializados de la práctica.
 *
 * La práctica establece un orquestador <strong>distinto para cada
 * tipo de tarea</strong> ({@link OrquestadorClientes},
 * {@link OrquestadorServidor}, {@link OrquestadorGestorDisco},
 * {@link OrquestadorGestorImpresora} y {@link OrquestadorGestorRed}).
 * Cada uno gestiona su propio
 * {@link java.util.concurrent.ExecutorService} y puede arrancarse o
 * detenerse <strong>independientemente</strong> del resto, lo que
 * permite a los tests verificar dos propiedades clave:
 *
 * <ul>
 *   <li><strong>Disponibilidad asíncrona.</strong> El orden y el
 *       instante en que cada proceso pasa a estar disponible es
 *       arbitrario; el sistema completo debe llegar al régimen
 *       estable independientemente de quién arranca primero.</li>
 *   <li><strong>Robustez.</strong> Un cliente que comienza antes de
 *       que el ServidorES esté escuchando no debe perder peticiones
 *       (los buzones JMS las almacenan); un gestor que arranca tarde
 *       encuentra peticiones esperando en su buzón; el ServidorES
 *       que ve un gestor lento sigue procesando el resto.</li>
 * </ul>
 *
 * El ciclo de vida común es:
 *
 * <pre>{@code
 * Orquestador o = OrquestadorXxx.crear(...);
 * o.iniciar();                       // crea executor, lanza tareas
 * // ... la simulación corre ...
 * o.terminar();                      // dispara la terminación ordenada
 * o.esperarTerminacion(timeoutMs);   // espera al cierre limpio
 * }</pre>
 *
 * El orquestador registra sus eventos con
 * {@link Constantes.EventoOrquestador} parametrizados con la
 * {@link #getEtiqueta() etiqueta} que devuelve esta interfaz, lo que
 * permite a los tests localizar los eventos de cada orquestador sin
 * ambigüedad.
 */
public interface Orquestador {

    /**
     * Crea el {@link java.util.concurrent.ExecutorService} interno y
     * lanza las tareas que este orquestador gestiona. Una vez
     * invocado, las tareas comienzan a operar y a publicar eventos.
     *
     * @throws IllegalStateException si el orquestador ya estaba
     *                               iniciado
     */
    void iniciar();

    /**
     * Inicia la terminación ordenada de las tareas de este
     * orquestador, según el patrón diseñado en la Sección 2.5 del
     * análisis (típicamente, envío de píldoras envenenadas a los
     * buzones correspondientes). El método retorna en cuanto la
     * señal de terminación se ha emitido; la espera al cierre
     * efectivo se realiza con {@link #esperarTerminacion(long)}.
     *
     * Llamar a {@code terminar()} antes de {@code iniciar()} o más
     * de una vez se considera no operación.
     */
    void terminar();

    /**
     * Espera, hasta el timeout indicado, a que todas las tareas de
     * este orquestador hayan terminado y a que el executor interno
     * se haya cerrado limpiamente.
     *
     * @param timeoutMs tiempo máximo de espera, en milisegundos (>= 0)
     * @return {@code true} si el cierre se completó dentro del plazo,
     *         {@code false} si el plazo expiró antes
     * @throws InterruptedException si el hilo invocador es interrumpido
     */
    boolean esperarTerminacion(long timeoutMs) throws InterruptedException;

    /**
     * Indica si el orquestador tiene tareas activas: {@code true}
     * tras un {@link #iniciar()} y mientras alguna tarea siga viva;
     * {@code false} antes de iniciarse y tras el cierre completo.
     *
     * @return estado de actividad
     */
    boolean estaActivo();

    /**
     * Devuelve la etiqueta que identifica a este orquestador en los
     * eventos. Coincide con una de las constantes
     * {@code Constantes.ETIQUETA_ORQUESTADOR_*}.
     *
     * @return etiqueta del orquestador (nunca null)
     */
    String getEtiqueta();

    /**
     * Devuelve la lista local de eventos del orquestador. No incluye
     * los eventos de las tareas gestionadas: cada tarea expone su
     * propia lista a través de su método {@code getEventos()}.
     *
     * @return lista de eventos del orquestador (nunca null)
     */
    List<String> getEventos();
}
