package es.ujaen.ssccdd2026.semaforos.tareas;

import es.ujaen.ssccdd2026.semaforos.Constantes;
import es.ujaen.ssccdd2026.semaforos.datos.DatosCompartidos;
import es.ujaen.ssccdd2026.semaforos.datos.Peticion;
import es.ujaen.ssccdd2026.semaforos.datos.Proceso;
import es.ujaen.ssccdd2026.semaforos.datos.Semaforos;

import java.util.ArrayList;
import java.util.List;

/**
 * Tarea que simula el ciclo de vida de un proceso en el sistema.
 * El proceso pasa por tres fases: inicio, ejecución (donde puede sufrir
 * fallos de página) y finalización.
 */
public class TareaProceso implements Proceso {
    private final int id;
    private final ArrayList<Integer> marcosEnMemoria;
    private final List<String> listaEventos;
    private final DatosCompartidos datos;
    private final Semaforos semaforos;

    private final int numMarcosLogicos;
    private final int numCiclos;
    private final int[] secuenciaAccesos;
    private final double factorTiempo;

    private int ciclosCompletados;
    private int numFallosPagina;
    private int liberados;
    private volatile boolean ejecutado = false;

    /**
     * Constructor para la simulación normal (valores aleatorios).
     */
    public TareaProceso(Semaforos semaforos, DatosCompartidos datos, int id, List<String> listaEventos, double factorTiempo) {
        this(semaforos, datos, id, listaEventos, factorTiempo,
                Constantes.aleatorioEntre(Constantes.MIN_MARCOS_LOGICOS, Constantes.MAX_MARCOS_LOGICOS),
                Constantes.aleatorioEntre(Constantes.MIN_CICLOS_EJECUCION, Constantes.MAX_CICLOS_EJECUCION), null);
    }

    /**
     * Constructor para tests deterministas con tamaño y ciclos fijos.
     */
    public TareaProceso(Semaforos semaforos, DatosCompartidos datos, int id, List<String> listaEventos, double factorTiempo, int marcosLogicos, int numCiclos) {
        this(semaforos, datos, id, listaEventos, factorTiempo, marcosLogicos, numCiclos, null);
    }

    /**
     * Constructor para tests deterministas con secuencia de accesos exacta.
     */
    public TareaProceso(Semaforos semaforos, DatosCompartidos datos, int id, List<String> listaEventos, double factorTiempo, int marcosLogicos, int[] secuencia) {
        this(semaforos, datos, id, listaEventos, factorTiempo, marcosLogicos, secuencia.length, secuencia);
    }

    private TareaProceso(Semaforos semaforos, DatosCompartidos datos, int id, List<String> listaEventos, double factorTiempo, int marcosLogicos, int numCiclos, int[] secuencia) {
        if (id < 0 || semaforos == null || datos == null || listaEventos == null || factorTiempo <= 0) {
            throw new IllegalArgumentException("Parámetros básicos inválidos");
        }
        if (marcosLogicos < 4 || marcosLogicos > 8) {
            throw new IllegalArgumentException("Marcos lógicos fuera de rango");
        }
        if (secuencia != null) {
            if (secuencia.length < 8 || secuencia.length > 12) throw new IllegalArgumentException("Longitud de secuencia inválida");
            for (int m : secuencia) {
                if (m < 1 || m > marcosLogicos) throw new IllegalArgumentException("Marco en secuencia fuera de rango");
            }
        } else {
            if (numCiclos < 8 || numCiclos > 12) throw new IllegalArgumentException("Ciclos fuera de rango");
        }
        this.semaforos = semaforos;
        this.datos = datos;
        this.id = id;
        this.listaEventos = listaEventos;
        this.factorTiempo = factorTiempo;
        this.numMarcosLogicos = marcosLogicos;
        this.numCiclos = numCiclos;
        this.secuenciaAccesos = secuencia;

        this.ciclosCompletados = 0;
        this.numFallosPagina = 0;
        this.liberados = 0;
        this.marcosEnMemoria = new ArrayList<>();
    }

    @Override public boolean haEjecutado() { return ejecutado; }
    @Override public int getId() { return id; }
    @Override public int getTotalMarcosLogicos() { return numMarcosLogicos; }
    @Override public int getTotalCiclos() { return numCiclos; }
    @Override public int getCiclosCompletados() { return ciclosCompletados; }
    @Override public int getFallosPagina() { return numFallosPagina; }
    @Override public List<Integer> getMarcosEnMemoria() { return marcosEnMemoria; }
    @Override public List<String> getEventos() { return listaEventos; }

    /**
     * Método principal del hilo. Ejecuta las tres fases secuenciales del proceso.
     */
    @Override
    public void run() {
        ejecutado = true;
        try {
            inicio();
            ejecucion();
            finalizacion();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Fase de inicio: Solicita al gestor la carga de los dos marcos iniciales
     * y se bloquea hasta obtener respuesta.
     */
    private void inicio() throws InterruptedException {
        numFallosPagina = 0;
        listaEventos.add(Constantes.EventoProceso.SOLICITUD_INICIO.registrar(id, numMarcosLogicos));

        peticionGestor(Constantes.EstadoEjecucion.INICIO);
        int numMarcos = esperaResolucion();

        actualizaMarcos(numMarcos, Constantes.EstadoEjecucion.INICIO, 0);

        listaEventos.add(Constantes.EventoProceso.INICIO.registrar(id, marcosEnMemoria.size()));
    }

    /**
     * Fase de ejecución: Simula los accesos a memoria en cada ciclo.
     * Si un marco no está en memoria, gestiona el fallo de página.
     */
    private void ejecucion() throws InterruptedException {
        int cicloActual = 1;
        while (cicloActual <= numCiclos) {
            if(Thread.interrupted()) throw new InterruptedException();

            int marcoLogico = (secuenciaAccesos != null) ? secuenciaAccesos[cicloActual - 1] : Constantes.aleatorioEntre(1, numMarcosLogicos);

            if (!marcosEnMemoria.contains(marcoLogico)) {
                numFallosPagina++;
                listaEventos.add(Constantes.EventoProceso.FALLO_PAGINA.registrar(id, marcoLogico));

                peticionGestor(Constantes.EstadoEjecucion.EJECUCION);
                int numMarcos = esperaResolucion();
                actualizaMarcos(numMarcos, Constantes.EstadoEjecucion.EJECUCION, marcoLogico);
            }

            long tiempoSimulado = (long) (Constantes.aleatorioEntre(Constantes.MIN_TIEMPO_CICLO_SEG, Constantes.MAX_TIEMPO_CICLO_SEG) * 1000L * factorTiempo);
            Thread.sleep(tiempoSimulado);

            listaEventos.add(Constantes.EventoProceso.CICLO.registrar(id, cicloActual, marcoLogico));
            cicloActual++;
            ciclosCompletados++;
        }
    }

    /**
     * Fase de finalización: Devuelve al sistema los marcos físicos asignados
     * bajo exclusión mutua.
     */
    private void finalizacion() throws InterruptedException {
        semaforos.getMutexMemoria().acquire();
        datos.setMarcosDisponibles(datos.getMarcosDisponibles() + marcosEnMemoria.size());
        datos.setMarcosProceso(id, 0);
        semaforos.getMutexMemoria().release();

        liberados = marcosEnMemoria.size();
        marcosEnMemoria.clear();

        listaEventos.add(Constantes.EventoProceso.FIN.registrar(id, ciclosCompletados, numFallosPagina, liberados));
    }

    /**
     * Inserta una nueva petición en el buffer compartido de forma segura.
     * Reserva capacidad antes de acceder al mutex del buffer.
     *
     * @param estado Tipo de petición (INICIO o EJECUCION).
     */
    private void peticionGestor(Constantes.EstadoEjecucion estado) throws InterruptedException {
        semaforos.getHuecosBuffer().acquire();
        semaforos.getMutexPeticiones().acquire();
        datos.getBufferPeticiones().add(new Peticion(id, estado));
        semaforos.getMutexPeticiones().release();
        semaforos.getPeticionesPendientes().release();
    }

    /**
     * Bloquea al proceso hasta que el gestor deposite una respuesta a su petición.
     *
     * @return El número de marcos asignados (2, 1 o 0).
     */
    private int esperaResolucion() throws InterruptedException {
        semaforos.getSemaforoRespuesta(id).acquire();
        return datos.getRespuesta(id);
    }

    /**
     * Actualiza la lista local de marcos en memoria aplicando política FIFO si es necesario.
     *
     * @param numMarcos Número de marcos concedidos por el gestor.
     * @param estado Estado actual (INICIO o EJECUCION).
     * @param marcoLogico El marco lógico solicitado que provocó el fallo.
     */
    private void actualizaMarcos(int numMarcos, Constantes.EstadoEjecucion estado, int marcoLogico) {
        if (estado == Constantes.EstadoEjecucion.INICIO) {
            marcosEnMemoria.add(1);
            marcosEnMemoria.add(2);
            listaEventos.add(Constantes.EventoProceso.MARCO_ASIGNADO.registrar(id, 1, marcosEnMemoria.size()));
            listaEventos.add(Constantes.EventoProceso.MARCO_ASIGNADO.registrar(id, 2, marcosEnMemoria.size()));
        } else {
            if (numMarcos == 1) {
                marcosEnMemoria.add(marcoLogico);
                listaEventos.add(Constantes.EventoProceso.MARCO_ASIGNADO.registrar(id, marcoLogico, marcosEnMemoria.size()));
            } else {
                int marcoAntiguo = marcosEnMemoria.remove(0);
                marcosEnMemoria.add(marcoLogico);
                listaEventos.add(Constantes.EventoProceso.MARCO_REEMPLAZADO.registrar(id, marcoLogico, marcoAntiguo, marcosEnMemoria.size()));
            }
        }
    }
}