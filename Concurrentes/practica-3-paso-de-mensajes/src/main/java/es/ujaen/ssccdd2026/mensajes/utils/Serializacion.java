package es.ujaen.ssccdd2026.mensajes.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import es.ujaen.ssccdd2026.mensajes.datos.Peticion;
import es.ujaen.ssccdd2026.mensajes.datos.Respuesta;

import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.Session;
import javax.jms.TextMessage;

/**
 * Utilidad de serialización JSON para envolver los mensajes
 * {@link Peticion} y {@link Respuesta} en {@link TextMessage} de JMS,
 * y para desempaquetarlos en el extremo receptor.
 *
 * Esta clase encapsula completamente el detalle de la representación
 * sobre la cola: el código del equipo no debe construir cadenas JSON
 * a mano ni invocar Jackson directamente. Para enviar:
 *
 * <pre>{@code
 * TextMessage tm = Serializacion.aTextMessage(sesion, peticion);
 * productor.send(tm);
 * }</pre>
 *
 * Para recibir:
 *
 * <pre>{@code
 * Message msg = consumidor.receive();
 * Peticion p = Serializacion.aPeticion(msg);
 * }</pre>
 *
 * El {@link ObjectMapper} se crea una única vez como instancia
 * estática: Jackson garantiza que un {@code ObjectMapper} ya
 * configurado es seguro para uso concurrente desde múltiples hilos
 * sin sincronización adicional.
 */
public final class Serializacion {

    /** Mapper JSON compartido. Configurado con soporte de
     *  {@code java.time.Instant} y {@code java.time.Duration} a
     *  través del módulo JSR-310 y con marcas de tiempo en formato
     *  ISO-8601. */
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .findAndRegisterModules();

    private Serializacion() {
        /* Clase de utilidad: no se instancia. */
    }

    // ---------------------------------------------------------------
    // Peticion
    // ---------------------------------------------------------------

    /**
     * Serializa una {@link Peticion} a JSON y la envuelve en un
     * {@link TextMessage} creado por la sesión indicada.
     *
     * @param sesion   sesión JMS que crea el mensaje
     * @param peticion petición a serializar
     * @return {@link TextMessage} listo para enviar
     * @throws JMSException si la sesión falla al crear el mensaje
     */
    public static TextMessage aTextMessage(Session sesion, Peticion peticion)
            throws JMSException {
        return sesion.createTextMessage(aJson(peticion));
    }

    /**
     * Deserializa un mensaje JMS recibido en una {@link Peticion}.
     *
     * @param mensaje mensaje recibido por un consumidor
     * @return petición reconstruida
     * @throws JMSException si el mensaje no es un {@link TextMessage}
     *                      o si la lectura del cuerpo falla
     */
    public static Peticion aPeticion(Message mensaje) throws JMSException {
        return aPeticion(comoTexto(mensaje));
    }

    /**
     * Deserializa una cadena JSON en una {@link Peticion}.
     *
     * @param json texto JSON
     * @return petición reconstruida
     */
    public static Peticion aPeticion(String json) {
        Peticion resultado;
        try {
            resultado = MAPPER.readValue(json, Peticion.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(
                    "JSON no válido para Peticion: " + json, e);
        }
        return resultado;
    }

    // ---------------------------------------------------------------
    // Respuesta
    // ---------------------------------------------------------------

    /**
     * Serializa una {@link Respuesta} a JSON y la envuelve en un
     * {@link TextMessage} creado por la sesión indicada.
     *
     * @param sesion    sesión JMS que crea el mensaje
     * @param respuesta respuesta a serializar
     * @return {@link TextMessage} listo para enviar
     * @throws JMSException si la sesión falla al crear el mensaje
     */
    public static TextMessage aTextMessage(Session sesion, Respuesta respuesta)
            throws JMSException {
        return sesion.createTextMessage(aJson(respuesta));
    }

    /**
     * Deserializa un mensaje JMS recibido en una {@link Respuesta}.
     *
     * @param mensaje mensaje recibido por un consumidor
     * @return respuesta reconstruida
     * @throws JMSException si el mensaje no es un {@link TextMessage}
     *                      o si la lectura del cuerpo falla
     */
    public static Respuesta aRespuesta(Message mensaje) throws JMSException {
        return aRespuesta(comoTexto(mensaje));
    }

    /**
     * Deserializa una cadena JSON en una {@link Respuesta}.
     *
     * @param json texto JSON
     * @return respuesta reconstruida
     */
    public static Respuesta aRespuesta(String json) {
        Respuesta resultado;
        try {
            resultado = MAPPER.readValue(json, Respuesta.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(
                    "JSON no válido para Respuesta: " + json, e);
        }
        return resultado;
    }

    // ---------------------------------------------------------------
    // Utilidades internas
    // ---------------------------------------------------------------

    /**
     * Codifica un objeto cualquiera (Peticion o Respuesta) como
     * cadena JSON. Se publica como utilidad por si el equipo
     * necesita inspeccionar el contenido textual durante una
     * depuración.
     *
     * @param objeto objeto a serializar
     * @return cadena JSON resultante
     */
    public static String aJson(Object objeto) {
        String resultado;
        try {
            resultado = MAPPER.writeValueAsString(objeto);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Error inesperado al serializar a JSON: " + objeto, e);
        }
        return resultado;
    }

    /**
     * Extrae el cuerpo textual de un mensaje JMS, lanzando una
     * excepción descriptiva si el mensaje no es un
     * {@link TextMessage}.
     */
    private static String comoTexto(Message mensaje) throws JMSException {
        String resultado;
        if (mensaje instanceof TextMessage texto) {
            resultado = texto.getText();
        } else {
            throw new IllegalArgumentException(
                    "Se esperaba un TextMessage; recibido: "
                            + (mensaje == null ? "null"
                                               : mensaje.getClass().getName()));
        }
        return resultado;
    }
}
