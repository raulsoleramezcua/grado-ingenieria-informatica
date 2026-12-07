package es.ujaen.ssccdd2026.mensajes.jms;

import es.ujaen.ssccdd2026.mensajes.Constantes;
import es.ujaen.ssccdd2026.mensajes.Constantes.EventoOrquestador;
import es.ujaen.ssccdd2026.mensajes.tareas.Servidor;

import javax.jms.JMSException;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Orquestador especializado en lanzar y supervisar el proceso
 * {@link Servidor} de la simulación.
 *
 * Implementación cerrada: el alumno <strong>no debe modificar esta
 * clase</strong>. Su responsabilidad consiste en proporcionar la
 * implementación concreta de la tarea {@link Servidor}.
 *
 * En {@link #terminar()}, el orquestador publica una píldora
 * envenenada en cada uno de los tres buzones de prioridad para que
 * el ServidorES la reciba a través de cualquiera de las ramas de su
 * {@code select}, y otra en el buzón compartido de respuestas: así
 * el alumno no necesita programar ningún canal adicional para la
 * terminación.
 */
public final class OrquestadorServidor implements Orquestador {

    private final String urlBroker;
    private final double factorTiempo;
    private final Servidor servidor;
    private final List<String> eventos = new CopyOnWriteArrayList<>();
    private final AtomicBoolean iniciado = new AtomicBoolean(false);
    private final AtomicBoolean terminado = new AtomicBoolean(false);

    private ExecutorService executor;

    private OrquestadorServidor(String urlBroker, double factorTiempo) {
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
        this.servidor = Servidor.crear(urlBroker, factorTiempo);
    }

    /**
     * Crea un orquestador conectado a {@link Constantes#URL_BROKER}.
     */
    public static OrquestadorServidor crear(double factorTiempo) {
        return new OrquestadorServidor(Constantes.URL_BROKER, factorTiempo);
    }

    /**
     * Crea un orquestador con el broker indicado.
     */
    public static OrquestadorServidor crear(String urlBroker,
                                            double factorTiempo) {
        return new OrquestadorServidor(urlBroker, factorTiempo);
    }

    @Override
    public void iniciar() {
        if (!iniciado.compareAndSet(false, true)) {
            throw new IllegalStateException(
                    "El orquestador del servidor ya estaba iniciado");
        }
        eventos.add(EventoOrquestador.INICIO.registrar(getEtiqueta()));

        executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "servidor-es");
            t.setDaemon(false);
            return t;
        });
        executor.submit(servidor);
        eventos.add(EventoOrquestador.TAREA_LANZADA.registrar(getEtiqueta(), 0));
    }

    @Override
    public void terminar() {
        if (!iniciado.get() || !terminado.compareAndSet(false, true)) {
            return;
        }
        eventos.add(EventoOrquestador.TERMINACION_INICIADA
                .registrar(getEtiqueta()));

        // Mensajes de terminación a los buzones que el ServidorES observa.
        try {
            PublicadorTerminacion.publicarTerminacionPeticion(
                    urlBroker, Constantes.colaPeticionesAlta());
            PublicadorTerminacion.publicarTerminacionPeticion(
                    urlBroker, Constantes.colaPeticionesNormal());
            PublicadorTerminacion.publicarTerminacionPeticion(
                    urlBroker, Constantes.colaPeticionesBaja());
            PublicadorTerminacion.publicarTerminacionRespuesta(
                    urlBroker, Constantes.colaRespuestasServidor());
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
            int completadas = servidor.haEjecutado() ? 1 : 0;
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
        return Constantes.ETIQUETA_ORQUESTADOR_SERVIDOR;
    }

    @Override
    public List<String> getEventos() {
        return eventos;
    }

    /** @return instancia del ServidorES gestionada por este orquestador. */
    public Servidor getServidor() {
        return servidor;
    }

    /** @return URL del broker contra el que conecta el servidor. */
    public String getUrlBroker() {
        return urlBroker;
    }

    /** @return factor de escala temporal aplicado al servidor. */
    public double getFactorTiempo() {
        return factorTiempo;
    }
}
