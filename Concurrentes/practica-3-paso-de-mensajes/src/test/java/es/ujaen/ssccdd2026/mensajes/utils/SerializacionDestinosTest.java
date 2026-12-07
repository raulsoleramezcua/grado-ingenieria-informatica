package es.ujaen.ssccdd2026.mensajes.utils;

import es.ujaen.ssccdd2026.mensajes.Constantes;
import es.ujaen.ssccdd2026.mensajes.Constantes.Operacion;
import es.ujaen.ssccdd2026.mensajes.Constantes.Prioridad;
import es.ujaen.ssccdd2026.mensajes.Constantes.Recurso;
import es.ujaen.ssccdd2026.mensajes.Constantes.TipoMensaje;
import es.ujaen.ssccdd2026.mensajes.datos.Peticion;
import es.ujaen.ssccdd2026.mensajes.datos.Respuesta;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import javax.jms.Connection;
import javax.jms.JMSException;
import javax.jms.MessageConsumer;
import javax.jms.MessageProducer;
import javax.jms.Queue;
import javax.jms.Session;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests de integración que combinan {@link Serializacion} con todos
 * los <strong>destinos JMS</strong> que el alumno utilizará en la
 * práctica.
 *
 * <h2>Qué se valida y por qué</h2>
 *
 * Los nombres de cola son construidos por los métodos estáticos de
 * {@link Constantes}: {@code colaPeticionesAlta()},
 * {@code colaRecursoDisco()}, {@code colaRespuestasCliente(id)}, etc.
 * Todos llevan el prefijo {@link Constantes#NOMBRE_GRUPO}, lo que
 * evita colisiones entre equipos en el broker compartido del
 * servidor de la asignatura.
 *
 * Estos tests recorren cada uno de esos destinos abriendo un
 * productor y un consumidor JMS y verificando que el ciclo
 * Peticion/Respuesta → JSON → JMS → JSON funciona como contrato
 * cerrado, igual que ocurrirá durante la simulación real. Si algún
 * destino fallara, las tareas del alumno tampoco podrían
 * comunicarse correctamente con ese rol.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SerializacionDestinosTest {

    private BrokerEmbebido broker;
    private Connection conexion;
    private Session sesion;

    /**
     * Arranca el broker embebido y abre la conexión y la sesión JMS
     * comunes a todos los tests. Cada test crea sus propias colas
     * sobre la sesión.
     */
    @BeforeAll
    void prepararEntornoJms() throws Exception {
        broker = new BrokerEmbebido();
        conexion = broker.nuevaConexionIniciada();
        sesion = conexion.createSession(false, Session.AUTO_ACKNOWLEDGE);
    }

    @AfterAll
    void cerrarEntornoJms() throws Exception {
        sesion.close();
        conexion.close();
        broker.close();
    }

    // -----------------------------------------------------------------
    // Comprobaciones del nombrado de colas
    // -----------------------------------------------------------------

    /**
     * Verifica que todos los nombres de cola incorporan el prefijo
     * del grupo. Es la regla que permite a varios equipos compartir
     * el broker del servidor de la asignatura sin que los mensajes
     * de uno acaben en las colas de otro.
     */
    @Test
    @DisplayName("Todas las colas llevan el prefijo NOMBRE_GRUPO")
    void todasLasColas_llevanPrefijoDelGrupo() {
        String prefijo = Constantes.prefijoGrupo();
        List<String> colas = List.of(
                Constantes.colaPeticionesAlta(),
                Constantes.colaPeticionesNormal(),
                Constantes.colaPeticionesBaja(),
                Constantes.colaRecursoDisco(),
                Constantes.colaRecursoImpresora(),
                Constantes.colaRecursoRed(),
                Constantes.colaRespuestasServidor(),
                Constantes.colaRespuestasCliente(0),
                Constantes.colaRespuestasCliente(7));

        for (String c : colas) {
            assertNotNull(c);
            assertTrue(c.startsWith(prefijo),
                    "La cola " + c + " no empieza por " + prefijo);
        }
    }

    /**
     * Verifica que dos clientes distintos generan nombres de cola
     * privados distintos. El alumno usará este método para crear el
     * buzón individual de cada cliente.
     */
    @Test
    @DisplayName("Cada cliente tiene su propio buzón privado de respuestas")
    void colaRespuestasCliente_dependeDelIdentificador() {
        assertEquals(Constantes.colaRespuestasCliente(0)
                        .replaceFirst("0$", "1"),
                Constantes.colaRespuestasCliente(1));
    }

    // -----------------------------------------------------------------
    // Escenario tipo: cada destino transporta su mensaje natural
    // -----------------------------------------------------------------

    /**
     * Escenario tipo: por cada uno de los tres buzones de prioridad
     * se publica una {@link Peticion} ordinaria con la prioridad
     * correspondiente y se recupera intacta. Es el flujo que cada
     * cliente realiza al enviar peticiones al ServidorES.
     */
    @Test
    @DisplayName("Las tres colas de prioridad transportan peticiones ordinarias")
    void colasDePrioridad_transportanPeticiones() throws JMSException {
        for (Prioridad p : Prioridad.values()) {
            String nombreCola = switch (p) {
                case ALTA -> Constantes.colaPeticionesAlta();
                case NORMAL -> Constantes.colaPeticionesNormal();
                case BAJA -> Constantes.colaPeticionesBaja();
            };
            Peticion enviada = peticionEjemplo(p, Recurso.DISCO,
                    Operacion.LECTURA, 100 + p.ordinal());
            Peticion recibida = enviarYRecibirPeticion(nombreCola, enviada);
            assertEquals(p, recibida.prioridad());
            assertEquals(enviada, recibida);
        }
    }

    /**
     * Escenario tipo: por cada cola de recurso se publica la
     * petición ordinaria adecuada al gestor correspondiente. Es el
     * flujo que el ServidorES realiza al enrutar las peticiones a
     * los gestores.
     */
    @Test
    @DisplayName("Las tres colas de recurso transportan peticiones enrutadas")
    void colasDeRecurso_transportanPeticiones() throws JMSException {
        Peticion alDisco = peticionEjemplo(Prioridad.NORMAL, Recurso.DISCO,
                Operacion.ESCRITURA, 1);
        Peticion aImpresora = peticionEjemplo(Prioridad.NORMAL, Recurso.IMPRESORA,
                Operacion.IMPRESION, 2);
        Peticion aRed = peticionEjemplo(Prioridad.NORMAL, Recurso.RED,
                Operacion.OPERACION_RED, 3);

        assertEquals(alDisco,
                enviarYRecibirPeticion(Constantes.colaRecursoDisco(), alDisco));
        assertEquals(aImpresora,
                enviarYRecibirPeticion(Constantes.colaRecursoImpresora(), aImpresora));
        assertEquals(aRed,
                enviarYRecibirPeticion(Constantes.colaRecursoRed(), aRed));
    }

    /**
     * Escenario tipo: el buzón compartido de respuestas transporta
     * objetos {@link Respuesta} provenientes de cualquiera de los
     * tres gestores. Es el flujo que el ServidorES observa para
     * recoger las respuestas que reenviará a los clientes.
     */
    @Test
    @DisplayName("La cola de respuestas servidor transporta respuestas de los tres gestores")
    void colaRespuestasServidor_transportaRespuestasDeLosGestores() throws JMSException {
        String cola = Constantes.colaRespuestasServidor();
        for (Recurso r : Recurso.values()) {
            Respuesta enviada = respuestaEjemplo(r, Prioridad.ALTA,
                    Duration.ofMillis(800), false);
            Respuesta recibida = enviarYRecibirRespuesta(cola, enviada);
            assertEquals(r, recibida.recurso());
            assertEquals(enviada, recibida);
        }
    }

    /**
     * Escenario tipo: cada cliente lee su propio buzón privado de
     * respuestas. Probamos con dos identificadores distintos para
     * comprobar que las respuestas no se mezclan entre buzones.
     */
    @Test
    @DisplayName("Cada cliente recibe sólo las respuestas de su propio buzón")
    void colasRespuestasCliente_aislanRespuestasPorIdentificador() throws JMSException {
        Respuesta paraCliente0 = respuestaEjemplo(Recurso.RED, Prioridad.BAJA,
                Duration.ofSeconds(3), false);
        Respuesta paraCliente1 = respuestaEjemplo(Recurso.IMPRESORA, Prioridad.ALTA,
                Duration.ofSeconds(1), true);

        // Publicamos en buzones de cliente distintos
        publicar(Constantes.colaRespuestasCliente(0), paraCliente0);
        publicar(Constantes.colaRespuestasCliente(1), paraCliente1);

        // Cada cliente sólo ve la suya
        Respuesta r0 = recibir(Constantes.colaRespuestasCliente(0));
        Respuesta r1 = recibir(Constantes.colaRespuestasCliente(1));
        assertEquals(paraCliente0, r0);
        assertEquals(paraCliente1, r1);
    }

    // -----------------------------------------------------------------
    // Escenarios límite
    // -----------------------------------------------------------------

    /**
     * Escenario límite: una píldora envenenada de tipo
     * {@link TipoMensaje#TERMINACION} debe poder enviarse a
     * <strong>cualquier</strong> cola del sistema, ya que los
     * orquestadores las usan para disparar la terminación de
     * servidor y gestores.
     */
    @Test
    @DisplayName("Límite: la píldora envenenada de Peticion atraviesa todas las colas de petición")
    void pildoraPeticion_atraviesaTodasLasColasDePeticion() throws JMSException {
        List<String> colas = new ArrayList<>(List.of(
                Constantes.colaPeticionesAlta(),
                Constantes.colaPeticionesNormal(),
                Constantes.colaPeticionesBaja(),
                Constantes.colaRecursoDisco(),
                Constantes.colaRecursoImpresora(),
                Constantes.colaRecursoRed()));

        for (String cola : colas) {
            Peticion recibida = enviarYRecibirPeticion(cola, Peticion.terminacion());
            assertEquals(TipoMensaje.TERMINACION, recibida.tipo());
        }
    }

    /**
     * Escenario límite: la píldora envenenada de
     * {@link Respuesta#terminacion()} viaja por la cola compartida
     * de respuestas servidor. Es el patrón que utiliza el
     * orquestador del servidor para liberar al ServidorES de la
     * rama de respuestas en su {@code select}.
     */
    @Test
    @DisplayName("Límite: la píldora envenenada de Respuesta atraviesa la cola de respuestas servidor")
    void pildoraRespuesta_atraviesaColaRespuestasServidor() throws JMSException {
        Respuesta recibida = enviarYRecibirRespuesta(
                Constantes.colaRespuestasServidor(), Respuesta.terminacion());
        assertEquals(TipoMensaje.TERMINACION, recibida.tipo());
    }

    /**
     * Escenario límite: ráfaga de peticiones consecutivas. El orden
     * de entrega FIFO debe respetarse para que la corrección de la
     * política anti-inanición y de la detección de vencimientos
     * sea reproducible.
     */
    @Test
    @DisplayName("Límite: ráfaga de 50 peticiones se entrega en orden FIFO")
    void rafaga_cincuentaPeticiones_seEntreganEnOrdenFifo() throws JMSException {
        String cola = Constantes.colaPeticionesNormal();
        Queue destino = sesion.createQueue(cola);
        try (MessageProducer p = sesion.createProducer(destino);
             MessageConsumer c = sesion.createConsumer(destino)) {

            for (int i = 0; i < 50; i++) {
                Peticion peticion = peticionEjemplo(Prioridad.NORMAL,
                        Recurso.DISCO, Operacion.LECTURA, i);
                p.send(Serializacion.aTextMessage(sesion, peticion));
            }
            for (int i = 0; i < 50; i++) {
                Peticion recibida = Serializacion.aPeticion(c.receive(2_000L));
                assertEquals(i, recibida.idPeticion());
            }
        }
    }

    // -----------------------------------------------------------------
    // Escenario incorrecto
    // -----------------------------------------------------------------

    /**
     * Escenario incorrecto: deserializar como {@link Respuesta} un
     * mensaje que en realidad contiene una {@link Peticion}. La
     * forma JSON es distinta y la utilidad debe rechazarla con
     * {@link IllegalArgumentException}, evitando que el alumno
     * mezcle cruces entre tipos de mensaje.
     */
    @Test
    @DisplayName("Incorrecto: deserializar Peticion como Respuesta lanza IllegalArgumentException")
    void aRespuesta_recibiendoPeticion_lanzaIllegalArgumentException() throws JMSException {
        Queue cola = sesion.createQueue("test.cruce-tipos");
        try (MessageProducer p = sesion.createProducer(cola);
             MessageConsumer c = sesion.createConsumer(cola)) {

            Peticion peticion = peticionEjemplo(Prioridad.ALTA,
                    Recurso.RED, Operacion.OPERACION_RED, 1);
            p.send(Serializacion.aTextMessage(sesion, peticion));

            javax.jms.Message msg = c.receive(2_000L);
            org.junit.jupiter.api.Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> Serializacion.aRespuesta(msg));
        }
    }

    // -----------------------------------------------------------------
    // Auxiliares
    // -----------------------------------------------------------------

    /**
     * Construye una petición ordinaria con valores razonables a
     * partir de los parámetros indicados; sólo los campos
     * realmente significativos para el test son variables.
     */
    private Peticion peticionEjemplo(Prioridad prioridad, Recurso recurso,
                                     Operacion operacion, int id) {
        return new Peticion(
                TipoMensaje.NORMAL,
                id, 0,
                recurso, operacion, prioridad,
                4,
                Instant.parse("2026-05-05T10:30:00Z"));
    }

    /** Construye una respuesta ordinaria con valores razonables. */
    private Respuesta respuestaEjemplo(Recurso recurso, Prioridad prioridad,
                                       Duration tiempoServicio, boolean vencida) {
        return new Respuesta(
                TipoMensaje.NORMAL,
                1, 0,
                recurso, prioridad,
                Instant.parse("2026-05-05T10:30:00Z"),
                tiempoServicio,
                vencida);
    }

    /** Envía una petición a la cola indicada y la recupera. */
    private Peticion enviarYRecibirPeticion(String nombreCola, Peticion peticion)
            throws JMSException {
        Queue destino = sesion.createQueue(nombreCola);
        try (MessageProducer p = sesion.createProducer(destino);
             MessageConsumer c = sesion.createConsumer(destino)) {
            p.send(Serializacion.aTextMessage(sesion, peticion));
            return Serializacion.aPeticion(c.receive(2_000L));
        }
    }

    /** Envía una respuesta a la cola indicada y la recupera. */
    private Respuesta enviarYRecibirRespuesta(String nombreCola, Respuesta respuesta)
            throws JMSException {
        Queue destino = sesion.createQueue(nombreCola);
        try (MessageProducer p = sesion.createProducer(destino);
             MessageConsumer c = sesion.createConsumer(destino)) {
            p.send(Serializacion.aTextMessage(sesion, respuesta));
            return Serializacion.aRespuesta(c.receive(2_000L));
        }
    }

    /** Publica una respuesta en la cola indicada (sin recibir). */
    private void publicar(String nombreCola, Respuesta respuesta) throws JMSException {
        Queue destino = sesion.createQueue(nombreCola);
        try (MessageProducer p = sesion.createProducer(destino)) {
            p.send(Serializacion.aTextMessage(sesion, respuesta));
        }
    }

    /** Recibe una respuesta de la cola indicada. */
    private Respuesta recibir(String nombreCola) throws JMSException {
        Queue destino = sesion.createQueue(nombreCola);
        try (MessageConsumer c = sesion.createConsumer(destino)) {
            return Serializacion.aRespuesta(c.receive(2_000L));
        }
    }
}
