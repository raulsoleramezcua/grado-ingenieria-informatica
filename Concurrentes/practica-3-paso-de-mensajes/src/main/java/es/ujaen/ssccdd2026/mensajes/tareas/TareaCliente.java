package es.ujaen.ssccdd2026.mensajes.tareas;

import es.ujaen.ssccdd2026.mensajes.Constantes;
import es.ujaen.ssccdd2026.mensajes.datos.Peticion;
import es.ujaen.ssccdd2026.mensajes.datos.Respuesta;
import es.ujaen.ssccdd2026.mensajes.utils.Serializacion;
import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.Connection;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageConsumer;
import javax.jms.MessageProducer;
import javax.jms.Queue;
import javax.jms.Session;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Implementación del proceso ProcesoUsuario (Cliente).
 * Genera peticiones, las envía a su buzón de prioridad, espera en
 * su buzón privado y respeta el tiempo de espera entre ciclos.
 */
class TareaCliente implements Cliente {

    private final int id;
    private final String urlBroker;
    private final double factorTiempo;
    private final int peticionesObjetivo;

    private boolean haEjecutado = false;
    private int enviadas = 0;
    private int recibidas = 0;
    private int vencidas = 0;

    // Se exige el uso de CopyOnWriteArrayList para que los tests lean sin bloqueos
    private final List<String> eventos = new CopyOnWriteArrayList<>();

    /**
     * Constructor para escenarios deterministas (cantidad fija de peticiones).
     */
    TareaCliente(int id, String urlBroker, double factorTiempo, int peticionesObjetivo) {
        if (id < 0) throw new IllegalArgumentException("id debe ser >= 0");
        if (urlBroker == null || urlBroker.isBlank()) throw new IllegalArgumentException("urlBroker no puede ser nula ni vacía");
        if (factorTiempo <= 0) throw new IllegalArgumentException("factorTiempo debe ser > 0");
        if (peticionesObjetivo <= 0) throw new IllegalArgumentException("numPeticiones debe ser > 0");
        this.id = id;
        this.urlBroker = urlBroker;
        this.factorTiempo = factorTiempo;
        this.peticionesObjetivo = peticionesObjetivo;
    }

    /**
     * Constructor para escenarios aleatorios (uso general).
     */
    TareaCliente(int id, String urlBroker, double factorTiempo) {
        this(id, urlBroker, factorTiempo,
                Constantes.aleatorioEntre(Constantes.MIN_PETICIONES_CLIENTE, Constantes.MAX_PETICIONES_CLIENTE));
    }

    @Override
    public boolean haEjecutado() { return haEjecutado; }

    @Override
    public int getId() { return id; }

    @Override
    public int getPeticionesObjetivo() { return peticionesObjetivo; }

    @Override
    public int getPeticionesEnviadas() { return enviadas; }

    @Override
    public int getRespuestasRecibidas() { return recibidas; }

    @Override
    public int getRespuestasVencidas() { return vencidas; }

    @Override
    public List<String> getEventos() { return eventos; }

    @Override
    public void run() {
        haEjecutado = true;
        eventos.add(Constantes.EventoCliente.INICIO.registrar(id, peticionesObjetivo));

        try {
            iniciarRecursosJms();
        } catch (JMSException e) {
            // El enunciado pide evitar terminar anómalamente o colgar el sistema,
            // el registro en eventos es la forma silenciosa y segura de fallar
            eventos.add(Constantes.EventoCliente.MENSAJE_INVALIDO.registrar(id, "error_conexion_jms"));
        } finally {
            eventos.add(Constantes.EventoCliente.FIN.registrar(id, enviadas, recibidas, vencidas));
        }
    }

    /**
     * Apertura de conexión y sesión JMS encapsulada con try-with-resources.
     */
    private void iniciarRecursosJms() throws JMSException {
        ActiveMQConnectionFactory fabrica = new ActiveMQConnectionFactory(urlBroker);
        try (Connection conexion = fabrica.createConnection()) {
            conexion.start();
            try (Session sesion = conexion.createSession(false, Session.AUTO_ACKNOWLEDGE)) {
                bucleProcesado(sesion);
            }
        }
    }

    /**
     * Bucle principal de la vida del cliente.
     */
    private void bucleProcesado(Session sesion) throws JMSException {
        String nombreColaPrivada = Constantes.colaRespuestasCliente(id);
        Queue colaRespuestas = sesion.createQueue(nombreColaPrivada);

        try (MessageConsumer consumidor = sesion.createConsumer(colaRespuestas);
             MessageProducer productor = sesion.createProducer(null)) { // Productor genérico para usar varias colas

            for (int i = 0; i < peticionesObjetivo; i++) {
                Peticion peticion = generarPeticion(i);

                publicarPeticion(sesion, productor, peticion);
                recibirRespuesta(consumidor, peticion);

                esperarEntrePeticiones();
            }
        }
    }

    /**
     * Crea la estructura de la petición inyectando todos los parámetros.
     */
    private Peticion generarPeticion(int indiceLocal) {
        // Garantizamos unicidad global multiplicando por MAX_PETICIONES_CLIENTE
        int idPeticion = this.id * Constantes.MAX_PETICIONES_CLIENTE + indiceLocal;
        Constantes.Recurso recurso = elegirRecurso();
        Constantes.Operacion operacion = elegirOperacion(recurso);
        Constantes.Prioridad prioridad = elegirPrioridad();
        int tamBloques = Constantes.aleatorioEntre(Constantes.MIN_BLOQUES, Constantes.MAX_BLOQUES);

        return new Peticion(
                Constantes.TipoMensaje.NORMAL,
                idPeticion,
                this.id,
                recurso,
                operacion,
                prioridad,
                tamBloques,
                Instant.now()
        );
    }

    private void publicarPeticion(Session sesion, MessageProducer productor, Peticion peticion) throws JMSException {
        Queue destino = sesion.createQueue(peticion.prioridad().getBuzon());
        productor.send(destino, Serializacion.aTextMessage(sesion, peticion));
        enviadas++;

        eventos.add(Constantes.EventoCliente.PETICION_ENVIADA.registrar(
                id, peticion.idPeticion(), peticion.recurso(),
                peticion.operacion(), peticion.prioridad(), peticion.tamBloques()
        ));
    }

    /**
     * Escucha el buzón privado de forma bloqueante descartando mensajes erróneos
     * hasta encontrar la respuesta legítima a la petición enviada.
     */
    private void recibirRespuesta(MessageConsumer consumidor, Peticion peticionEnviada) throws JMSException {
        boolean respuestaValidaRecibida = false;

        while (!respuestaValidaRecibida) {
            Message msg = consumidor.receive();
            if (msg == null) continue;

            try {
                Respuesta resp = Serializacion.aRespuesta(msg);

                if (esRespuestaEspuria(resp, peticionEnviada)) {
                    continue;
                }

                // Es la respuesta que esperábamos
                respuestaValidaRecibida = true;
                recibidas++;
                if (resp.vencida()) {
                    vencidas++;
                }

                long tiempoTotalMs = Duration.between(resp.instanteEnvio(), Instant.now()).toMillis();

                eventos.add(Constantes.EventoCliente.RESPUESTA_RECIBIDA.registrar(
                        id, resp.idPeticion(), resp.recurso(), resp.vencida(), tiempoTotalMs
                ));

            } catch (IllegalArgumentException e) {
                // Serializacion lanza IllegalArgumentException con JSONs malos o BytesMessage
                eventos.add(Constantes.EventoCliente.MENSAJE_INVALIDO.registrar(id, "mensaje_malformado"));
            }
        }
    }

    /**
     * Comprueba si la respuesta interceptada pertenece a otra petición y registra el evento.
     */
    private boolean esRespuestaEspuria(Respuesta resp, Peticion peticionEnviada) {
        if (resp.idPeticion() != peticionEnviada.idPeticion()) {
            String motivo = (resp.idPeticion() < peticionEnviada.idPeticion()) ? "duplicado" : "id_desconocido";
            eventos.add(Constantes.EventoCliente.RESPUESTA_DESCARTADA.registrar(id, resp.idPeticion(), motivo));
            return true;
        }
        if (resp.recurso() != peticionEnviada.recurso()) {
            eventos.add(Constantes.EventoCliente.RESPUESTA_DESCARTADA.registrar(id, resp.idPeticion(), "recurso_no_coincidente"));
            return true;
        }
        return false;
    }

    private void esperarEntrePeticiones() {
        int esperaSeg = Constantes.aleatorioEntre(Constantes.ESPERA_MIN_CLIENTE_SEG, Constantes.ESPERA_MAX_CLIENTE_SEG);
        long esperaMs = (long) (esperaSeg * 1000 * factorTiempo);
        try {
            Thread.sleep(esperaMs);
        } catch (InterruptedException e) {
            // Regla de estilo estricta: restaurar estado de interrupción
            Thread.currentThread().interrupt();
        }
    }

    // --- Métodos de elección aleatoria ---

    private Constantes.Recurso elegirRecurso() {
        int r = Constantes.aleatorioEntre(1, 3);
        if (r == 1) return Constantes.Recurso.DISCO;
        if (r == 2) return Constantes.Recurso.IMPRESORA;
        return Constantes.Recurso.RED;
    }

    private Constantes.Operacion elegirOperacion(Constantes.Recurso recurso) {
        if (recurso == Constantes.Recurso.DISCO) {
            return Constantes.aleatorioEntre(1, 2) == 1 ? Constantes.Operacion.LECTURA : Constantes.Operacion.ESCRITURA;
        } else if (recurso == Constantes.Recurso.IMPRESORA) {
            return Constantes.Operacion.IMPRESION;
        }
        return Constantes.Operacion.OPERACION_RED;
    }

    private Constantes.Prioridad elegirPrioridad() {
        int p = Constantes.aleatorioEntre(1, 3);
        if (p == 1) return Constantes.Prioridad.ALTA;
        if (p == 2) return Constantes.Prioridad.NORMAL;
        return Constantes.Prioridad.BAJA;
    }
}