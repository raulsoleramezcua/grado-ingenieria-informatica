package es.ujaen.ssccdd2026.mensajes.jms;

import es.ujaen.ssccdd2026.mensajes.Constantes;
import es.ujaen.ssccdd2026.mensajes.Constantes.EventoOrquestador;
import es.ujaen.ssccdd2026.mensajes.tareas.GestorImpresora;

import javax.jms.JMSException;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Orquestador especializado en lanzar y supervisar el proceso
 * {@link GestorImpresora}.
 *
 * Implementación cerrada. {@link #terminar()} publica una píldora
 * envenenada en {@link Constantes#colaRecursoImpresora()}.
 */
public final class OrquestadorGestorImpresora implements Orquestador {

    private final String urlBroker;
    private final double factorTiempo;
    private final GestorImpresora gestor;
    private final List<String> eventos = new CopyOnWriteArrayList<>();
    private final AtomicBoolean iniciado = new AtomicBoolean(false);
    private final AtomicBoolean terminado = new AtomicBoolean(false);

    private ExecutorService executor;

    private OrquestadorGestorImpresora(String urlBroker, double factorTiempo) {
        if (urlBroker == null || urlBroker.isBlank()) {
            throw new IllegalArgumentException(
                    "La URL del broker no puede ser nula ni vacía");
        }
        if (factorTiempo <= 0) {
            throw new IllegalArgumentException(
                    "El factor de tiempo debe ser positivo: " + factorTiempo);
        }
        this.urlBroker = urlBroker;
        this.factorTiempo = factorTiempo;
        this.gestor = GestorImpresora.crear(urlBroker, factorTiempo);
    }

    public static OrquestadorGestorImpresora crear(double factorTiempo) {
        return new OrquestadorGestorImpresora(Constantes.URL_BROKER, factorTiempo);
    }

    public static OrquestadorGestorImpresora crear(String urlBroker,
                                                   double factorTiempo) {
        return new OrquestadorGestorImpresora(urlBroker, factorTiempo);
    }

    @Override
    public void iniciar() {
        if (!iniciado.compareAndSet(false, true)) {
            throw new IllegalStateException(
                    "El orquestador del gestor de impresora ya estaba iniciado");
        }
        eventos.add(EventoOrquestador.INICIO.registrar(getEtiqueta()));

        executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "gestor-impresora");
            t.setDaemon(false);
            return t;
        });
        executor.submit(gestor);
        eventos.add(EventoOrquestador.TAREA_LANZADA.registrar(getEtiqueta(), 0));
    }

    @Override
    public void terminar() {
        if (!iniciado.get() || !terminado.compareAndSet(false, true)) {
            return;
        }
        eventos.add(EventoOrquestador.TERMINACION_INICIADA
                .registrar(getEtiqueta()));
        try {
            PublicadorTerminacion.publicarTerminacionPeticion(
                    urlBroker, Constantes.colaRecursoImpresora());
        } catch (JMSException e) {
            eventos.add("[ORQUESTADOR-" + getEtiqueta()
                    + "] ERROR_TERMINACION: " + e.getMessage());
        }
        if (executor != null) {
            executor.shutdown();
        }
    }

    @Override
    public boolean esperarTerminacion(long timeoutMs) throws InterruptedException {
        boolean cerrado = true;
        if (executor != null) {
            if (!executor.isShutdown()) {
                executor.shutdown();
            }
            cerrado = executor.awaitTermination(timeoutMs, TimeUnit.MILLISECONDS);
        }
        if (cerrado) {
            int completadas = gestor.haEjecutado() ? 1 : 0;
            eventos.add(EventoOrquestador.FIN
                    .registrar(getEtiqueta(), completadas));
        }
        return cerrado;
    }

    @Override
    public boolean estaActivo() {
        return iniciado.get() && executor != null && !executor.isTerminated();
    }

    @Override
    public String getEtiqueta() {
        return Constantes.ETIQUETA_ORQUESTADOR_GESTOR_IMPRESORA;
    }

    @Override
    public List<String> getEventos() {
        return eventos;
    }

    /** @return instancia del gestor de impresora. */
    public GestorImpresora getGestorImpresora() {
        return gestor;
    }

    public String getUrlBroker() {
        return urlBroker;
    }

    public double getFactorTiempo() {
        return factorTiempo;
    }
}
