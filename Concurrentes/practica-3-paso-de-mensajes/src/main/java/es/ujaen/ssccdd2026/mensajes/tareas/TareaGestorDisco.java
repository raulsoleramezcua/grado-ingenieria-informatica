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
import java.util.concurrent.locks.ReentrantReadWriteLock;

class TareaGestorDisco implements GestorDisco {
    private final String urlBroker;
    private final double factorTiempo;

    private boolean haEjecutado = false;
    private final AtomicInteger procesadas = new AtomicInteger(0); // Thread-safe
    private final List<String> eventos = new CopyOnWriteArrayList<>();

    private final ExecutorService executor;
    private final ReentrantReadWriteLock cerrojoRW;

    TareaGestorDisco(String urlBroker, double factorTiempo) {
        if (urlBroker == null || urlBroker.isBlank()) throw new IllegalArgumentException("urlBroker no puede ser nula ni vacía");
        if (factorTiempo <= 0) throw new IllegalArgumentException("factorTiempo debe ser > 0");
        this.urlBroker = urlBroker;
        this.factorTiempo = factorTiempo;

        this.executor = Executors.newCachedThreadPool();
        // fair=true garantiza un acceso ordenado (FIFO) a los bloqueos,
        // evitando que las escrituras sufran inanición extrema si hay un flujo continuo de lecturas
        this.cerrojoRW = new ReentrantReadWriteLock(true);
    }

    @Override public boolean haEjecutado() { return haEjecutado; }
    @Override public int getPeticionesProcesadas() { return procesadas.get(); }
    @Override public List<String> getEventos() { return eventos; }

    @Override
    public void run() {
        haEjecutado = true;
        eventos.add(Constantes.EventoGestor.INICIO.registrar(Constantes.Recurso.DISCO));

        try {
            iniciarRecursosJms();
        } catch (JMSException e) {
            eventos.add(Constantes.EventoGestor.MENSAJE_INVALIDO.registrar(Constantes.Recurso.DISCO, "error_jms"));
        } finally {
            // Cierre limpio de los hilos antes de terminar la tarea
            executor.shutdown();
            try {
                executor.awaitTermination(10, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            eventos.add(Constantes.EventoGestor.FIN.registrar(Constantes.Recurso.DISCO, procesadas.get()));
        }
    }

    private void iniciarRecursosJms() throws JMSException {
        ActiveMQConnectionFactory fabrica = new ActiveMQConnectionFactory(urlBroker);
        try (Connection conexion = fabrica.createConnection()) {
            conexion.start();
            try (Session sesionMain = conexion.createSession(false, Session.AUTO_ACKNOWLEDGE)) {
                bucleProcesado(conexion, sesionMain);
            }
        }
    }

    private void bucleProcesado(Connection conexion, Session sesionMain) throws JMSException {
        Queue colaRecurso = sesionMain.createQueue(Constantes.colaRecursoDisco());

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
                        // Descartamos si no es Disco o si la operación no es de lectura/escritura
                        if (pet.recurso() != Constantes.Recurso.DISCO ||
                                (pet.operacion() != Constantes.Operacion.LECTURA && pet.operacion() != Constantes.Operacion.ESCRITURA)) {
                            eventos.add(Constantes.EventoGestor.PETICION_DESCARTADA.registrar(
                                    Constantes.Recurso.DISCO, pet.idPeticion(), "operacion_invalida"));
                            continue;
                        }

                        // Delegar al hilo interno para no bloquear la recepción JMS
                        executor.submit(() -> procesarPeticion(conexion, pet));
                    }
                } catch (IllegalArgumentException e) {
                    eventos.add(Constantes.EventoGestor.MENSAJE_INVALIDO.registrar(Constantes.Recurso.DISCO, "mensaje_malformado"));
                }
            }
        }
    }

    private void procesarPeticion(Connection conexion, Peticion peticion) {
        long tiempoServicioMs = 0;

        try {
            // Aplicamos el cerrojo adecuado según la operación
            if (peticion.operacion() == Constantes.Operacion.LECTURA) {
                cerrojoRW.readLock().lock(); // Bloqueo de lectura (admiten múltiples concurrentes)
                try {
                    tiempoServicioMs = simularTiempoServicio(Constantes.SERVICIO_MIN_LECTURA_SEG, Constantes.SERVICIO_MAX_LECTURA_SEG);
                } finally {
                    cerrojoRW.readLock().unlock();
                }
            } else {
                cerrojoRW.writeLock().lock(); // Bloqueo de escritura (exclusivo)
                try {
                    tiempoServicioMs = simularTiempoServicio(Constantes.SERVICIO_MIN_ESCRITURA_SEG, Constantes.SERVICIO_MAX_ESCRITURA_SEG);
                } finally {
                    cerrojoRW.writeLock().unlock();
                }
            }

            procesadas.incrementAndGet();
            eventos.add(Constantes.EventoGestor.PETICION_PROCESADA.registrar(
                    Constantes.Recurso.DISCO, peticion.idPeticion(), peticion.operacion(), tiempoServicioMs
            ));

            // Enviamos la respuesta después de liberar el cerrojo para maximizar la concurrencia
            enviarRespuesta(conexion, peticion, tiempoServicioMs);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void enviarRespuesta(Connection conexion, Peticion peticion, long tiempoServicioMs) {
        Respuesta respuesta = new Respuesta(
                Constantes.TipoMensaje.NORMAL,
                peticion.idPeticion(),
                peticion.idCliente(),
                peticion.recurso(),
                peticion.prioridad(),
                peticion.instanteEnvio(),
                Duration.ofMillis(tiempoServicioMs),
                false // El servidor se encarga de marcarla como vencida si procede
        );

        // Sesión efímera exclusiva para este hilo, asegurando thread-safety
        try (Session sesionHilo = conexion.createSession(false, Session.AUTO_ACKNOWLEDGE);
             MessageProducer productor = sesionHilo.createProducer(sesionHilo.createQueue(Constantes.colaRespuestasServidor()))) {
            productor.send(Serializacion.aTextMessage(sesionHilo, respuesta));
        } catch (JMSException e) {
            eventos.add(Constantes.EventoGestor.MENSAJE_INVALIDO.registrar(Constantes.Recurso.DISCO, "error_envio_respuesta"));
        }
    }

    private long simularTiempoServicio(int minSeg, int maxSeg) throws InterruptedException {
        int esperaSeg = Constantes.aleatorioEntre(minSeg, maxSeg);
        long esperaMs = (long) (esperaSeg * 1000 * factorTiempo);
        Thread.sleep(esperaMs);
        return esperaMs;
    }
}