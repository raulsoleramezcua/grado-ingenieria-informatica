package es.ujaen.ssccdd2026.mensajes.tareas;

import es.ujaen.ssccdd2026.mensajes.Constantes;
import es.ujaen.ssccdd2026.mensajes.datos.Peticion;
import es.ujaen.ssccdd2026.mensajes.datos.Respuesta;
import es.ujaen.ssccdd2026.mensajes.utils.Serializacion;
import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.*;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

class TareaGestorRed implements GestorRed {
    private final String urlBroker;
    private final double factorTiempo;
    private final int kConexiones;

    private boolean haEjecutado = false;
    private final AtomicInteger procesadas = new AtomicInteger(0); // Thread-safe
    private final List<String> eventos = new CopyOnWriteArrayList<>();

    private final Semaphore aforo;
    private final ExecutorService executor;

    TareaGestorRed(String urlBroker, double factorTiempo, int kConexiones) {
        if (urlBroker == null || urlBroker.isBlank()) throw new IllegalArgumentException("urlBroker no puede ser nula ni vacía");
        if (factorTiempo <= 0) throw new IllegalArgumentException("factorTiempo debe ser > 0");
        if (kConexiones <= 0) throw new IllegalArgumentException("kConexiones debe ser > 0");
        this.urlBroker = urlBroker;
        this.factorTiempo = factorTiempo;
        this.kConexiones = kConexiones;
        this.aforo = new Semaphore(kConexiones);
        this.executor = Executors.newCachedThreadPool(); // Hilos dinámicos
    }

    TareaGestorRed(String urlBroker, double factorTiempo) {
        this(urlBroker, factorTiempo, Constantes.K_CONEXIONES);
    }

    @Override public boolean haEjecutado() { return haEjecutado; }
    @Override public int getKConexiones() { return kConexiones; }
    @Override public int getPeticionesProcesadas() { return procesadas.get(); }
    @Override public List<String> getEventos() { return eventos; }

    @Override
    public void run() {
        haEjecutado = true;
        eventos.add(Constantes.EventoGestor.INICIO.registrar(Constantes.Recurso.RED));

        try {
            iniciarRecursosJms();
        } catch (JMSException e) {
            eventos.add(Constantes.EventoGestor.MENSAJE_INVALIDO.registrar(Constantes.Recurso.RED, "error_jms"));
        } finally {
            // Cerramos limpiamente los hilos internos al finalizar la tarea
            executor.shutdown();
            try {
                executor.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            eventos.add(Constantes.EventoGestor.FIN.registrar(Constantes.Recurso.RED, procesadas.get()));
        }
    }

    private void iniciarRecursosJms() throws JMSException {
        ActiveMQConnectionFactory fabrica = new ActiveMQConnectionFactory(urlBroker);
        try (Connection conexion = fabrica.createConnection()) {
            conexion.start();
            // Sesión principal solo para escuchar mensajes
            try (Session sesionMain = conexion.createSession(false, Session.AUTO_ACKNOWLEDGE)) {
                bucleProcesado(conexion, sesionMain);
            }
        }
    }

    private void bucleProcesado(Connection conexion, Session sesionMain) throws JMSException {
        Queue colaRecurso = sesionMain.createQueue(Constantes.colaRecursoRed());

        try (MessageConsumer consumidor = sesionMain.createConsumer(colaRecurso)) {
            boolean terminado = false;
            while (!terminado) {
                Message msg = consumidor.receive();
                if (msg == null) continue;

                try {
                    Peticion pet = Serializacion.aPeticion(msg);

                    if (pet.tipo() == Constantes.TipoMensaje.TERMINACION) {
                        terminado = true;
                    } else {
                        if (pet.recurso() != Constantes.Recurso.RED || pet.operacion() != Constantes.Operacion.OPERACION_RED) {
                            eventos.add(Constantes.EventoGestor.PETICION_DESCARTADA.registrar(
                                    Constantes.Recurso.RED, pet.idPeticion(), "operacion_invalida"));
                            continue;
                        }
                        // Delegamos en un hilo interno para no bloquear la recepción de JMS
                        executor.submit(() -> procesarPeticion(conexion, pet));
                    }
                } catch (IllegalArgumentException e) {
                    eventos.add(Constantes.EventoGestor.MENSAJE_INVALIDO.registrar(Constantes.Recurso.RED, "mensaje_malformado"));
                }
            }
        }
    }

    private void procesarPeticion(Connection conexion, Peticion peticion) {
        try {
            aforo.acquire(); // Se bloquea si ya hay K peticiones simultáneas procesándose
            try {
                long tiempoServicioMs = simularTiempoServicio();
                procesadas.incrementAndGet();

                eventos.add(Constantes.EventoGestor.PETICION_PROCESADA.registrar(
                        Constantes.Recurso.RED, peticion.idPeticion(), peticion.operacion(), tiempoServicioMs
                ));

                Respuesta respuesta = new Respuesta(
                        Constantes.TipoMensaje.NORMAL,
                        peticion.idPeticion(),
                        peticion.idCliente(),
                        peticion.recurso(),
                        peticion.prioridad(),
                        peticion.instanteEnvio(),
                        Duration.ofMillis(tiempoServicioMs),
                        false
                );

                // ¡IMPORTANTE! Cada hilo abre su propia sesión para que sea thread-safe
                try (Session sesionHilo = conexion.createSession(false, Session.AUTO_ACKNOWLEDGE);
                     MessageProducer productor = sesionHilo.createProducer(sesionHilo.createQueue(Constantes.colaRespuestasServidor()))) {
                    productor.send(Serializacion.aTextMessage(sesionHilo, respuesta));
                } catch (JMSException e) {
                    eventos.add(Constantes.EventoGestor.MENSAJE_INVALIDO.registrar(Constantes.Recurso.RED, "error_envio_respuesta"));
                }
            } finally {
                aforo.release(); // Libera hueco pase lo que pase
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private long simularTiempoServicio() throws InterruptedException {
        int esperaSeg = Constantes.aleatorioEntre(Constantes.SERVICIO_MIN_RED_SEG, Constantes.SERVICIO_MAX_RED_SEG);
        long esperaMs = (long) (esperaSeg * 1000 * factorTiempo);
        Thread.sleep(esperaMs);
        return esperaMs;
    }
}