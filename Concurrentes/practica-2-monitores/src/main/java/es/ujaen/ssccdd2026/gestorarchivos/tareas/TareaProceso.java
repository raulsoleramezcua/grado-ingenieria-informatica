package es.ujaen.ssccdd2026.gestorarchivos.tareas;

import es.ujaen.ssccdd2026.gestorarchivos.Constantes;
import es.ujaen.ssccdd2026.gestorarchivos.datos.InterfaceMonitorRecursos;
import es.ujaen.ssccdd2026.gestorarchivos.datos.Peticion;
import es.ujaen.ssccdd2026.gestorarchivos.datos.Proceso;

import java.security.InvalidParameterException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Esqueleto de la implementación del proceso de la
 * simulación (tarea concurrente).
 *
 * <p>El alumno debe completar todos los métodos marcados
 * con {@code UnsupportedOperationException} e implementar
 * el ciclo de vida completo en {@link #run()}.</p>
 */

public class TareaProceso implements Proceso {

    int id;
    InterfaceMonitorRecursos monitor;
    int[] maximos;
    int numSolicitudes;
    CopyOnWriteArrayList<String> eventos;
    double factorTiempo;
    int[][] secuenciaSolicitudes;
    int[][] secuenciaLiberaciones;
    int solicitudesCompletadas;
    boolean aceptado;
    volatile boolean ejecutado;

    //Para que no se pase de lo que necesita
    int[] asignacionActual;
    int[] necesidadActual;

    /**
     * Construye un proceso en modo <b>aleatorio</b>.
     * En este modo, las solicitudes y liberaciones de recursos se generan de forma
     * pseudoaleatoria dentro de los límites válidos definidos por sus máximos.
     *
     * @param id Identificador único del proceso.
     * @param monitor Referencia al monitor central de recursos.
     * @param maximos Vector declarando la cantidad máxima que necesitará de cada recurso.
     * @param numSolicitudes Número de ciclos de trabajo que realizará si es aceptado.
     * @param eventos Lista concurrente para la traza de eventos.
     * @param factorTiempo Multiplicador para escalar el tiempo de simulación de trabajo.
     * @throws IllegalArgumentException si algún parámetro es nulo, negativo o inválido.
     */
    public TareaProceso(
            int id,
            InterfaceMonitorRecursos monitor,
            int[] maximos,
            int numSolicitudes,
            CopyOnWriteArrayList<String> eventos,
            double factorTiempo) {
        // TODO: Implementar constructor (modo aleatorio)
        if(monitor==null||maximos==null||eventos==null||numSolicitudes<=0||factorTiempo<=0.0){
            throw new IllegalArgumentException("Parámetros no correctos");
        }else{
            this.id=id;
            this.monitor=monitor;
            this.maximos=maximos;
            this.numSolicitudes=numSolicitudes;
            this.eventos=eventos;
            this.factorTiempo=factorTiempo;
            solicitudesCompletadas=0;
            aceptado=false;
            ejecutado=false;
            this.secuenciaSolicitudes=null;
            this.secuenciaLiberaciones=null;
            this.asignacionActual = new int[maximos.length];
            this.necesidadActual = new int[maximos.length];
            for (int i = 0; i < maximos.length; i++) {
                this.necesidadActual[i] = maximos[i];
            }
        }
    }

    /**
     * Construye un proceso en modo <b>determinista</b>.
     * En este modo, el proceso consumirá las matrices exactas de solicitudes y liberaciones
     * proporcionadas, ideal para pruebas unitarias de escenarios específicos.
     *
     * @param id Identificador único del proceso.
     * @param monitor Referencia al monitor central de recursos.
     * @param maximos Vector declarando la cantidad máxima que necesitará de cada recurso.
     * @param numSolicitudes Número de ciclos de trabajo.
     * @param secuenciaSolicitudes Matriz con los vectores exactos a solicitar en cada ciclo.
     * @param secuenciaLiberaciones Matriz con los vectores exactos a liberar en cada ciclo.
     * @param eventos Lista concurrente para la traza de eventos.
     * @param factorTiempo Multiplicador temporal.
     * @throws IllegalArgumentException si algún parámetro es nulo, negativo o inválido.
     */
    public TareaProceso(
            int id,
            InterfaceMonitorRecursos monitor,
            int[] maximos,
            int numSolicitudes,
            int[][] secuenciaSolicitudes,
            int[][] secuenciaLiberaciones,
            CopyOnWriteArrayList<String> eventos,
            double factorTiempo) {
        // TODO: Implementar constructor (modo determinista)
        if(monitor==null||maximos==null||numSolicitudes<=0||secuenciaSolicitudes==null||secuenciaLiberaciones==null||eventos==null||factorTiempo<=0){
            throw new IllegalArgumentException("Parámetros no correctos");
        }else{
            this.id=id;
            this.monitor=monitor;
            this.maximos=maximos;
            this.numSolicitudes=numSolicitudes;
            this.eventos=eventos;
            this.factorTiempo=factorTiempo;
            solicitudesCompletadas=0;
            aceptado=false;
            ejecutado=false;
            this.secuenciaSolicitudes=secuenciaSolicitudes;
            this.secuenciaLiberaciones=secuenciaLiberaciones;
            this.asignacionActual = new int[maximos.length];
            this.necesidadActual = new int[maximos.length];
            for (int i = 0; i < maximos.length; i++) {
                this.necesidadActual[i] = maximos[i];
            }
        }
    }

    /**
     * Método principal de ejecución del hilo del proceso.
     * Orquesta las fases de inicio, trabajo y finalización. También maneja interrupciones
     * abruptas (ej: apagado del sistema) garantizando la baja limpia del monitor.
     */
    @Override
    public void run() {
        // TODO: Implementar ciclo de vida del proceso
        ejecutado=true;
        try {
            faseInicio();
            if(aceptado) {
                faseTrabajo();
                faseFinalizacion();
            }
        } catch (InterruptedException e) {
            if(aceptado){
                monitor.darDeBaja(id);
            }
            Thread.currentThread().interrupt();
        }finally {
            eventos.add(Constantes.EventoProceso.FIN.registrar(id,solicitudesCompletadas,aceptado));
        }
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public int[] getMaximos() {
        return maximos;
    }

    @Override
    public int getNumSolicitudes() {
        return numSolicitudes;
    }

    @Override
    public int getSolicitudesCompletadas() {
        return solicitudesCompletadas;
    }

    @Override
    public boolean isAceptado() {
        return aceptado;
    }

    @Override
    public boolean haEjecutado() {
        return ejecutado;
    }

    @Override
    public List<String> getEventos() {
        return eventos;
    }

    /**
     * Fase 1: El proceso intenta registrarse en el monitor declarando sus máximos.
     * Si el Gestor lo rechaza, el proceso no pasará a la fase de trabajo.
     * @throws InterruptedException si el hilo es interrumpido durante la espera de resolución.
     */
    private void faseInicio() throws InterruptedException {
        eventos.add(Constantes.EventoProceso.REGISTRO.registrar(id,Peticion.deRegistro(id,maximos).datosComoTexto()));
        boolean resultado=monitor.registrar(id,maximos);
        if(!resultado){
            eventos.add(Constantes.EventoProceso.RECHAZADO.registrar(id));
        }else{
            aceptado=true;
            eventos.add(Constantes.EventoProceso.ACEPTADO.registrar(id));
        }
    }

    /**
     * Fase 2: Ejecuta en bucle las solicitudes de recursos, simulaciones de trabajo
     * con tiempos de espera, y posteriores liberaciones parciales o totales.
     * @throws InterruptedException si el hilo es interrumpido mientras espera recursos o trabaja.
     */
    private void faseTrabajo() throws InterruptedException {
        for(int i=0;i<numSolicitudes;i++){
            int[] solicitudActual=generarSolicitud(i);;

            eventos.add(Constantes.EventoProceso.SOLICITUD.registrar(id,Peticion.deSolicitud(id,solicitudActual).datosComoTexto()));
            monitor.solicitarRecursos(id,solicitudActual);

            //Ya se me han concedido los recursos

            actualizarEstructuras1(solicitudActual);
            eventos.add(Constantes.EventoProceso.ACCESO_CONCEDIDO.registrar(id,Peticion.deSolicitud(id,asignacionActual).datosComoTexto()));

            long tiempo= (long) (Constantes.aleatorioEntre(Constantes.MIN_TIEMPO_TRABAJO_SEG,Constantes.MAX_TIEMPO_TRABAJO_SEG)*factorTiempo);
            Thread.sleep(tiempo);

            //Liberamos recursos
            int[] liberacionActual = liberarSolicitud(i);
            eventos.add(Constantes.EventoProceso.LIBERACION.registrar(id,Peticion.deSolicitud(id,liberacionActual).datosComoTexto()));
            monitor.liberarRecursos(id,liberacionActual);

            actualizarEstructuras2(liberacionActual);
            solicitudesCompletadas++;
        }
    }

    /**
     * Fase 3: Concluye la participación del proceso, retirando cualquier asignación
     * residual y borrando su historial en el monitor.
     */
    private void faseFinalizacion(){
        monitor.darDeBaja(id);
        eventos.add(Constantes.EventoProceso.BAJA.registrar(id));
    }

    /**
     * Genera un vector de solicitud extrayéndolo de la matriz determinista o
     * generándolo de forma aleatoria (limitado por su necesidad actual).
     */
    private int[] generarSolicitud(int i){
        if (secuenciaSolicitudes != null) {
            return secuenciaSolicitudes[i];
        } else {
            int[] solicitud = new int[maximos.length];
            for (int j = 0; j < maximos.length; j++) {
                solicitud[j] = Constantes.aleatorioEntre(0, necesidadActual[j]);
            }
            return solicitud;
        }
    }

    /**
     * Genera un vector de liberación extrayéndolo de la matriz determinista o
     * generándolo de forma aleatoria (limitado por su asignación actual).
     */
    private int[] liberarSolicitud(int i) {
        if (secuenciaLiberaciones != null) {
            return secuenciaLiberaciones[i];
        } else {
            int[] liberacion = new int[maximos.length];
            for (int j = 0; j < maximos.length; j++) {
                liberacion[j] = Constantes.aleatorioEntre(0, asignacionActual[j]);
            }
            return liberacion;
        }
    }

    /**
     * Actualiza el estado local del proceso tras obtener recursos.
     * @param solicitudActual Array de recursos concedidos.
     */
    void actualizarEstructuras1(int[] solicitudActual){
        for(int j=0;j<maximos.length;j++){
            asignacionActual[j]+=solicitudActual[j];
            necesidadActual[j]-=solicitudActual[j];
        }

    }

    /**
     * Actualiza el estado local del proceso tras liberar recursos.
     * @param liberacionActual Array de recursos devueltos.
     */
    void actualizarEstructuras2(int[] liberacionActual){
        for(int j=0;j<maximos.length;j++){
            asignacionActual[j]-=liberacionActual[j];
            necesidadActual[j]+=liberacionActual[j];
        }
    }
}
