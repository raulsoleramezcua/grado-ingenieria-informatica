package es.ujaen.ssccdd2026.mensajes.datos;

import es.ujaen.ssccdd2026.mensajes.Constantes.Operacion;
import es.ujaen.ssccdd2026.mensajes.Constantes.Prioridad;
import es.ujaen.ssccdd2026.mensajes.Constantes.Recurso;
import es.ujaen.ssccdd2026.mensajes.Constantes.TipoMensaje;

import java.time.Instant;

/**
 * Petición de E/S que un cliente envía al ServidorES y que éste
 * enruta al gestor del recurso correspondiente.
 *
 * Es un objeto inmutable: una vez creada, sus campos no pueden
 * modificarse. La estructura se corresponde literalmente con la
 * tabla «Peticion» de la Sección 2.1 del análisis y diseño y está
 * fijada por el enunciado: el equipo no debe añadir, renombrar
 * ni eliminar campos.
 *
 * Cuando {@code tipo == TERMINACION} el mensaje funciona como
 * píldora envenenada: sólo el campo {@code tipo} es significativo
 * y los demás se rellenan con valores convencionales —el receptor
 * los ignora—.
 *
 * @param tipo            discriminador NORMAL / TERMINACION
 * @param idPeticion      identificador único de la petición
 * @param idCliente       identificador del cliente emisor
 * @param recurso         recurso destinatario
 * @param operacion       operación a ejecutar
 * @param prioridad       prioridad asignada por el cliente
 * @param tamBloques      tamaño del dato, en bloques
 * @param instanteEnvio   instante en que el cliente depositó la
 *                        petición en el buzón de prioridad
 */
public record Peticion(
        TipoMensaje tipo,
        int idPeticion,
        int idCliente,
        Recurso recurso,
        Operacion operacion,
        Prioridad prioridad,
        int tamBloques,
        Instant instanteEnvio) {

    /**
     * Constructor canónico con validación. El validado completo se
     * aplica únicamente a las peticiones ordinarias; para las
     * píldoras envenenadas basta con que el campo {@code tipo} sea
     * {@link TipoMensaje#TERMINACION}.
     */
    public Peticion {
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
                        "El recurso no puede ser null en una petición ordinaria");
            }
            if (operacion == null) {
                throw new IllegalArgumentException(
                        "La operación no puede ser null en una petición ordinaria");
            }
            if (prioridad == null) {
                throw new IllegalArgumentException(
                        "La prioridad no puede ser null en una petición ordinaria");
            }
            if (tamBloques < 0) {
                throw new IllegalArgumentException(
                        "El tamaño en bloques no puede ser negativo: "
                                + tamBloques);
            }
            if (instanteEnvio == null) {
                throw new IllegalArgumentException(
                        "El instante de envío no puede ser null en una "
                                + "petición ordinaria");
            }
        }
    }

    /**
     * Construye una píldora envenenada de tipo {@link TipoMensaje#TERMINACION}.
     * Sólo el discriminador {@code tipo} es significativo; el resto
     * de campos se rellenan con valores convencionales que el
     * receptor debe ignorar.
     *
     * @return petición de terminación
     */
    public static Peticion terminacion() {
        return new Peticion(
                TipoMensaje.TERMINACION,
                0, 0,
                Recurso.DISCO, Operacion.LECTURA, Prioridad.NORMAL,
                0, Instant.EPOCH);
    }
}
