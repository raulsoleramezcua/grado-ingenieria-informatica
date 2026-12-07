package es.ujaen.ssccdd2026.mensajes.datos;

import es.ujaen.ssccdd2026.mensajes.Constantes.Prioridad;
import es.ujaen.ssccdd2026.mensajes.Constantes.Recurso;
import es.ujaen.ssccdd2026.mensajes.Constantes.TipoMensaje;

import java.time.Duration;
import java.time.Instant;

/**
 * Respuesta a una petición de E/S. La generan los gestores tras
 * procesar una petición y la deposita en
 * {@link es.ujaen.ssccdd2026.mensajes.Constantes#colaRespuestasServidor()}
 * para que el ServidorES la reenvíe al cliente correspondiente.
 *
 * Es un objeto inmutable: una vez creada, sus campos no pueden
 * modificarse. La estructura se corresponde literalmente con la
 * tabla «Respuesta» de la Sección 2.1 del análisis y diseño y está
 * fijada por el enunciado: el equipo no debe añadir, renombrar ni
 * eliminar campos.
 *
 * El campo {@code vencida} lo deja a {@code false} el gestor y lo
 * fija el ServidorES al reenviar la respuesta, comparando el tiempo
 * total transcurrido contra el umbral asociado a la prioridad. Como
 * los records son inmutables, se proporciona el método de copia
 * {@link #conVencida(boolean)} que devuelve una nueva instancia con
 * el flag actualizado.
 *
 * Cuando {@code tipo == TERMINACION} el mensaje funciona como
 * píldora envenenada: sólo el campo {@code tipo} es significativo.
 *
 * @param tipo            discriminador NORMAL / TERMINACION
 * @param idPeticion      identificador único de la petición original
 * @param idCliente       identificador del cliente destinatario
 * @param recurso         recurso atendido
 * @param prioridad       prioridad original de la petición
 * @param instanteEnvio   instante de envío original (copiado de la petición)
 * @param tiempoServicio  tiempo que el gestor dedicó al procesamiento
 * @param vencida         {@code true} si el tiempo total supera el
 *                        umbral asociado a la prioridad; lo fija el
 *                        ServidorES, no el gestor
 */
public record Respuesta(
        TipoMensaje tipo,
        int idPeticion,
        int idCliente,
        Recurso recurso,
        Prioridad prioridad,
        Instant instanteEnvio,
        Duration tiempoServicio,
        boolean vencida) {

    /**
     * Constructor canónico con validación. El validado completo se
     * aplica únicamente a las respuestas ordinarias; para las
     * píldoras envenenadas basta con que el campo {@code tipo} sea
     * {@link TipoMensaje#TERMINACION}.
     */
    public Respuesta {
        if (tipo == null) {
            throw new IllegalArgumentException(
                    "El tipo de mensaje no puede ser null");
        }
        if (tipo == TipoMensaje.NORMAL) {
            if (idPeticion < 0) {
                throw new IllegalArgumentException(
                        "El identificador de petición no puede ser negativo: "
                                + idPeticion);
            }
            if (idCliente < 0) {
                throw new IllegalArgumentException(
                        "El identificador de cliente no puede ser negativo: "
                                + idCliente);
            }
            if (recurso == null) {
                throw new IllegalArgumentException(
                        "El recurso no puede ser null en una respuesta ordinaria");
            }
            if (prioridad == null) {
                throw new IllegalArgumentException(
                        "La prioridad no puede ser null en una respuesta ordinaria");
            }
            if (instanteEnvio == null) {
                throw new IllegalArgumentException(
                        "El instante de envío no puede ser null en una "
                                + "respuesta ordinaria");
            }
            if (tiempoServicio == null) {
                throw new IllegalArgumentException(
                        "El tiempo de servicio no puede ser null en una "
                                + "respuesta ordinaria");
            }
            if (tiempoServicio.isNegative()) {
                throw new IllegalArgumentException(
                        "El tiempo de servicio no puede ser negativo: "
                                + tiempoServicio);
            }
        }
    }

    /**
     * Devuelve una copia de esta respuesta con el flag
     * {@code vencida} actualizado al valor indicado. Útil para que
     * el ServidorES marque la respuesta como vencida tras comparar
     * el tiempo total contra el umbral asociado a la prioridad,
     * sin modificar el resto de campos.
     *
     * @param nuevaVencida nuevo valor del flag de vencimiento
     * @return nueva respuesta idéntica salvo en {@code vencida}
     */
    public Respuesta conVencida(boolean nuevaVencida) {
        return new Respuesta(
                tipo, idPeticion, idCliente, recurso, prioridad,
                instanteEnvio, tiempoServicio, nuevaVencida);
    }

    /**
     * Construye una píldora envenenada de tipo {@link TipoMensaje#TERMINACION}.
     * Sólo el discriminador {@code tipo} es significativo.
     *
     * @return respuesta de terminación
     */
    public static Respuesta terminacion() {
        return new Respuesta(
                TipoMensaje.TERMINACION,
                0, 0,
                Recurso.DISCO, Prioridad.NORMAL,
                Instant.EPOCH, Duration.ZERO, false);
    }
}
