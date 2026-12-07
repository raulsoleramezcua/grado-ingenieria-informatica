package es.ujaen.ssccdd2026.mensajes.utils;

import es.ujaen.ssccdd2026.mensajes.Constantes.Prioridad;
import es.ujaen.ssccdd2026.mensajes.Constantes.Recurso;
import es.ujaen.ssccdd2026.mensajes.Constantes.TipoMensaje;
import es.ujaen.ssccdd2026.mensajes.datos.Respuesta;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import javax.jms.Connection;
import javax.jms.JMSException;
import javax.jms.MessageConsumer;
import javax.jms.MessageProducer;
import javax.jms.Queue;
import javax.jms.Session;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests de la utilidad {@link Serializacion} centrados en el tipo de
 * mensaje {@link Respuesta}.
 *
 * <h2>Qué se valida y por qué</h2>
 *
 * Los gestores publican respuestas en
 * {@code colaRespuestasServidor()} y el ServidorES reenvía cada
 * respuesta al cliente correspondiente, fijando antes el flag
 * {@code vencida} si procede. Estos tests verifican que esa cadena
 * de envíos preserva todos los campos del record y que el método
 * de copia {@link Respuesta#conVencida(boolean)} —empleado por el
 * ServidorES para sellar el vencimiento— produce respuestas
 * serializables sin modificar el resto.
 *
 * Se cubren:
 * <ul>
 *   <li><strong>Escenarios tipo</strong>: respuestas ordinarias para
 *       cada combinación habitual de recurso y prioridad.</li>
 *   <li><strong>Escenarios límite</strong>: tiempos de servicio
 *       extremos, vencimiento marcado por el ServidorES, píldora
 *       envenenada y deserialización desde JSON literal.</li>
 *   <li><strong>Escenarios incorrectos</strong>: validaciones del
 *       record y entradas que la utilidad debe rechazar con
 *       {@link IllegalArgumentException}.</li>
 * </ul>
 *
 * El entorno JMS se monta sobre un broker ActiveMQ embebido (ver
 * {@link BrokerEmbebido}); cada test envía y recibe sobre la misma
 * cola privada.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SerializacionRespuestaTest {

    private static final String COLA = "test.serializacion.respuesta";

    private BrokerEmbebido broker;
    private Connection conexion;
    private Session sesion;
    private Queue cola;
    private MessageProducer productor;
    private MessageConsumer consumidor;

    /**
     * Arranca el broker embebido y abre los recursos JMS comunes a
     * todos los tests de la clase. El alumno puede tomar este
     * patrón como referencia para escribir tests de integración
     * propios contra un broker temporal.
     */
    @BeforeAll
    void prepararEntornoJms() throws Exception {
        broker = new BrokerEmbebido();
        conexion = broker.nuevaConexionIniciada();
        sesion = conexion.createSession(false, Session.AUTO_ACKNOWLEDGE);
        cola = sesion.createQueue(COLA);
        productor = sesion.createProducer(cola);
        consumidor = sesion.createConsumer(cola);
    }

    @AfterAll
    void cerrarEntornoJms() throws Exception {
        productor.close();
        consumidor.close();
        sesion.close();
        conexion.close();
        broker.close();
    }

    // -----------------------------------------------------------------
    // Escenario tipo
    // -----------------------------------------------------------------

    /**
     * Escenario tipo: el gestor publica una respuesta ordinaria con
     * {@code vencida = false}; el receptor la recupera intacta. Es
     * el flujo gestor → ServidorES en condiciones normales.
     */
    @Test
    @DisplayName("Ida y vuelta de una respuesta ordinaria por una cola JMS")
    void respuestaOrdinaria_idaYVuelta_preservaTodosLosCampos() throws JMSException {
        Respuesta enviada = new Respuesta(
                TipoMensaje.NORMAL,
                42, 7,
                Recurso.DISCO, Prioridad.ALTA,
                Instant.parse("2026-05-05T10:30:00Z"),
                Duration.ofMillis(2500),
                false);

        productor.send(Serializacion.aTextMessage(sesion, enviada));
        Respuesta recibida = Serializacion.aRespuesta(consumidor.receive(2_000L));

        assertEquals(enviada, recibida);
    }

    /**
     * Escenario paramétrico: cubre los tres recursos del sistema
     * para asegurar que cualquiera puede generar respuestas
     * serializables.
     */
    @ParameterizedTest(name = "Recurso {0}: ida y vuelta correcta")
    @EnumSource(Recurso.class)
    void respuestaOrdinaria_paraCadaRecurso_idaYVueltaCorrecta(Recurso recurso)
            throws JMSException {
        Respuesta enviada = new Respuesta(
                TipoMensaje.NORMAL,
                1, 0, recurso, Prioridad.NORMAL,
                Instant.parse("2026-01-01T00:00:00Z"),
                Duration.ofSeconds(2),
                false);

        productor.send(Serializacion.aTextMessage(sesion, enviada));
        Respuesta recibida = Serializacion.aRespuesta(consumidor.receive(2_000L));

        assertEquals(recurso, recibida.recurso());
        assertEquals(enviada, recibida);
    }

    // -----------------------------------------------------------------
    // Escenarios límite
    // -----------------------------------------------------------------

    /**
     * Escenario límite: tras pasar por
     * {@link Respuesta#conVencida(boolean)} —el método que usa el
     * ServidorES para marcar el vencimiento—, la respuesta sigue
     * siendo serializable y el flag se transmite correctamente.
     *
     * Es la garantía de que el alumno puede mutar de forma
     * inmutable el campo {@code vencida} y reenviar la respuesta
     * por otra cola sin perder datos.
     */
    @Test
    @DisplayName("Límite: respuesta marcada vencida por el servidor")
    void respuesta_marcadaVencidaPorElServidor_idaYVueltaCorrecta() throws JMSException {
        Respuesta delGestor = new Respuesta(
                TipoMensaje.NORMAL,
                1, 0,
                Recurso.IMPRESORA, Prioridad.BAJA,
                Instant.parse("2026-05-05T10:30:00Z"),
                Duration.ofSeconds(40),  // por encima del umbral de Prioridad.BAJA
                false);
        Respuesta marcada = delGestor.conVencida(true);

        productor.send(Serializacion.aTextMessage(sesion, marcada));
        Respuesta recibida = Serializacion.aRespuesta(consumidor.receive(2_000L));

        assertTrue(recibida.vencida(),
                "El flag de vencimiento debe transmitirse fielmente");
        assertEquals(delGestor.tiempoServicio(), recibida.tiempoServicio(),
                "conVencida() no debe alterar el tiempo de servicio");
    }

    /**
     * Escenario límite: tiempo de servicio cero. Aunque inusual,
     * es un valor legal que ocurre cuando un gestor responde
     * inmediatamente en simulaciones aceleradas con factor de
     * tiempo muy pequeño.
     */
    @Test
    @DisplayName("Límite: tiempoServicio = Duration.ZERO")
    void respuestaOrdinaria_tiempoServicioCero_seConserva() throws JMSException {
        Respuesta enviada = new Respuesta(
                TipoMensaje.NORMAL,
                1, 0, Recurso.RED, Prioridad.ALTA,
                Instant.parse("2026-01-01T00:00:00Z"),
                Duration.ZERO,
                false);

        productor.send(Serializacion.aTextMessage(sesion, enviada));
        Respuesta recibida = Serializacion.aRespuesta(consumidor.receive(2_000L));

        assertEquals(Duration.ZERO, recibida.tiempoServicio());
    }

    /**
     * Escenario límite: tiempo de servicio con resolución de
     * milisegundos. Es la unidad típica del campo y se preserva sin
     * pérdida.
     */
    @Test
    @DisplayName("Límite: tiempoServicio expresado en milisegundos no se redondea")
    void respuestaOrdinaria_tiempoServicioMillis_sePreserva() throws JMSException {
        Duration t = Duration.ofMillis(1234);
        Respuesta enviada = new Respuesta(
                TipoMensaje.NORMAL,
                1, 0, Recurso.DISCO, Prioridad.NORMAL,
                Instant.parse("2026-01-01T00:00:00Z"),
                t,
                false);

        productor.send(Serializacion.aTextMessage(sesion, enviada));
        Respuesta recibida = Serializacion.aRespuesta(consumidor.receive(2_000L));

        assertEquals(t.toMillis(), recibida.tiempoServicio().toMillis());
    }

    /**
     * Escenario límite: la píldora envenenada
     * ({@link Respuesta#terminacion()}) se transmite con
     * {@code tipo == TERMINACION}. La usa el orquestador del
     * servidor sobre el buzón compartido de respuestas para que
     * el ServidorES la reciba a través de su {@code select}.
     */
    @Test
    @DisplayName("Límite: la píldora envenenada se transmite con tipo TERMINACION")
    void respuestaTerminacion_idaYVuelta_mantieneTipoTerminacion() throws JMSException {
        Respuesta pildora = Respuesta.terminacion();

        productor.send(Serializacion.aTextMessage(sesion, pildora));
        Respuesta recibida = Serializacion.aRespuesta(consumidor.receive(2_000L));

        assertEquals(TipoMensaje.TERMINACION, recibida.tipo());
        assertFalse(recibida.vencida(),
                "Una píldora envenenada nunca está marcada como vencida");
    }

    /**
     * Escenario límite: deserialización desde una cadena JSON
     * literal. Refleja el caso de los tests del profesor que
     * inyectan respuestas sintéticas para probar el comportamiento
     * del cliente sin necesidad de un gestor real.
     */
    @Test
    @DisplayName("Límite: deserialización de respuesta desde JSON literal")
    void respuestaOrdinaria_desdeJsonLiteral_seDeserializaCorrectamente() {
        String json = """
                {
                  "tipo": "NORMAL",
                  "idPeticion": 99,
                  "idCliente": 3,
                  "recurso": "DISCO",
                  "prioridad": "ALTA",
                  "instanteEnvio": "2026-04-01T08:15:30Z",
                  "tiempoServicio": "PT2.5S",
                  "vencida": true
                }
                """;

        Respuesta r = Serializacion.aRespuesta(json);

        assertEquals(99, r.idPeticion());
        assertEquals(Recurso.DISCO, r.recurso());
        assertEquals(Duration.ofMillis(2500), r.tiempoServicio());
        assertTrue(r.vencida());
    }

    // -----------------------------------------------------------------
    // Escenarios incorrectos
    // -----------------------------------------------------------------

    /**
     * Escenario incorrecto: JSON malformado. La utilidad lanza
     * {@link IllegalArgumentException} sin filtrar la excepción
     * subyacente de Jackson, lo que evita que el alumno tenga que
     * capturar tipos de la biblioteca JSON.
     */
    @Test
    @DisplayName("Incorrecto: JSON malformado lanza IllegalArgumentException")
    void aRespuesta_jsonMalformado_lanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> Serializacion.aRespuesta("no es json"));
    }

    /**
     * Escenario incorrecto: el constructor canónico de
     * {@link Respuesta} rechaza {@code tiempoServicio} negativo.
     * Esto previene que un gestor mal programado introduzca
     * valores absurdos en la cola.
     */
    @Test
    @DisplayName("Incorrecto: tiempoServicio negativo lanza IllegalArgumentException")
    void respuestaOrdinaria_tiempoServicioNegativo_lanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Respuesta(
                        TipoMensaje.NORMAL,
                        1, 0,
                        Recurso.DISCO, Prioridad.ALTA,
                        Instant.now(),
                        Duration.ofSeconds(-1),
                        false));
    }

    /**
     * Escenario incorrecto: una respuesta ordinaria sin recurso es
     * inválida. El alumno no debería poder serializarla.
     */
    @Test
    @DisplayName("Incorrecto: recurso null en respuesta ordinaria")
    void respuestaOrdinaria_recursoNull_lanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Respuesta(
                        TipoMensaje.NORMAL,
                        1, 0,
                        null, Prioridad.ALTA,
                        Instant.now(),
                        Duration.ofSeconds(1),
                        false));
    }

    /**
     * Escenario incorrecto: el campo {@code tipo} no puede ser
     * {@code null}, ni siquiera para el constructor canónico.
     * Bloquea cualquier intento de serializar un mensaje sin
     * discriminador.
     */
    @Test
    @DisplayName("Incorrecto: tipo null lanza IllegalArgumentException")
    void respuesta_tipoNull_lanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Respuesta(
                        null,
                        0, 0, Recurso.DISCO, Prioridad.ALTA,
                        Instant.EPOCH, Duration.ZERO, false));
    }
}
