package es.ujaen.ssccdd2026.mensajes.jms;

import es.ujaen.ssccdd2026.mensajes.Constantes;
import es.ujaen.ssccdd2026.mensajes.Constantes.EventoOrquestador;
import es.ujaen.ssccdd2026.mensajes.tareas.Cliente;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Orquestador especializado en lanzar y supervisar los procesos
 * {@link Cliente} de la simulación.
 *
 * Implementación cerrada: el alumno <strong>no debe modificar esta
 * clase</strong>. Su responsabilidad consiste en proporcionar la
 * implementación concreta de la tarea {@link Cliente} (es decir,
 * suministrar la clase {@code TareaCliente} a la que apuntan las
 * factorías {@link Cliente#crear(int, String, double)} y
 * {@link Cliente#crear(int, String, double, int)}). Los tests de
 * integración utilizan este orquestador para lanzar la cantidad
 * suficiente de clientes y verificar que el sistema completo
 * funciona contra un broker real (escenario A) y contra el servidor
 * de la asignatura {@code sinbad2.ujaen.es:8030} (escenario D).
 *
 * Los clientes terminan de forma natural cuando cada uno completa su
 * número objetivo de peticiones; este orquestador no necesita enviar
 * píldoras envenenadas. {@link #terminar()} se reserva para forzar
 * el cierre anticipado durante un test.
 */
public final class OrquestadorClientes implements Orquestador {

    private final String urlBroker;
    private final double factorTiempo;
    private final int numClientes;
    private final List<Cliente> clientes;
    private final List<String> eventos = new CopyOnWriteArrayList<>();
    private final AtomicBoolean iniciado = new AtomicBoolean(false);
    private final AtomicBoolean terminado = new AtomicBoolean(false);

    private ExecutorService executor;

    private OrquestadorClientes(String urlBroker, double factorTiempo,
                                int numClientes) {
        if (urlBroker == null || urlBroker.isBlank()) {
            throw new IllegalArgumentException(
                    "La URL del broker no puede ser nula ni vacía");
        }
        if (factorTiempo <= 0) {
            throw new IllegalArgumentException(
                    "El factor de tiempo debe ser positivo: " + factorTiempo);
        }
        if (numClientes <= 0) {
            throw new IllegalArgumentException(
                    "El número de clientes debe ser positivo: " + numClientes);
        }

        this.urlBroker = urlBroker;
        this.factorTiempo = factorTiempo;
        this.numClientes = numClientes;

        List<Cliente> lista = new ArrayList<>(numClientes);
        for (int id = 0; id < numClientes; id++) {
            lista.add(Cliente.crear(id, urlBroker, factorTiempo));
        }
        this.clientes = List.copyOf(lista);
    }

    /**
     * Crea un orquestador con la configuración por defecto:
     * {@link Constantes#NUM_CLIENTES} clientes contra
     * {@link Constantes#URL_BROKER}.
     *
     * @param factorTiempo factor de escala temporal (> 0)
     * @return nueva instancia de OrquestadorClientes
     */
    public static OrquestadorClientes crear(double factorTiempo) {
        return new OrquestadorClientes(
                Constantes.URL_BROKER, factorTiempo, Constantes.NUM_CLIENTES);
    }

    /**
     * Crea un orquestador con la configuración indicada
     * explícitamente, útil para los tests del bloque 4.
     *
     * @param urlBroker    URL del intermediario JMS (no nula ni vacía)
     * @param factorTiempo factor de escala temporal (> 0)
     * @param numClientes  número de clientes a lanzar (> 0)
     * @return nueva instancia de OrquestadorClientes
     */
    public static OrquestadorClientes crear(String urlBroker,
                                            double factorTiempo,
                                            int numClientes) {
        return new OrquestadorClientes(urlBroker, factorTiempo, numClientes);
    }

    @Override
    public void iniciar() {
        if (!iniciado.compareAndSet(false, true)) {
            throw new IllegalStateException(
                    "El orquestador de clientes ya estaba iniciado");
        }
        eventos.add(EventoOrquestador.INICIO.registrar(getEtiqueta()));

        executor = Executors.newFixedThreadPool(numClientes, hilo("cliente"));
        for (Cliente cliente : clientes) {
            executor.submit(cliente);
            eventos.add(EventoOrquestador.TAREA_LANZADA
                    .registrar(getEtiqueta(), cliente.getId()));
        }
    }

    @Override
    public void terminar() {
        if (!iniciado.get() || !terminado.compareAndSet(false, true)) {
            return;
        }
        eventos.add(EventoOrquestador.TERMINACION_INICIADA
                .registrar(getEtiqueta()));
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
            int completadas = 0;
            for (Cliente cliente : clientes) {
                if (cliente.haEjecutado()) {
                    completadas++;
                }
            }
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
        return Constantes.ETIQUETA_ORQUESTADOR_CLIENTES;
    }

    @Override
    public List<String> getEventos() {
        return eventos;
    }

    /** @return lista inmutable de clientes lanzados, en orden de identificador. */
    public List<Cliente> getClientes() {
        return clientes;
    }

    /** @return número de clientes que gestiona este orquestador. */
    public int getNumClientes() {
        return numClientes;
    }

    /** @return URL del broker contra el que conectan los clientes. */
    public String getUrlBroker() {
        return urlBroker;
    }

    /** @return factor de escala temporal aplicado a los clientes. */
    public double getFactorTiempo() {
        return factorTiempo;
    }

    private static java.util.concurrent.ThreadFactory hilo(String prefijo) {
        return r -> {
            Thread t = new Thread(r);
            t.setName(prefijo + "-" + t.getId());
            t.setDaemon(false);
            return t;
        };
    }
}
