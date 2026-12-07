package es.ujaen.ssccdd2026.mensajes.jms;

import es.ujaen.ssccdd2026.mensajes.datos.Peticion;
import es.ujaen.ssccdd2026.mensajes.datos.Respuesta;
import es.ujaen.ssccdd2026.mensajes.utils.Serializacion;

import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.Connection;
import javax.jms.JMSException;
import javax.jms.MessageProducer;
import javax.jms.Queue;
import javax.jms.Session;

/**
 * Utilidad interna del paquete {@code jms} que publica los mensajes
 * de terminación con los que los orquestadores disparan el cierre
 * ordenado de las tareas.
 *
 * Para cada destino, abre una conexión JMS efímera, deposita en la
 * cola un mensaje cuyo {@link Peticion#tipo()} o
 * {@link Respuesta#tipo()} es {@code TERMINACION}, y libera todos
 * los recursos. La consume internamente el código de
 * {@code OrquestadorXxx.terminar()}: no forma parte de la API
 * pública y los tests, así como el código del alumno, no deben
 * referenciar esta clase directamente.
 */
final class PublicadorTerminacion {

    private PublicadorTerminacion() {
        /* Clase de utilidad. */
    }

    /**
     * Publica una {@link Peticion#terminacion()} en la cola indicada.
     * Abre y cierra una conexión JMS efímera para esta única
     * publicación: el orquestador no necesita mantener recursos
     * adicionales para la terminación.
     *
     * @param urlBroker  URL del intermediario JMS
     * @param nombreCola nombre completo de la cola destino
     * @throws JMSException si el broker rechaza la conexión o la publicación
     */
    static void publicarTerminacionPeticion(String urlBroker, String nombreCola)
            throws JMSException {
        ActiveMQConnectionFactory fabrica =
                new ActiveMQConnectionFactory(urlBroker);
        try (Connection conexion = fabrica.createConnection()) {
            conexion.start();
            try (Session sesion =
                         conexion.createSession(false, Session.AUTO_ACKNOWLEDGE)) {
                Queue cola = sesion.createQueue(nombreCola);
                try (MessageProducer productor = sesion.createProducer(cola)) {
                    productor.send(Serializacion.aTextMessage(
                            sesion, Peticion.terminacion()));
                }
            }
        }
    }

    /**
     * Publica una {@link Respuesta#terminacion()} en la cola indicada.
     *
     * @param urlBroker  URL del intermediario JMS
     * @param nombreCola nombre completo de la cola destino
     * @throws JMSException si el broker rechaza la conexión o la publicación
     */
    static void publicarTerminacionRespuesta(String urlBroker, String nombreCola)
            throws JMSException {
        ActiveMQConnectionFactory fabrica =
                new ActiveMQConnectionFactory(urlBroker);
        try (Connection conexion = fabrica.createConnection()) {
            conexion.start();
            try (Session sesion =
                         conexion.createSession(false, Session.AUTO_ACKNOWLEDGE)) {
                Queue cola = sesion.createQueue(nombreCola);
                try (MessageProducer productor = sesion.createProducer(cola)) {
                    productor.send(Serializacion.aTextMessage(
                            sesion, Respuesta.terminacion()));
                }
            }
        }
    }
}
