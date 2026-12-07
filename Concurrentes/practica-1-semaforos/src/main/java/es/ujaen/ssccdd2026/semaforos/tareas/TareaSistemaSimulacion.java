package es.ujaen.ssccdd2026.semaforos.tareas;

import es.ujaen.ssccdd2026.semaforos.Constantes;
import es.ujaen.ssccdd2026.semaforos.datos.DatosCompartidos;
import es.ujaen.ssccdd2026.semaforos.datos.GestorMemoria;
import es.ujaen.ssccdd2026.semaforos.datos.Proceso;
import es.ujaen.ssccdd2026.semaforos.datos.Semaforos;
import es.ujaen.ssccdd2026.semaforos.datos.SistemaSimulacion;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * Tarea orquestadora de la simulación. Lanza el gestor y va creando procesos
 * a lo largo del tiempo hasta finalizar y apagar el pool de hilos.
 */
public class TareaSistemaSimulacion implements SistemaSimulacion {

    private final DatosCompartidos datos;
    private final Semaforos semaforos;
    private final List<Proceso> listaProcesos;
    private final GestorMemoria gestor;
    private final List<String> registroEventos;
    private final ExecutorService poolHilos;
    private final double factorTiempo;

    /**
     * Constructor del sistema director.
     *
     * @param factorTiempo Multiplicador para acelerar/desacelerar la simulación.
     * @param maxProcesos Límite de procesos concurrentes.
     */
    public TareaSistemaSimulacion(double factorTiempo, int maxProcesos) {
        if (factorTiempo <= 0 || maxProcesos <= 0) {
            throw new IllegalArgumentException("Factor de tiempo o procesos inválidos");
        }
        this.factorTiempo = factorTiempo;
        this.registroEventos = new CopyOnWriteArrayList<>();
        this.datos = new DatosCompartidos(maxProcesos);
        this.semaforos = new Semaforos(Constantes.NUM_PROCESOS);
        this.listaProcesos = new ArrayList<>();
        this.poolHilos = Executors.newCachedThreadPool();
        this.gestor = new TareaGestorMemoria(datos, semaforos, registroEventos);
    }

    @Override public DatosCompartidos getDatosCompartidos() { return datos; }
    @Override public List<Proceso> getProcesosCreados() { return listaProcesos; }
    @Override public GestorMemoria getGestorMemoria() { return gestor; }
    @Override public List<String> getEventos() { return registroEventos; }

    /**
     * Bucle de simulación. Instancia progresivamente los procesos y
     * gestiona el tiempo total.
     */
    @Override
    public void run() {
        int idSiguiente = 0;
        int procesosCreados = 0;
        long tiempoRestanteMillis = (long) (Constantes.DURACION_SIMULACION_SEG * 1000L * factorTiempo);
        boolean finSimulacion = false;

        registroEventos.add(Constantes.EventoSistema.INICIO.registrar(Constantes.TOTAL_MARCOS_FISICOS));

        poolHilos.execute(gestor);

        try {
            while (!finSimulacion) {
                int intervaloSegundos = Constantes.aleatorioEntre(Constantes.MIN_TIEMPO_CREACION_SEG, Constantes.MAX_TIEMPO_CREACION_SEG);
                long intervaloMillis = (long) (intervaloSegundos * 1000L * factorTiempo);

                long tiempoDormir = Math.min(intervaloMillis, tiempoRestanteMillis);
                Thread.sleep(tiempoDormir);

                tiempoRestanteMillis -= tiempoDormir;

                if (tiempoRestanteMillis <= 0 || idSiguiente >= datos.getMaxProcesos()) {
                    if (tiempoRestanteMillis <= 0) {
                        finSimulacion = true;
                    }
                } else {
                    TareaProceso nuevoProceso = new TareaProceso(semaforos, datos, idSiguiente, registroEventos, factorTiempo);
                    listaProcesos.add(nuevoProceso);
                    poolHilos.execute(nuevoProceso);

                    registroEventos.add(Constantes.EventoSistema.NUEVO_PROCESO.registrar(idSiguiente, nuevoProceso.getTotalMarcosLogicos()));

                    idSiguiente++;
                    procesosCreados++;
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            registroEventos.add(Constantes.EventoSistema.FINALIZACION_INICIADA.registrar());

            poolHilos.shutdownNow();
            try {
                poolHilos.awaitTermination(2, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            listaProcesos.removeIf(p -> {
                if (!p.haEjecutado()) {
                    registroEventos.removeIf(evento ->
                            evento.contains(Constantes.EventoSistema.NUEVO_PROCESO.patron()) &&
                                    evento.contains("id=" + p.getId() + ",")
                    );
                    return true;
                }
                return false;
            });
            registroEventos.add(Constantes.EventoSistema.FIN.registrar(listaProcesos.size()));
        }
    }

    public List<String> getRegistroEventos() {
        return registroEventos;
    }
}