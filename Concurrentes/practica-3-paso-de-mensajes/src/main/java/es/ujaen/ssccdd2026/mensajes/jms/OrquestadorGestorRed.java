package es.ujaen.ssccdd2026.mensajes.jms;

import es.ujaen.ssccdd2026.mensajes.Constantes;
import es.ujaen.ssccdd2026.mensajes.Constantes.EventoOrquestador;
import es.ujaen.ssccdd2026.mensajes.tareas.GestorRed;

import javax.jms.JMSException;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Orquestador especializado en lanzar y supervisar el proceso
 * {@link GestorRed}.
 *
 * Implementación cerrada. {@link #terminar()} publica una píldora
 * envenenada en {@link Constantes#colaRecursoRed()}.
 */
public final class OrquestadorGestorRed implements Orquestador {

    private final String urlBroker;
    private final double factorTiempo;
    private final int kConexiones;
    private final GestorRed gestor;
    private final List<String> eventos = new CopyOnWriteArrayList<>();
    private final AtomicBoolean iniciado = new AtomicBoolean(false);
    private final AtomicBoolean terminado = new AtomicBoolean(false);

    private ExecutorService executor;

    private OrquestadorGestorRed(String urlBroker, double factorTiempo,
                                 int kConexiones) {
        if (urlBroker == null || urlBroker.isBlank()) {
            throw new IllegalArgumentException(
                    "La URL del broker no puede ser nula ni vacía");
        }
        if (factorTiempo <= 0) {
            throw new IllegalArgumentException(
                    "El factor de tiempo debe ser positivo: " + factorTiempo);
        }
        if (kConexiones <= 0) {
            throw new IllegalArgumentException(
                    "kConexiones debe ser positivo: " + kConexiones);
        }
        this.urlBroker = urlBroker;
        this.factorTiempo = factorTiempo;
        this.kConexiones = kConexiones;
        this.gestor = GestorRed.crear(urlBroker, factorTiempo, kConexiones);
    }

    public static OrquestadorGestorRed crear(double factorTiempo) {
        return new OrquestadorGestorRed(
                Constantes.URL_BROKER, factorTiempo, Constantes.K_CONEXIONES);
    }

    public static OrquestadorGestorRed crear(String urlBroker,
                                             double factorTiempo,
                                             int kConexiones) {
        return new OrquestadorGestorRed(urlBroker, factorTiempo, kConexiones);
    }

    @Override
    public void iniciar() {
        if (!iniciado.compareAndSet(false, true)) {
            throw new IllegalStateException(
                    "El orquestador del gestor de red ya estaba iniciado");
        }
        eventos.add(EventoOrquestador.INICIO.registrar(getEtiqueta()));

        executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "gestor-red");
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
                    urlBroker, Constantes.colaRecursoRed());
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
        return Constantes.ETIQUETA_ORQUESTADOR_GESTOR_RED;
    }

    @Override
    public List<String> getEventos() {
        return eventos;
    }

    /** @return instancia del gestor de red. */
    public GestorRed getGestorRed() {
        return gestor;
    }

    /** @return cota de concurrencia configurada para el gestor. */
    public int getKConexiones() {
        return kConexiones;
    }

    public String getUrlBroker() {
        return urlBroker;
    }

    public double getFactorTiempo() {
        return factorTiempo;
    }
}
