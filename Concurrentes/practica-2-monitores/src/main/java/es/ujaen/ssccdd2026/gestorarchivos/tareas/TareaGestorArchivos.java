package es.ujaen.ssccdd2026.gestorarchivos.tareas;

import es.ujaen.ssccdd2026.gestorarchivos.Constantes;
import es.ujaen.ssccdd2026.gestorarchivos.datos.GestorArchivos;
import es.ujaen.ssccdd2026.gestorarchivos.datos.InterfaceMonitorRecursos;
import es.ujaen.ssccdd2026.gestorarchivos.datos.Peticion;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Esqueleto de la implementación del Gestor de Archivos
 * (tarea concurrente).
 *
 * <p>El alumno debe completar todos los métodos marcados
 * con {@code UnsupportedOperationException} e implementar
 * la lógica del algoritmo del banquero en
 * {@link #run()}.</p>
 */

/**
 * Implementación del Gestor de Archivos como una tarea concurrente (hilo servidor).
 *
 * <p>Esta clase representa el sistema operativo que actúa como administrador único de
 * los recursos. Se encarga de extraer peticiones del monitor pasivo y evaluarlas
 * aplicando el <b>Algoritmo del Banquero de Dijkstra</b> para garantizar que el sistema
 * nunca entre en un estado de interbloqueo (deadlock).</p>
 */
public class TareaGestorArchivos implements GestorArchivos {

    private final InterfaceMonitorRecursos monitor;
    private final CopyOnWriteArrayList<String> eventos;

    private int procesosAtendidos;
    private int solicitudesEvaluadas;

    private boolean ultimoEstadoSeguro;
    private List<Integer> ultimaSecuenciaSegura;

    private final List<Integer> procesosActivos;
    private final List<Peticion> procesosBloqueados;


    /**
     * Construye una nueva tarea del Gestor de Archivos.
     *
     * @param monitor Monitor de recursos compartido que ejerce como buzón de comunicación.
     * @param eventos Lista concurrente donde se registrará la traza de actividad del Gestor.
     * @throws IllegalArgumentException si el monitor o la lista de eventos son nulos.
     */
    public TareaGestorArchivos(
            InterfaceMonitorRecursos monitor,
            CopyOnWriteArrayList<String> eventos) {
        // TODO: Implementar constructor
        if (monitor == null || eventos == null) {
            throw new IllegalArgumentException("El monitor y la lista de eventos no pueden ser nulos");
        }
        this.monitor = monitor;
        this.eventos = eventos;
        ultimoEstadoSeguro=true;
        ultimaSecuenciaSegura=new ArrayList<>();
        procesosAtendidos=0;
        solicitudesEvaluadas=0;
        procesosActivos = new ArrayList<>();
        procesosBloqueados=new ArrayList<>();
    }

    /**
     * Ciclo de vida principal del Gestor.
     * Mantiene un bucle infinito atendiendo peticiones del monitor hasta que el hilo
     * recibe una señal de interrupción, momento en el que procede a un apagado ordenado.
     */
    @Override
    public void run() {
        // TODO: Implementar bucle del Gestor
        int[] recursosIniciales = monitor.getDisponible();
        String texto = Arrays.toString(recursosIniciales).replace("[", "{").replace("]", "}");
        eventos.add(Constantes.EventoGestor.INICIO.registrar(texto));

        try{
            while(!Thread.currentThread().isInterrupted()){
                Peticion peticion = monitor.obtenerPeticion();
                if (peticion != null) {
                    if (peticion.tipo() == Constantes.TipoPeticion.REGISTRO) {
                        procesosAtendidos++;
                        evaluarRegistro(peticion);
                    } else if (peticion.tipo() == Constantes.TipoPeticion.SOLICITUD_RECURSOS) {
                        solicitudesEvaluadas++;
                        evaluarSolicitud(peticion);
                    }
                }
                reevaluarBloqueados();
            }
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
            vaciarColaYApagar();
        }finally {
            eventos.add(Constantes.EventoGestor.FIN.registrar(procesosAtendidos,solicitudesEvaluadas));
        }
    }

    /**
     * Realiza el control de admisión de un proceso nuevo ("Filtro anti-avariciosos" y seguridad).
     *
     * @param peticion Petición de tipo REGISTRO que contiene los máximos del proceso.
     */
    private void evaluarRegistro(Peticion peticion) {
        int id = peticion.proceso();
        int[] maximos = peticion.datos();

        int[] total = monitor.getDisponible();
        sumarVectores(total, monitor.getAsignacionTotal());

        if (!esMenorOIgual(maximos, total)) {
            monitor.resolverPeticion(id, Constantes.Resolucion.RECHAZADO);
            eventos.add(Constantes.EventoGestor.PROCESO_RECHAZADO.registrar(id));
            return;
        }
        procesosActivos.add(id);

        if (comprobarSeguridad(id, maximos,true)) {
            monitor.resolverPeticion(id, Constantes.Resolucion.ACEPTADO);
            eventos.add(Constantes.EventoGestor.PROCESO_REGISTRADO.registrar(id,monitor.getNumProcesosRegistrados()));
        } else {
            procesosActivos.remove((Integer) id);
            monitor.resolverPeticion(id, Constantes.Resolucion.RECHAZADO);
            eventos.add(Constantes.EventoGestor.PROCESO_RECHAZADO.registrar(id));
        }
    }

    /**
     * Evalúa si una solicitud de recursos puede concederse inmediatamente sin comprometer
     * la seguridad del sistema. Si no es segura, la bloquea.
     *
     * @param peticion Petición de tipo SOLICITUD_RECURSOS con el vector demandado.
     */
    private void evaluarSolicitud(Peticion peticion) {
        int id = peticion.proceso();
        int[] solicitud = peticion.datos();

        if (comprobarSeguridad(id, solicitud,false)) {
            monitor.resolverPeticion(id, Constantes.Resolucion.CONCEDIDA);
            eventos.add(Constantes.EventoGestor.SOLICITUD_EVALUADA.registrar(id,Constantes.Resolucion.CONCEDIDA));
        } else {
            monitor.resolverPeticion(id, Constantes.Resolucion.BLOQUEADA);
            eventos.add(Constantes.EventoGestor.SOLICITUD_EVALUADA.registrar(id,Constantes.Resolucion.BLOQUEADA));

            //Lo añadimos a una lista de bloqueados nuestra para acordarnos de revisarlo luego
            if (!procesosBloqueados.contains(peticion)) {
                procesosBloqueados.add(peticion);
            }
        }
    }

    /**
     * Extrae todos los procesos bloqueados e intenta volver a evaluar sus solicitudes
     * en base al estado actual de los recursos disponibles.
     */
    private void reevaluarBloqueados() {
        List<Peticion> aReevaluar = new ArrayList<>(procesosBloqueados);
        procesosBloqueados.clear(); // Vaciamos la original

        for (Peticion p : aReevaluar) {
            //Si vuelve a fallar, evaluarSolicitud lo meterá de nuevo en la lista
            evaluarSolicitud(p);
        }
    }

    /**
     * Procedimiento de apagado de emergencia.
     * Fuerza el rechazo de todas las peticiones encoladas y bloqueadas para obligar a
     * los procesos a finalizar limpiamente y devolver los recursos al monitor.
     */
    private void vaciarColaYApagar() {
        // Si quedan peticiones en la cola normal, las sacamos y rechazamos
        Peticion p;
        try {
            while ((p = monitor.obtenerPeticion()) != null) {
                monitor.resolverPeticion(p.proceso(), Constantes.Resolucion.RECHAZADO);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // A los que estaban bloqueados esperando recursos, les forzamos a terminar
        for (Peticion pet : procesosBloqueados) {
            monitor.resolverPeticion(pet.proceso(), Constantes.Resolucion.RECHAZADO);
        }
        procesosBloqueados.clear();
    }

    /**
     * Implementación central del Algoritmo del Banquero de Dijkstra.
     * Simula la asignación de la petición proporcionada y busca una secuencia segura
     * en la que todos los procesos activos podrían terminar.
     *
     * @param idProcesoSimulado Identificador del proceso que hace la petición.
     * @param peticionSimulada  Vector con los datos de la petición a simular.
     * @param esRegistro        Indica si se simula un nuevo registro o una solicitud de recursos.
     * @return {@code true} si existe una secuencia segura tras la simulación, {@code false} en caso contrario.
     */
    private boolean comprobarSeguridad(int idProcesoSimulado, int[] peticionSimulada, boolean esRegistro) {
        int[] trabajo = monitor.getDisponible();

        if (!esRegistro && peticionSimulada != null) {
            restarVectores(trabajo, peticionSimulada);
        }

        List<Integer> pendientes = new ArrayList<>(procesosActivos);
        List<Integer> secuencia = new ArrayList<>();
        boolean huboProgreso = true;

        while (huboProgreso && !pendientes.isEmpty()) {
            huboProgreso = false;
            for (int i = 0; i < pendientes.size(); i++) {
                int id = pendientes.get(i);

                int[] necesidad = monitor.getNecesidad(id);
                int[] asignacion = monitor.getAsignacion(id);
                if (necesidad == null) {
                    if (esRegistro && id == idProcesoSimulado) {
                        //Es un proceso nuevo intentando entrar, le damos sus datos simulados
                        necesidad = Arrays.copyOf(peticionSimulada, peticionSimulada.length);
                        asignacion = new int[necesidad.length];
                    } else {
                        procesosActivos.remove((Integer) id);
                        pendientes.remove(i);
                        huboProgreso = true;
                        break;
                    }
                }
                else if (!esRegistro && peticionSimulada != null && id == idProcesoSimulado) {
                    necesidad = Arrays.copyOf(necesidad, necesidad.length);
                    restarVectores(necesidad, peticionSimulada);

                    asignacion = Arrays.copyOf(asignacion, asignacion.length);
                    sumarVectores(asignacion, peticionSimulada);
                }
                if (esMenorOIgual(necesidad, trabajo)) {
                    sumarVectores(trabajo, asignacion);

                    secuencia.add(id);
                    pendientes.remove(i);
                    huboProgreso = true;
                    break;
                }
            }
        }

        if (pendientes.isEmpty()) {
            ultimoEstadoSeguro = true;
            ultimaSecuenciaSegura = secuencia;
            String seqStr = ultimaSecuenciaSegura.toString().replace("[", "{").replace("]", "}");
            eventos.add(Constantes.EventoGestor.ESTADO_SEGURO.registrar(seqStr));
            return true;
        } else {
            ultimoEstadoSeguro = false;
            ultimaSecuenciaSegura.clear();
            return false;
        }
    }

    @Override
    public int getProcesosAtendidos() {
        return procesosAtendidos;
    }

    @Override
    public int getSolicitudesEvaluadas() {
        return solicitudesEvaluadas;
    }

    @Override
    public boolean esEstadoSeguro() {
        return ultimoEstadoSeguro;
    }

    @Override
    public List<Integer> getSecuenciaSegura() {
        return ultimaSecuenciaSegura;
    }

    @Override
    public List<String> getEventos() {
        return eventos;
    }

    /**
     * Comprueba si el vector de petición es menor o igual al disponible en todas sus dimensiones.
     */
    private boolean esMenorOIgual(int[] peticion, int[] disponible) {
        for (int i = 0; i < peticion.length; i++) {
            if (peticion[i] > disponible[i]) return false;
        }
        return true;
    }

    /** Suma el origen al destino componente a componente. */
    private void sumarVectores(int[] destino, int[] origen) {
        for (int i = 0; i < destino.length; i++) {
            destino[i] += origen[i];
        }
    }

    /** Resta el origen al destino componente a componente. */
    private void restarVectores(int[] destino, int[] origen) {
        for (int i = 0; i < destino.length; i++) {
            destino[i] -= origen[i];
        }
    }
}
