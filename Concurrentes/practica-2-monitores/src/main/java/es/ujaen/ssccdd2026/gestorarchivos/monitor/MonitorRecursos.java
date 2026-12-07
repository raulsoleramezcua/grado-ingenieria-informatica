package es.ujaen.ssccdd2026.gestorarchivos.monitor;

import es.ujaen.ssccdd2026.gestorarchivos.Constantes;
import es.ujaen.ssccdd2026.gestorarchivos.datos.InterfaceMonitorRecursos;
import es.ujaen.ssccdd2026.gestorarchivos.datos.Peticion;

import java.util.*;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Esqueleto de la implementación del monitor de control de
 * recursos.
 *
 * <p>El alumno debe completar todos los métodos marcados
 * con {@code UnsupportedOperationException}, añadiendo las
 * estructuras de datos internas del algoritmo del banquero
 * (matrices {@code Max}, {@code Asignacion},
 * {@code Necesidad}, vector {@code Disponible}), las
 * variables de condición y la lógica de sincronización.</p>
 *
 * @see InterfaceMonitorRecursos
 */

/**
 * Implementación del monitor de control de recursos del sistema.
 *
 * <p>Esta clase actúa como el núcleo de sincronización entre los procesos cliente y
 * el Gestor de Archivos. Garantiza la exclusión mutua en el acceso a las estructuras
 * de datos compartidas mediante un {@link ReentrantLock} y proporciona sincronización
 * por condición mediante objetos {@link Condition}.</p>
 * * <p>Internamente mantiene el estado del sistema modelado para el Algoritmo del Banquero,
 * gestionando los recursos totales, disponibles, y las matrices de máximos, asignación
 * y necesidad de cada proceso.</p>
 *
 */
public class MonitorRecursos implements InterfaceMonitorRecursos {

    private final ReentrantLock lock;
    private final Condition condicionGestor;
    private final Map<Integer, Condition> condicionesProcesos;

    private final Queue<Peticion> colaPeticiones;
    private final Map<Integer, Peticion> peticionesPendientes;
    private final Map<Integer, Constantes.Resolucion> resolucionProceso;

    private final int[] total;
    private final int[] disponible;

    private final Map<Integer, int[]> maximos;
    private final Map<Integer, int[]> asignacion;
    private final Map<Integer, int[]> necesidad;
    private int procesosRegistrados;
    //Para que el gestor evalúe los procesos bloqueados
    private boolean estadoCambiado;

    /**
     * Construye un nuevo monitor inicializando las estructuras del sistema con la capacidad física especificada.
     *
     * @param totalRecursos Array con la cantidad total de cada tipo de recurso disponible en el sistema.
     * @throws IllegalArgumentException si el vector de recursos es nulo, está vacío o contiene valores negativos.
     */
    public MonitorRecursos(int[] totalRecursos) {
        // TODO: Implementar constructor

        if (totalRecursos == null || totalRecursos.length == 0) {
            throw new IllegalArgumentException("El vector de recursos totales no puede ser nulo ni vacío");
        }
        for (int r : totalRecursos) {
            if (r < 0) throw new IllegalArgumentException("El vector no puede contener componentes negativos");
        }

        this.total= Arrays.copyOf(totalRecursos,totalRecursos.length);
        this.disponible=Arrays.copyOf(totalRecursos,totalRecursos.length);

        lock=new ReentrantLock(true);
        condicionGestor= lock.newCondition();
        condicionesProcesos= new HashMap<>();
        colaPeticiones= new LinkedList<>();
        peticionesPendientes = new HashMap<>();
        resolucionProceso = new HashMap<>();
        maximos = new HashMap<>();
        asignacion = new HashMap<>();
        necesidad = new HashMap<>();
        procesosRegistrados=0;
        estadoCambiado=false;
    }

    // -----------------------------------------------------------
    // Métodos invocados por los procesos-cliente
    // -----------------------------------------------------------

    /**
     * Deposita una solicitud de registro en el monitor declarando el vector de máximos recursos
     * que el proceso podría llegar a necesitar, y bloquea al proceso hasta que el Gestor decida.
     *
     * @param proceso Identificador del proceso que solicita el registro.
     * @param maximos Vector con la necesidad máxima de cada recurso.
     * @return {@code true} si el proceso es aceptado, {@code false} si es rechazado.
     * @throws InterruptedException si el hilo es interrumpido mientras espera la resolución.
     */
    @Override
    public boolean registrar(
            int proceso, int[] maximos)
            throws InterruptedException {
        lock.lock();
        try{
            Condition nuevoCondition=lock.newCondition();
            condicionesProcesos.put(proceso,nuevoCondition);
            Peticion nuevaPeticion = Peticion.deRegistro(proceso, maximos);
            colaPeticiones.add(nuevaPeticion);
            peticionesPendientes.put(proceso,nuevaPeticion);

            //Despertamos al gestor para que nos atienda
            condicionGestor.signal();

            //Tenemos que mirar si nos responde el gestor(resume and exit)
            while (!resolucionProceso.containsKey(proceso)) {
                condicionesProcesos.get(proceso).await();
            }

            //Si salimos del bucle es porque el gestor ha respondido
            Constantes.Resolucion respuesta=resolucionProceso.remove(proceso);

            return respuesta== Constantes.Resolucion.ACEPTADO;
        }finally {
            lock.unlock();
        }
    }

    /**
     * Deposita una solicitud de recursos adicionales. El proceso queda a la espera de que el
     * Gestor la evalúe. Si no es un estado seguro, el proceso permanecerá bloqueado.
     *
     * @param proceso   Identificador del proceso solicitante.
     * @param solicitud Vector con la cantidad de recursos solicitados.
     * @throws IllegalArgumentException si el proceso no está registrado o solicita más de su necesidad declarada.
     * @throws InterruptedException si el hilo es interrumpido o si la solicitud es rechazada forzosamente por apagado.
     */
    @Override
    public void solicitarRecursos(
            int proceso, int[] solicitud)
            throws InterruptedException {
        lock.lock();
        try{
            //Comprobamos que el proceso esté registrado y que no pide más de lo que debe
            if (!necesidad.containsKey(proceso)) {
                throw new IllegalArgumentException("El proceso no está registrado");
            }
            int[] miNecesidad = necesidad.get(proceso);
            for (int i = 0; i < solicitud.length; i++) {
                if (solicitud[i] > miNecesidad[i]) {
                    throw new IllegalArgumentException("La solicitud excede la necesidad declarada");
                }
            }
            Peticion nuevaPeticion=Peticion.deSolicitud(proceso,solicitud);
            colaPeticiones.add(nuevaPeticion);
            peticionesPendientes.put(proceso,nuevaPeticion);
            condicionGestor.signal();
            while (!resolucionProceso.containsKey(proceso) ||
                    resolucionProceso.get(proceso) == Constantes.Resolucion.BLOQUEADA) {
                resolucionProceso.remove(proceso);

                condicionesProcesos.get(proceso).await();
            }

            Constantes.Resolucion res=resolucionProceso.remove(proceso);
            if (res == Constantes.Resolucion.RECHAZADO) {
                throw new InterruptedException("Solicitud rechazada forzosamente (Gestor apagándose)");
            }
        }finally {
            lock.unlock();
        }

    }

    /**
     * Libera una cantidad específica de recursos previamente asignados, devolviéndolos
     * al pool de recursos disponibles y notificando al Gestor para que reevalúe bloqueos.
     *
     * @param proceso    Identificador del proceso que libera los recursos.
     * @param liberacion Vector con la cantidad de recursos a liberar.
     */
    @Override
    public void liberarRecursos(
            int proceso, int[] liberacion) {
            lock.lock();
            try{
                int[] vAsignacion=asignacion.get(proceso);
                int[] vNecesidad=necesidad.get(proceso);
                for(int i=0;i<liberacion.length;i++){
                    vAsignacion[i]-=liberacion[i];
                    vNecesidad[i]+=liberacion[i];
                    disponible[i]+=liberacion[i];
                }
                estadoCambiado = true;
                condicionGestor.signal();
            }finally {
                lock.unlock();
            }
    }

    /**
     * Libera todos los recursos residuales del proceso, elimina sus registros de las
     * estructuras del banquero y lo da de baja del sistema, notificando al Gestor.
     *
     * @param proceso Identificador del proceso a dar de baja.
     */
    @Override
    public void darDeBaja(int proceso) {
        lock.lock();
        try{
            int[] vAsignado=asignacion.get(proceso);
            if(vAsignado!=null) {
                for (int i = 0; i < vAsignado.length; i++) {
                    disponible[i] += vAsignado[i];
                }
            }
            maximos.remove(proceso);
            asignacion.remove(proceso);
            necesidad.remove(proceso);
            condicionesProcesos.remove(proceso);
            resolucionProceso.remove(proceso);
            peticionesPendientes.remove(proceso);
            procesosRegistrados--;
            estadoCambiado = true;
            condicionGestor.signal();
            condicionGestor.signal();
        }finally {
            lock.unlock();
        }
    }

    // -----------------------------------------------------------
    // Métodos invocados por el Gestor de Archivos
    // -----------------------------------------------------------

    /**
     * Recoge la siguiente petición pendiente depositada por un proceso. Si no hay peticiones
     * ni cambios de estado, el Gestor se bloquea hasta que un proceso interactúe.
     *
     * @return Objeto {@link Peticion} con la información a evaluar, o {@code null} si
     * no hay peticiones nuevas pero el estado cambió (para forzar reevaluación).
     * @throws InterruptedException si el Gestor es interrumpido mientras espera.
     */
    @Override
    public Peticion obtenerPeticion()
            throws InterruptedException {
        lock.lock();
        try {
            //Mientras la cola de peticiones esté vacía, el gestor se echa a dormir
            while (colaPeticiones.isEmpty() && !estadoCambiado) {
                condicionGestor.await();
            }
            //Devolvemos null para que el Gestor reevalue a los bloqueados
            if (estadoCambiado && colaPeticiones.isEmpty()) {
                estadoCambiado = false;
                return null;
            }
            //Cuando sale del bucle,seguro que hay al menos una peticion.
            return colaPeticiones.poll();

        } finally {
            lock.unlock();
        }
    }

    /**
     * Comunica al proceso la decisión del Gestor tras evaluar su petición. Si la resolución
     * es favorable, actualiza permanentemente las estructuras del algoritmo del banquero.
     *
     * @param proceso    Identificador del proceso destinatario de la resolución.
     * @param resolucion Veredicto del Gestor (ACEPTADO, RECHAZADO, CONCEDIDA, BLOQUEADA).
     */
    @Override
    public void resolverPeticion(
            int proceso,
            Constantes.Resolucion resolucion) {
        lock.lock();
        try{
            Peticion peticion= peticionesPendientes.get(proceso);
            if(peticion==null){
                return;
            }
            if(resolucion==Constantes.Resolucion.ACEPTADO){
                maximos.put(proceso,peticion.datos());
                necesidad.put(proceso,peticion.datos());
                asignacion.put(proceso,new int[total.length]);
                procesosRegistrados++;
                peticionesPendientes.remove(proceso);
            } else if (resolucion==Constantes.Resolucion.CONCEDIDA) {
                int[] solicitud = peticion.datos();
                int[] vAsignacion = asignacion.get(proceso);
                int[] vNecesidad = necesidad.get(proceso);

                for (int i = 0; i < solicitud.length; i++) {
                    vAsignacion[i] += solicitud[i];
                    vNecesidad[i] -= solicitud[i];
                    disponible[i] -= solicitud[i];
                }
                peticionesPendientes.remove(proceso);
            } else if (resolucion==Constantes.Resolucion.RECHAZADO) {
                peticionesPendientes.remove(proceso);
            }
            resolucionProceso.put(proceso,resolucion);
            condicionesProcesos.get(proceso).signal();
        }finally {
            lock.unlock();
        }
    }

    // -----------------------------------------------------------
    // Métodos de inspección (para tests)
    // -----------------------------------------------------------

    /**
     * Obtiene una copia del vector de recursos actualmente disponibles en el sistema.
     * @return Array de enteros con los recursos libres.
     */
    @Override
    public int[] getDisponible() {
        lock.lock();
        try {
            return Arrays.copyOf(disponible, disponible.length);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Obtiene una copia del vector de recursos asignados a un proceso específico.
     * @param proceso Identificador del proceso.
     * @return Array de recursos asignados, o {@code null} si el proceso no está registrado.
     */
    @Override
    public int[] getAsignacion(int proceso) {
        lock.lock();
        try {
            int[] asig = asignacion.get(proceso);
            if (asig == null) {
                return null;
            } else {
                return Arrays.copyOf(asig, asig.length);
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * Obtiene una copia del vector de necesidad restante de un proceso específico.
     * @param proceso Identificador del proceso.
     * @return Array de necesidades, o {@code null} si el proceso no está registrado.
     */
    @Override
    public int[] getNecesidad(int proceso) {
        lock.lock();
        try {
            int[] nec = necesidad.get(proceso);
            if(nec==null){
                return null;
            }else{
                return Arrays.copyOf(nec,nec.length);
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * Calcula la suma total de los recursos que están siendo retenidos por todos los procesos activos.
     * @return Array con el total asignado de cada tipo de recurso en el sistema.
     */
    @Override
    public int[] getAsignacionTotal() {
        lock.lock();
        try {
            int[] totalAsignado = new int[total.length];

            for (int[] asigProceso : asignacion.values()) {
                for (int i = 0; i < asigProceso.length; i++) {
                    totalAsignado[i] += asigProceso[i];
                }
            }
            return totalAsignado;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Obtiene el número total de procesos que han sido aceptados y están operando en el sistema.
     * @return Número de procesos registrados.
     */
    @Override
    public int getNumProcesosRegistrados() {
        lock.lock();
        try {
            return procesosRegistrados;
        } finally {
            lock.unlock();
        }
    }
}
