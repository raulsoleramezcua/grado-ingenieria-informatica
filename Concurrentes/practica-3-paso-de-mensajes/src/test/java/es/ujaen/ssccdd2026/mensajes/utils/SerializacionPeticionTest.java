package es.ujaen.ssccdd2026.mensajes.utils;

import es.ujaen.ssccdd2026.mensajes.Constantes.Operacion;
import es.ujaen.ssccdd2026.mensajes.Constantes.Prioridad;
import es.ujaen.ssccdd2026.mensajes.Constantes.Recurso;
import es.ujaen.ssccdd2026.mensajes.Constantes.TipoMensaje;
import es.ujaen.ssccdd2026.mensajes.datos.Peticion;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import javax.jms.BytesMessage;
import javax.jms.Connection;
import javax.jms.JMSException;
import javax.jms.MessageConsumer;
import javax.jms.MessageProducer;
import javax.jms.Queue;
import javax.jms.Session;
import javax.jms.TextMessage;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests de la utilidad {@link Serializacion} centrados en el tipo de
 * mensaje {@link Peticion}.
 *
 * <h2>Qué se valida y por qué</h2>
 *
 * Los productores y consumidores que el alumno escriba dentro de las
 * clases {@code TareaCliente}, {@code TareaServidor} y
 * {@code TareaGestor*} usarán {@link Serializacion} para empaquetar
 * cada {@link Peticion} en un {@link TextMessage} JMS y para
 * recuperar la petición original en el receptor. Esta clase verifica
 * que ese ciclo completo funciona como contrato cerrado:
 *
 * <ul>
 *   <li><strong>Escenarios tipo</strong> — peticiones realistas que
 *       cubren las tres prioridades, los tres recursos y las cuatro
 *       operaciones. Es el caso de uso normal en la simulación.</li>
 *   <li><strong>Escenarios límite</strong> — peticiones con valores
 *       en los extremos del rango permitido (mínimos, máximos), la
 *       píldora envenenada de terminación y mensajes JSON ya
 *       construidos a mano (lo que recibirá el alumno cuando un
 *       test del profesor inyecte mensajes por la cola).</li>
 *   <li><strong>Escenarios incorrectos</strong> — entradas
 *       inválidas que la utilidad debe rechazar con
 *       {@link IllegalArgumentException} para que el alumno
 *       diagnostique el error rápidamente.</li>
 * </ul>
 *
 * <h2>Cómo se ejecutan</h2>
 *
 * El test arranca un broker ActiveMQ embebido en memoria
 * ({@link BrokerEmbebido}) y abre una única conexión y sesión JMS,
 * compartidas por todos los métodos. La cola es exclusiva del test;
 * no colisiona con la práctica del alumno ni con otros tests
 * porque vive en un broker {@code vm://} aislado.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SerializacionPeticionTest {

    /** Cola de prueba; el nombre no importa, sólo es un destino JMS. */
    private static final String COLA = "test.serializacion.peticion";

    private BrokerEmbebido broker;
    private Connection conexion;
    private Session sesion;
    private Queue cola;
    private MessageProducer productor;
    private MessageConsumer consumidor;

    /**
     * Prepara una sola vez el entorno JMS para todo el conjunto de
     * tests: arranca el broker, crea conexión y sesión y abre el
     * productor y consumidor sobre la cola de prueba. El alumno
     * puede inspirarse en este patrón cuando escriba sus propios
     * tests de integración.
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

    /**
     * Cierra todos los recursos JMS al terminar la clase. Es
     * importante hacerlo en orden inverso al de creación —productor,
     * consumidor, sesión, conexión, broker— para evitar mensajes de
     * advertencia del cliente ActiveMQ.
     */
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
     * Escenario tipo: enviar una petición ordinaria por la cola y
     * recuperarla intacta en el receptor.
     *
     * Verifica que cada uno de los ocho campos de {@link Peticion}
     * sobrevive al ciclo serialización → JMS → deserialización. Es
     * la garantía mínima que el alumno necesita para que sus
     * comunicaciones cliente↔servidor↔gestor funcionen.
     */
    @Test
    @DisplayName("Ida y vuelta de una petición ordinaria por una cola JMS")
    void peticionOrdinaria_idaYVuelta_preservaTodosLosCampos() throws JMSException {
        Peticion enviada = new Peticion(
                TipoMensaje.NORMAL,
                42, 7,
                Recurso.DISCO, Operacion.LECTURA, Prioridad.ALTA,
                4, Instant.parse("2026-05-05T10:30:00Z"));

        productor.send(Serializacion.aTextMessage(sesion, enviada));
        Peticion recibida = Serializacion.aPeticion(consumidor.receive(2_000L));

        assertEquals(enviada, recibida);
    }

    /**
     * Escenario paramétrico que cubre las tres prioridades. Útil
     * para detectar regresiones al añadir un valor nuevo al
     * enumerado {@link Prioridad}: si se rompe alguna combinación,
     * sólo falla el test correspondiente.
     */
    @ParameterizedTest(name = "Prioridad {0}: ida y vuelta correcta")
    @EnumSource(Prioridad.class)
    void peticionOrdinaria_paraCadaPrioridad_idaYVueltaCorrecta(Prioridad prioridad)
            throws JMSException {
        Peticion enviada = new Peticion(
                TipoMensaje.NORMAL,
                1, 0,
                Recurso.IMPRESORA, Operacion.IMPRESION, prioridad,
                3, Instant.parse("2026-01-01T00:00:00Z"));

        productor.send(Serializacion.aTextMessage(sesion, enviada));
        Peticion recibida = Serializacion.aPeticion(consumidor.receive(2_000L));

        assertEquals(prioridad, recibida.prioridad());
        assertEquals(enviada, recibida);
    }

    /**
     * Escenario paramétrico que cubre las cuatro operaciones del
     * sistema, con su recurso natural asociado. Refleja lo que
     * realmente envía un cliente durante la simulación.
     */
    @ParameterizedTest(name = "Operación {0}: ida y vuelta correcta")
    @EnumSource(Operacion.class)
    void peticionOrdinaria_paraCadaOperacion_idaYVueltaCorrecta(Operacion operacion)
            throws JMSException {
        Recurso recurso = switch (operacion) {
            case LECTURA, ESCRITURA -> Recurso.DISCO;
            case IMPRESION -> Recurso.IMPRESORA;
            case OPERACION_RED -> Recurso.RED;
        };
        Peticion enviada = new Peticion(
                TipoMensaje.NORMAL,
                100, 2,
                recurso, operacion, Prioridad.NORMAL,
                5, Instant.parse("2026-03-15T12:00:00Z"));

        productor.send(Serializacion.aTextMessage(sesion, enviada));
        Peticion recibida = Serializacion.aPeticion(consumidor.receive(2_000L));

        assertEquals(operacion, recibida.operacion());
        assertEquals(recurso, recibida.recurso());
    }

    // -----------------------------------------------------------------
    // Escenarios límite
    // -----------------------------------------------------------------

    /**
     * Escenario límite: el campo {@code instanteEnvio} se guarda con
     * precisión de nanosegundos. Jackson lo serializa como ISO-8601
     * extendido y el receptor debe recuperarlo idéntico.
     *
     * Es relevante para la detección de peticiones vencidas: si el
     * instante de envío se redondeara, los cálculos de tiempo total
     * serían inexactos en escenarios acelerados (factor de tiempo
     * pequeño).
     */
    @Test
    @DisplayName("Límite: instanteEnvio con precisión de nanosegundos")
    void peticionOrdinaria_instanteConNanos_seConserva() throws JMSException {
        Instant conNanos = Instant.parse("2026-05-05T10:30:00Z")
                .plus(123_456_789L, ChronoUnit.NANOS);
        Peticion enviada = new Peticion(
                TipoMensaje.NORMAL,
                1, 0,
                Recurso.RED, Operacion.OPERACION_RED, Prioridad.BAJA,
                1, conNanos);

        productor.send(Serializacion.aTextMessage(sesion, enviada));
        Peticion recibida = Serializacion.aPeticion(consumidor.receive(2_000L));

        assertEquals(conNanos, recibida.instanteEnvio());
    }

    /**
     * Escenario límite: la píldora envenenada
     * ({@link Peticion#terminacion()}) se serializa y se recupera
     * correctamente, manteniendo {@code tipo == TERMINACION}.
     *
     * Esta píldora es la que envían los orquestadores para iniciar
     * la terminación ordenada de servidor y gestores; un fallo aquí
     * deja al sistema sin señal de cierre.
     */
    @Test
    @DisplayName("Límite: la píldora envenenada se transmite con tipo TERMINACION")
    void peticionTerminacion_idaYVuelta_mantieneTipoTerminacion() throws JMSException {
        Peticion pildora = Peticion.terminacion();

        productor.send(Serializacion.aTextMessage(sesion, pildora));
        Peticion recibida = Serializacion.aPeticion(consumidor.receive(2_000L));

        assertEquals(TipoMensaje.TERMINACION, recibida.tipo());
    }

    /**
     * Escenario límite: deserializar directamente desde una cadena
     * JSON ya construida, sin pasar por JMS. Es lo que harán los
     * tests del profesor cuando inyecten mensajes simulando un
     * cliente sintético; el formato debe ser estable.
     */
    @Test
    @DisplayName("Límite: deserialización desde JSON literal")
    void peticionOrdinaria_desdeJsonLiteral_seDeserializaCorrectamente() {
        String json = """
                {
                  "tipo": "NORMAL",
                  "idPeticion": 99,
                  "idCliente": 3,
                  "recurso": "RED",
                  "operacion": "OPERACION_RED",
                  "prioridad": "NORMAL",
                  "tamBloques": 2,
                  "instanteEnvio": "2026-04-01T08:15:30Z"
                }
                """;

        Peticion p = Serializacion.aPeticion(json);

        assertEquals(99, p.idPeticion());
        assertEquals(3, p.idCliente());
        assertEquals(Recurso.RED, p.recurso());
        assertEquals(Operacion.OPERACION_RED, p.operacion());
        assertEquals(Prioridad.NORMAL, p.prioridad());
        assertEquals(2, p.tamBloques());
    }

    /**
     * Escenario límite: la cadena JSON producida por
     * {@link Serializacion#aJson(Object)} no contiene saltos de
     * línea ni caracteres extraños. Sirve como referencia visual
     * para el alumno cuando inspeccione mensajes en la consola web
     * del broker.
     */
    @Test
    @DisplayName("Límite: aJson produce una cadena JSON compacta y no nula")
    void peticionOrdinaria_aJson_devuelveCadenaCompacta() {
        Peticion p = new Peticion(
                TipoMensaje.NORMAL,
                1, 1,
                Recurso.DISCO, Operacion.ESCRITURA, Prioridad.ALTA,
                8, Instant.EPOCH);

        String json = Serializacion.aJson(p);

        assertNotNull(json);
        // Una cadena JSON compacta no contiene saltos de línea.
        assertEquals(json.replace("\n", ""), json);
    }

    /**
     * Escenario límite: si no hay mensajes en la cola y el receptor
     * usa {@code receiveNoWait()}, JMS devuelve {@code null}. Este
     * test no comprueba la utilidad pero documenta el contrato y
     * sirve al alumno como recordatorio: nunca llamar a
     * {@link Serializacion#aPeticion} con un mensaje {@code null}.
     */
    @Test
    @DisplayName("Límite: receiveNoWait sobre cola vacía devuelve null")
    void colaVacia_receiveNoWait_devuelveNull() throws JMSException {
        // Aseguramos que no quedan mensajes residuales del test anterior.
        while (consumidor.receiveNoWait() != null) {
            /* drenar */
        }
        assertNull(consumidor.receiveNoWait());
    }

    // -----------------------------------------------------------------
    // Escenarios incorrectos
    // -----------------------------------------------------------------

    /**
     * Escenario incorrecto: deserializar una cadena que no es JSON
     * válido. La utilidad lanza {@link IllegalArgumentException}
     * con el JSON ofensivo en el mensaje, lo que ayuda al alumno
     * a diagnosticar mensajes corruptos en la cola.
     */
    @Test
    @DisplayName("Incorrecto: JSON malformado lanza IllegalArgumentException")
    void aPeticion_jsonMalformado_lanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> Serializacion.aPeticion("{ esto no es json }"));
    }

    /**
     * Escenario incorrecto: el JSON contiene un valor de enumerado
     * que no existe en {@link Recurso}. Jackson rechaza la
     * conversión y la utilidad lo traduce a
     * {@link IllegalArgumentException}.
     */
    @Test
    @DisplayName("Incorrecto: enumerado desconocido lanza IllegalArgumentException")
    void aPeticion_enumeradoDesconocido_lanzaIllegalArgumentException() {
        String json = """
                {
                  "tipo": "NORMAL",
                  "idPeticion": 1,
                  "idCliente": 0,
                  "recurso": "DISCO_RAPIDO",
                  "operacion": "LECTURA",
                  "prioridad": "ALTA",
                  "tamBloques": 1,
                  "instanteEnvio": "2026-04-01T08:15:30Z"
                }
                """;

        assertThrows(IllegalArgumentException.class,
                () -> Serializacion.aPeticion(json));
    }

    /**
     * Escenario incorrecto: el receptor recibe un {@link BytesMessage}
     * en lugar del {@link TextMessage} esperado. La utilidad lanza
     * {@link IllegalArgumentException} con un mensaje descriptivo
     * que indica el tipo recibido.
     */
    @Test
    @DisplayName("Incorrecto: tipo de mensaje JMS no soportado lanza IllegalArgumentException")
    void aPeticion_bytesMessage_lanzaIllegalArgumentException() throws JMSException {
        BytesMessage bytes = sesion.createBytesMessage();
        bytes.writeUTF("contenido binario");
        productor.send(bytes);

        var recibido = consumidor.receive(2_000L);

        assertThrows(IllegalArgumentException.class,
                () -> Serializacion.aPeticion(recibido));
    }

    /**
     * Escenario incorrecto: la validación del record {@link Peticion}
     * impide construir una petición ordinaria con
     * {@code idPeticion} negativo. Refuerza la importancia de
     * generar identificadores estrictamente no negativos en
     * {@code TareaCliente}.
     *
     * Aunque este test ejercita la clase {@link Peticion} y no
     * directamente {@link Serializacion}, lo incluimos aquí para
     * que el alumno entienda que <em>nunca</em> debería intentar
     * serializar una petición que el constructor canónico ya
     * rechazaría.
     */
    @Test
    @DisplayName("Incorrecto: construir Peticion ordinaria con idPeticion negativo")
    void peticionOrdinaria_idNegativo_lanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Peticion(
                        TipoMensaje.NORMAL,
                        -1, 0,
                        Recurso.DISCO, Operacion.LECTURA, Prioridad.ALTA,
                        1, Instant.now()));
    }

    /**
     * Escenario tipo paralelo a {@code peticionOrdinaria_idaYVuelta_*}
     * pero con duraciones también incluidas: confirma que el flujo
     * Peticion → JMS → Peticion no altera el orden de los campos
     * cuando hay valores extremos para tamBloques.
     */
    @Test
    @DisplayName("Límite: tamBloques=0 y tamBloques=Integer.MAX_VALUE se conservan")
    void peticionOrdinaria_tamBloquesExtremos_seConservan() throws JMSException {
        Peticion cero = new Peticion(
                TipoMensaje.NORMAL,
                1, 0,
                Recurso.DISCO, Operacion.LECTURA, Prioridad.ALTA,
                0, Instant.parse("2026-01-01T00:00:00Z"));
        Peticion maximo = new Peticion(
                TipoMensaje.NORMAL,
                2, 0,
                Recurso.DISCO, Operacion.ESCRITURA, Prioridad.ALTA,
                Integer.MAX_VALUE, Instant.parse("2026-01-01T00:00:00Z"));

        productor.send(Serializacion.aTextMessage(sesion, cero));
        productor.send(Serializacion.aTextMessage(sesion, maximo));

        Peticion r1 = Serializacion.aPeticion(consumidor.receive(2_000L));
        Peticion r2 = Serializacion.aPeticion(consumidor.receive(2_000L));

        assertEquals(0, r1.tamBloques());
        assertEquals(Integer.MAX_VALUE, r2.tamBloques());
    }

    /**
     * Escenario incorrecto: el constructor canónico exige
     * {@code tamBloques >= 0}; un valor negativo no debería poder
     * llegar nunca a la cola. Comprueba que el record protege la
     * invariante antes de la serialización.
     */
    @Test
    @DisplayName("Incorrecto: tamBloques negativo lanza IllegalArgumentException")
    void peticionOrdinaria_tamBloquesNegativo_lanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> new Peticion(
                        TipoMensaje.NORMAL,
                        1, 0,
                        Recurso.DISCO, Operacion.LECTURA, Prioridad.ALTA,
                        -5, Instant.now()));
    }
}
