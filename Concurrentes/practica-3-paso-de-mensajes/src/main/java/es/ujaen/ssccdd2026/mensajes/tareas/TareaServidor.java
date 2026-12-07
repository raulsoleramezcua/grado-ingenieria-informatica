package es.ujaen.ssccdd2026.mensajes.tareas;

import es.ujaen.ssccdd2026.mensajes.Constantes;
import es.ujaen.ssccdd2026.mensajes.datos.Peticion;
import es.ujaen.ssccdd2026.mensajes.datos.Respuesta;
import es.ujaen.ssccdd2026.mensajes.utils.Serializacion;
import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.*;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

class TareaServidor implements Servidor {

    private final String urlBroker;
    private final double factorTiempo;

    private boolean haEjecutado = false;
    private int enrutadas = 0;
    private int reenviadas = 0;
    private int vencidas = 0;
    private final List<String> eventos = new CopyOnWriteArrayList<>();

    // --- Variables de la Política Anti-Inanición (Sección 2.2 del Análisis) ---
    private static final int MAX_ALTA = 3;
    private static final int MAX_NORMAL = 2;
    private int atendidasAlta = 0;
    private int atendidasNormal = 0;
    private boolean terminado = false;

    // --- Colas internas para simular el SELECT sin espera activa ---
    private final LinkedBlockingQueue<Message> colaRespuestas = new LinkedBlockingQueue<>();
    private final LinkedBlockingQueue<Message> colaAlta = new LinkedBlockingQueue<>();
    private final LinkedBlockingQueue<Message> colaNormal = new LinkedBlockingQueue<>();
    private final LinkedBlockingQueue<Message> colaBaja = new LinkedBlockingQueue<>();

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition hayMensajes = lock.newCondition();
    private final ExecutorService executor = Executors.newFixedThreadPool(4); // 4 escuchadores

    TareaServidor(String urlBroker, double factorTiempo) {
        if (urlBroker == null || urlBroker.isBlank()) throw new IllegalArgumentException("urlBroker no puede ser nula ni vacía");
        if (factorTiempo <= 0) throw new IllegalArgumentException("factorTiempo debe ser > 0");
        this.urlBroker = urlBroker;
        this.factorTiempo = factorTiempo;
    }

    @Override public boolean haEjecutado() { return haEjecutado; }
    @Override public int getPeticionesEnrutadas() { return enrutadas; }
    @Override public int getRespuestasReenviadas() { return reenviadas; }
    @Override public int getRespuestasVencidas() { return vencidas; }
    @Override public List<String> getEventos() { return eventos; }

    @Override
    public void run() {
        haEjecutado = true;
        eventos.add(Constantes.EventoServidor.INICIO.registrar());

        try {
            iniciarRecursosJms();
        } catch (JMSException e) {
            eventos.add(Constantes.EventoServidor.MENSAJE_INVALIDO.registrar("GLOBAL", "error_conexion_jms"));
        } finally {
            // El cierre de la conexión interrumpirá los receive() de los hilos internos
            executor.shutdownNow();
            eventos.add(Constantes.EventoServidor.FIN.registrar(enrutadas, reenviadas, vencidas));
        }
    }

    private void iniciarRecursosJms() throws JMSException {
        ActiveMQConnectionFactory fabrica = new ActiveMQConnectionFactory(urlBroker);
        try (Connection conexion = fabrica.createConnection()) {
            conexion.start();

            // Lanzamos los 4 hilos escuchadores (uno por buzón, cada uno con su sesión)
            lanzarEscuchador(conexion, Constantes.colaRespuestasServidor(), colaRespuestas);
            lanzarEscuchador(conexion, Constantes.colaPeticionesAlta(), colaAlta);
            lanzarEscuchador(conexion, Constantes.colaPeticionesNormal(), colaNormal);
            lanzarEscuchador(conexion, Constantes.colaPeticionesBaja(), colaBaja);

            // El hilo principal usa su propia sesión exclusiva para enviar (productor)
            try (Session sesionProductor = conexion.createSession(false, Session.AUTO_ACKNOWLEDGE);
                 MessageProducer productor = sesionProductor.createProducer(null)) {

                bucleSelect(sesionProductor, productor);
            }
        }
    }

    /**
     * Hilo independiente que hace receive() bloqueante sobre una cola JMS
     * y traslada los mensajes a la cola interna de Java.
     */
    private void lanzarEscuchador(Connection conexion, String nombreColaJms, LinkedBlockingQueue<Message> colaInterna) {
        executor.submit(() -> {
            try (Session sesion = conexion.createSession(false, Session.AUTO_ACKNOWLEDGE);
                 MessageConsumer consumidor = sesion.createConsumer(sesion.createQueue(nombreColaJms))) {

                while (!Thread.currentThread().isInterrupted()) {
                    Message msg = consumidor.receive(); // Se bloquea aquí sin gastar CPU
                    if (msg != null) {
                        lock.lock();
                        try {
                            colaInterna.put(msg);
                            hayMensajes.signal(); // Despierta al select principal
                        } finally {
                            lock.unlock();
                        }
                    }
                }
            } catch (JMSException | InterruptedException e) {
                Thread.currentThread().interrupt(); // Cierre natural al terminar
            }
        });
    }

    /**
     * Bucle principal que evalúa las guardas simulando el SELECT del modelo formal.
     *
     * El lock solo se retiene para SELECCIONAR el siguiente mensaje (operación O(1)
     * sobre colas internas). El envío JMS ocurre FUERA del lock, evitando que la
     * latencia de red al broker remoto serialice todas las operaciones y bloquee a
     * los hilos escuchadores.
     */
    private void bucleSelect(Session sesion, MessageProducer productor) {
        while (!terminado) {

            // --- Fase 1: seleccionar el siguiente mensaje bajo lock (sin I/O JMS) ---
            Message msgSeleccionado = null;
            Constantes.Prioridad prioridadSeleccionada = null;
            boolean esRespuesta = false;

            lock.lock();
            try {
                while (!algunaRamaHabilitada() && !terminado) {
                    hayMensajes.await();
                }
                if (terminado) return;

                if (!colaRespuestas.isEmpty()) {
                    msgSeleccionado = colaRespuestas.poll();
                    esRespuesta = true;
                } else if (!colaAlta.isEmpty() && guardaAlta()) {
                    msgSeleccionado = colaAlta.poll();
                    prioridadSeleccionada = Constantes.Prioridad.ALTA;
                } else if (!colaNormal.isEmpty() && guardaNormal()) {
                    msgSeleccionado = colaNormal.poll();
                    prioridadSeleccionada = Constantes.Prioridad.NORMAL;
                } else if (!colaBaja.isEmpty() && guardaBaja()) {
                    msgSeleccionado = colaBaja.poll();
                    prioridadSeleccionada = Constantes.Prioridad.BAJA;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                terminado = true;
            } finally {
                lock.unlock();
            }

            // --- Fase 2: procesar el mensaje FUERA del lock (I/O JMS sin contención) ---
            if (msgSeleccionado == null) continue;

            if (esRespuesta) {
                procesarRespuesta(sesion, productor, msgSeleccionado);
            } else {
                procesarPeticion(sesion, productor, msgSeleccionado, prioridadSeleccionada);
            }
        }
    }

    // --- Guardas de la Política Anti-Inanición ---

    private boolean algunaRamaHabilitada() {
        if (!colaRespuestas.isEmpty()) return true;
        if (!colaAlta.isEmpty() && guardaAlta()) return true;
        if (!colaNormal.isEmpty() && guardaNormal()) return true;
        if (!colaBaja.isEmpty() && guardaBaja()) return true;
        return false;
    }

    private boolean guardaAlta() {
        return atendidasAlta < MAX_ALTA || (colaNormal.isEmpty() && colaBaja.isEmpty());
    }

    private boolean guardaNormal() {
        return atendidasNormal < MAX_NORMAL || colaBaja.isEmpty();
    }

    private boolean guardaBaja() {
        return true; // Siempre habilitada como último recurso
    }

    // --- Procesamiento de Mensajes ---

    private void procesarPeticion(Session sesion, MessageProducer productor, Message msg, Constantes.Prioridad origen) {
        try {
            Peticion pet = Serializacion.aPeticion(msg);

            // Píldora envenenada
            if (pet.tipo() == Constantes.TipoMensaje.TERMINACION) {
                terminado = true;
                return;
            }

            // Descarte robusto para no crashear
            if (pet.recurso() == null || pet.idCliente() < 0) {
                eventos.add(Constantes.EventoServidor.PETICION_DESCARTADA.registrar(pet.idPeticion(), "campos_invalidos"));
                return;
            }

            // Enrutamos al buzón del gestor correspondiente
            Queue destino = sesion.createQueue(pet.recurso().getBuzon());
            productor.send(destino, Serializacion.aTextMessage(sesion, pet));
            enrutadas++;

            // Siempre registramos el enrutamiento; adicionalmente anotamos la promoción si aplica
            eventos.add(Constantes.EventoServidor.PETICION_ENRUTADA.registrar(
                    pet.idPeticion(), origen, pet.recurso(), pet.idCliente()));
            if ((origen == Constantes.Prioridad.NORMAL && !colaAlta.isEmpty()) ||
                    (origen == Constantes.Prioridad.BAJA && (!colaAlta.isEmpty() || !colaNormal.isEmpty()))) {
                eventos.add(Constantes.EventoServidor.PETICION_PROMOCIONADA.registrar(
                        pet.idPeticion(), origen, pet.recurso(), pet.idCliente()));
            }

            // Actualizamos la política anti-inanición
            if (origen == Constantes.Prioridad.ALTA) {
                atendidasAlta++;
            } else if (origen == Constantes.Prioridad.NORMAL) {
                atendidasAlta = 0;
                atendidasNormal++;
            } else if (origen == Constantes.Prioridad.BAJA) {
                atendidasAlta = 0;
                atendidasNormal = 0;
            }

        } catch (IllegalArgumentException e) {
            eventos.add(Constantes.EventoServidor.MENSAJE_INVALIDO.registrar(origen.getBuzon(), "mensaje_malformado"));
        } catch (JMSException e) {
            eventos.add(Constantes.EventoServidor.MENSAJE_INVALIDO.registrar(origen.getBuzon(), "error_jms"));
        }
    }

    private void procesarRespuesta(Session sesion, MessageProducer productor, Message msg) {
        try {
            Respuesta resp = Serializacion.aRespuesta(msg);

            // Píldora envenenada
            if (resp.tipo() == Constantes.TipoMensaje.TERMINACION) {
                terminado = true;
                return;
            }

            // Descarte
            if (resp.idPeticion() < 0 || resp.recurso() == null) {
                eventos.add(Constantes.EventoServidor.RESPUESTA_DESCARTADA.registrar(
                        resp.idPeticion(), "DESCONOCIDO", "campos_invalidos"));
                return;
            }

            // --- DETECCIÓN DE VENCIMIENTOS ---
            long tiempoTotalMs = Duration.between(resp.instanteEnvio(), Instant.now()).toMillis();
            long umbralEscaladoMs = (long) (resp.prioridad().getTiempoMax().toMillis() * factorTiempo);

            boolean estaVencida = tiempoTotalMs > umbralEscaladoMs;
            if (estaVencida) vencidas++;

            // Creamos una nueva respuesta sellada
            Respuesta respFinal = resp.conVencida(estaVencida);

            // Reenviamos al buzón privado del cliente
            Queue destino = sesion.createQueue(Constantes.colaRespuestasCliente(resp.idCliente()));
            productor.send(destino, Serializacion.aTextMessage(sesion, respFinal));
            reenviadas++;

            eventos.add(Constantes.EventoServidor.RESPUESTA_REENVIADA.registrar(
                    resp.idPeticion(), resp.idCliente(), resp.recurso(), estaVencida, tiempoTotalMs
            ));

        } catch (IllegalArgumentException e) {
            eventos.add(Constantes.EventoServidor.MENSAJE_INVALIDO.registrar(Constantes.colaRespuestasServidor(), "mensaje_malformado"));
        } catch (JMSException e) {
            eventos.add(Constantes.EventoServidor.MENSAJE_INVALIDO.registrar(Constantes.colaRespuestasServidor(), "error_jms"));
        }
    }
}