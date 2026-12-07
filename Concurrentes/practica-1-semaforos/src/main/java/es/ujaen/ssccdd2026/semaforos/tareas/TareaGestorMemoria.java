package es.ujaen.ssccdd2026.semaforos.tareas;

import es.ujaen.ssccdd2026.semaforos.Constantes;
import es.ujaen.ssccdd2026.semaforos.datos.DatosCompartidos;
import es.ujaen.ssccdd2026.semaforos.datos.GestorMemoria;
import es.ujaen.ssccdd2026.semaforos.datos.Peticion;
import es.ujaen.ssccdd2026.semaforos.datos.Semaforos;

import java.util.List;

/**
 * Tarea que simula el Gestor de Memoria del sistema operativo.
 * Consume peticiones del buffer y asigna marcos físicos a los procesos
 * protegiendo los recursos con exclusión mutua.
 */
public class TareaGestorMemoria implements GestorMemoria {
    private int numPeticionesProcesadas;
    private int numFallosAsignacion;
    private final List<String> listaEventos;
    private final DatosCompartidos variablesCompartidas;
    private final Semaforos semaforos;

    /**
     * Inicializa el gestor de memoria.
     *
     * @param variables Variables compartidas del sistema.
     * @param semaforos Colección de semáforos para sincronización.
     * @param eventos Lista concurrente para registrar trazas.
     */
    public TareaGestorMemoria(DatosCompartidos variables, Semaforos semaforos, List<String> eventos) {
        if (variables == null || semaforos == null || eventos == null) {
            throw new IllegalArgumentException("Los parámetros no pueden ser nulos");
        }
        this.numPeticionesProcesadas = 0;
        this.numFallosAsignacion = 0;
        this.listaEventos = eventos;
        this.variablesCompartidas = variables;
        this.semaforos = semaforos;
    }

    @Override public int getFallosAsignacion() { return numFallosAsignacion; }
    @Override public int getPeticionesProcesadas() { return numPeticionesProcesadas; }
    @Override public List<String> getEventos() { return listaEventos; }

    /**
     * Bucle principal del servidor. Atiende peticiones hasta ser interrumpido.
     */
    @Override
    public void run() {
        numFallosAsignacion = 0;
        numPeticionesProcesadas = 0;

        listaEventos.add(Constantes.EventoGestor.INICIO.registrar());

        try {
            while (!Thread.currentThread().isInterrupted()) {
                Peticion peticion = obtenerPeticion();
                numPeticionesProcesadas++;
                listaEventos.add(Constantes.EventoGestor.PETICION_RECIBIDA.registrar(peticion.getId(), peticion.getTipo()));

                resolverPeticion(peticion);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            listaEventos.add(Constantes.EventoGestor.FIN.registrar(numPeticionesProcesadas, numFallosAsignacion));
        }
    }

    /**
     * Extrae una petición del buffer. Mantiene el hueco reservado
     * en caso de que necesite ser pospuesta.
     *
     * @return Petición extraída.
     */
    private Peticion obtenerPeticion() throws InterruptedException {
        semaforos.getPeticionesPendientes().acquire();
        semaforos.getMutexPeticiones().acquire();
        Peticion peticion = variablesCompartidas.getBufferPeticiones().removeFirst();
        semaforos.getMutexPeticiones().release();
        return peticion;
    }

    /**
     * Procesa la petición decidiendo si asignarla o posponerla.
     *
     * @param peticion Petición a procesar.
     */
    private void resolverPeticion(Peticion peticion) throws InterruptedException {
        int numMarcos = obtenerMarcosFisicos(peticion);

        if (peticion.getTipo() == Constantes.EstadoEjecucion.INICIO) {
            if (numMarcos != Constantes.MARCOS_INICIALES) {
                posponer(peticion);
            } else {
                asignarMarcos(peticion, numMarcos);
            }
        } else {
            asignarMarcos(peticion, numMarcos);
        }
    }

    /**
     * Comprueba e intenta reservar marcos físicos bajo exclusión mutua.
     *
     * @param peticion Petición en curso.
     * @return Número de marcos asignados (2 para inicio, 1 para ejecución, o 0 si falla).
     */
    private int obtenerMarcosFisicos(Peticion peticion) throws InterruptedException {
        semaforos.getMutexMemoria().acquire();
        int numMarcos = 0;

        if (peticion.getTipo() == Constantes.EstadoEjecucion.INICIO) {
            if (variablesCompartidas.getMarcosDisponibles() >= Constantes.MARCOS_INICIALES) {
                numMarcos = Constantes.MARCOS_INICIALES;
                variablesCompartidas.setMarcosDisponibles(variablesCompartidas.getMarcosDisponibles() - Constantes.MARCOS_INICIALES);
                variablesCompartidas.setMarcosProceso(peticion.getId(), Constantes.MARCOS_INICIALES);
                listaEventos.add(Constantes.EventoGestor.ASIGNACION_INICIO.registrar(peticion.getId(), numMarcos, variablesCompartidas.getMarcosDisponibles()));
            } else {
                numMarcos = 0;
                numFallosAsignacion++;
                listaEventos.add(Constantes.EventoGestor.POSPONER_INICIO.registrar(peticion.getId(), variablesCompartidas.getMarcosDisponibles()));
            }
        } else {
            int marcosAsignados = variablesCompartidas.getMarcosProceso(peticion.getId());
            if (variablesCompartidas.getMarcosDisponibles() > 0 && marcosAsignados < Constantes.MAX_MARCOS_POR_PROCESO) {
                variablesCompartidas.setMarcosDisponibles(variablesCompartidas.getMarcosDisponibles() - 1);
                numMarcos = 1;
                variablesCompartidas.setMarcosProceso(peticion.getId(), marcosAsignados + 1);
                listaEventos.add(Constantes.EventoGestor.ASIGNACION_MARCO.registrar(peticion.getId(), variablesCompartidas.getMarcosProceso(peticion.getId()), variablesCompartidas.getMarcosDisponibles()));
            } else {
                numMarcos = 0;
                numFallosAsignacion++;
                Constantes.MotivoFallo motivo = (variablesCompartidas.getMarcosDisponibles() == 0) ? Constantes.MotivoFallo.SIN_DISPONIBLES : Constantes.MotivoFallo.MAXIMO_ALCANZADO;
                listaEventos.add(Constantes.EventoGestor.SIN_MARCO.registrar(peticion.getId(), motivo));
            }
        }

        semaforos.getMutexMemoria().release();
        return numMarcos;
    }

    /**
     * Reinserta una petición de inicio en el buffer. Como el hueco fue reservado
     * en obtenerPeticion, no requiere hacer acquire de capacidad.
     *
     * @param peticion Petición a posponer.
     */
    private void posponer(Peticion peticion) throws InterruptedException {
        semaforos.getMutexPeticiones().acquire();
        variablesCompartidas.getBufferPeticiones().add(peticion);
        semaforos.getMutexPeticiones().release();
        semaforos.getPeticionesPendientes().release();
    }

    /**
     * Resuelve la petición definitivamente, liberando el hueco del buffer y
     * despertando al proceso.
     *
     * @param peticion Petición resuelta.
     * @param numMarcos Marcos otorgados.
     */
    private void asignarMarcos(Peticion peticion, int numMarcos) {
        semaforos.getHuecosBuffer().release();
        variablesCompartidas.setRespuesta(peticion.getId(), numMarcos);
        semaforos.getSemaforoRespuesta(peticion.getId()).release();
    }
}