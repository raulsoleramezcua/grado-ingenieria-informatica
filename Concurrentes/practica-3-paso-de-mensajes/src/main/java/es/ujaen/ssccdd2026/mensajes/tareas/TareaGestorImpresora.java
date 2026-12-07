package es.ujaen.ssccdd2026.mensajes.tareas;

import es.ujaen.ssccdd2026.mensajes.Constantes;
import es.ujaen.ssccdd2026.mensajes.datos.Peticion;
import es.ujaen.ssccdd2026.mensajes.datos.Respuesta;
import es.ujaen.ssccdd2026.mensajes.utils.Serializacion;
import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.*;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

class TareaGestorImpresora implements GestorImpresora {
    private final String urlBroker;
    private final double factorTiempo;

    private boolean haEjecutado = false;
    private int procesadas = 0;
    private final List<String> eventos = new CopyOnWriteArrayList<>();

    TareaGestorImpresora(String urlBroker, double factorTiempo) {
        if (urlBroker == null || urlBroker.isBlank()) throw new IllegalArgumentException("urlBroker no puede ser nula ni vacía");
        if (factorTiempo <= 0) throw new IllegalArgumentException("factorTiempo debe ser > 0");
        this.urlBroker = urlBroker;
        this.factorTiempo = factorTiempo;
    }

    @Override public boolean haEjecutado() { return haEjecutado; }
    @Override public int getPeticionesProcesadas() { return procesadas; }
    @Override public List<String> getEventos() { return eventos; }

    @Override
    public void run() {
        haEjecutado = true;
        eventos.add(Constantes.EventoGestor.INICIO.registrar(Constantes.Recurso.IMPRESORA));

        try {
            iniciarRecursosJms();
        } catch (JMSException e) {
            eventos.add(Constantes.EventoGestor.MENSAJE_INVALIDO.registrar(Constantes.Recurso.IMPRESORA, "error_jms"));
        } finally {
            eventos.add(Constantes.EventoGestor.FIN.registrar(Constantes.Recurso.IMPRESORA, procesadas));
        }
    }

    private void iniciarRecursosJms() throws JMSException {
        ActiveMQConnectionFactory fabrica = new ActiveMQConnectionFactory(urlBroker);
        try (Connection conexion = fabrica.createConnection()) {
            conexion.start();
            // La sesión NO se comparte entre hilos. Aquí es seguro porque no hay hilos extra.
            try (Session sesion = conexion.createSession(false, Session.AUTO_ACKNOWLEDGE)) {
                bucleProcesado(sesion);
            }
        }
    }

    private void bucleProcesado(Session sesion) throws JMSException {
        Queue colaRecurso = sesion.createQueue(Constantes.colaRecursoImpresora());
        Queue colaRespuestas = sesion.createQueue(Constantes.colaRespuestasServidor());

        try (MessageConsumer consumidor = sesion.createConsumer(colaRecurso);
             MessageProducer productor = sesion.createProducer(colaRespuestas)) {

            boolean terminado = false;
            while (!terminado) {
                Message msg = consumidor.receive(); // Bloqueante, cumple FIFO naturalmente
                if (msg == null) continue;

                try {
                    Peticion pet = Serializacion.aPeticion(msg);

                    if (pet.tipo() == Constantes.TipoMensaje.TERMINACION) {
                        terminado = true; // Píldora envenenada
                    } else {
                        if (pet.recurso() != Constantes.Recurso.IMPRESORA || pet.operacion() != Constantes.Operacion.IMPRESION) {
                            eventos.add(Constantes.EventoGestor.PETICION_DESCARTADA.registrar(
                                    Constantes.Recurso.IMPRESORA, pet.idPeticion(), "operacion_invalida"));
                            continue;
                        }
                        procesarPeticion(sesion, productor, pet);
                    }
                } catch (IllegalArgumentException e) {
                    eventos.add(Constantes.EventoGestor.MENSAJE_INVALIDO.registrar(Constantes.Recurso.IMPRESORA, "mensaje_malformado"));
                }
            }
        }
    }

    private void procesarPeticion(Session sesion, MessageProducer productor, Peticion peticion) throws JMSException {
        long tiempoServicioMs = simularTiempoServicio();
        procesadas++;

        eventos.add(Constantes.EventoGestor.PETICION_PROCESADA.registrar(
                Constantes.Recurso.IMPRESORA, peticion.idPeticion(), peticion.operacion(), tiempoServicioMs
        ));

        Respuesta respuesta = new Respuesta(
                Constantes.TipoMensaje.NORMAL,
                peticion.idPeticion(),
                peticion.idCliente(),
                peticion.recurso(),
                peticion.prioridad(),
                peticion.instanteEnvio(),
                Duration.ofMillis(tiempoServicioMs),
                false // El ServidorES se encarga de fijarlo luego
        );

        productor.send(Serializacion.aTextMessage(sesion, respuesta));
    }

    private long simularTiempoServicio() {
        int esperaSeg = Constantes.aleatorioEntre(Constantes.SERVICIO_MIN_IMPRESION_SEG, Constantes.SERVICIO_MAX_IMPRESION_SEG);
        long esperaMs = (long) (esperaSeg * 1000 * factorTiempo);
        try {
            Thread.sleep(esperaMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return esperaMs;
    }
}