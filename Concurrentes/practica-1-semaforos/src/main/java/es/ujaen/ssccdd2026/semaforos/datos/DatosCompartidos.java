package es.ujaen.ssccdd2026.semaforos.datos;

import es.ujaen.ssccdd2026.semaforos.Constantes;

import java.util.ArrayList;

/**
 * Contenedor de las variables compartidas de la simulación de gestión
 * de memoria.
 *
 * Esta clase agrupa exclusivamente las variables del problema que son
 * accedidas por más de un hilo y que, por tanto, necesitan protección
 * frente a accesos concurrentes. Es un contenedor puro: solo ofrece
 * métodos {@code get} y {@code set} para acceder a los datos, sin
 * incluir ninguna lógica de sincronización, de negocio, ni de
 * manipulación de las estructuras.
 *
 * <h2>Criterio de acceso</h2>
 *
 * Las variables de tipos primitivos ({@code int}) se exponen mediante
 * parejas {@code get}/{@code set}. Las variables de tipo clase
 * ({@code ArrayList}) se exponen únicamente mediante {@code get},
 * que devuelve la referencia directa a la estructura. Es
 * responsabilidad del alumno manipular correctamente cada estructura
 * (añadir, extraer, consultar tamaño) y proteger cada acceso con los
 * semáforos adecuados.
 *
 * <h2>Ausencia deliberada de sincronización</h2>
 *
 * Ningún método de esta clase adquiere ni libera semáforos, monitores
 * ni ningún otro mecanismo de sincronización. Los métodos leen y
 * escriben los datos <strong>sin protección</strong>. La
 * responsabilidad de proteger cada acceso recae en el código que
 * invoca estos métodos, utilizando los semáforos definidos por el
 * alumno.
 *
 * <h2>Separación de responsabilidades</h2>
 *
 * La clase {@code DatosCompartidos} contiene las variables del
 * <em>problema</em>. Los semáforos son parte de la <em>solución</em>.
 * El alumno debe crear clases contenedoras propias para agrupar los
 * semáforos que necesite, siguiendo el mismo patrón de diseño:
 * atributos con métodos {@code get} para acceder a ellos. Por ejemplo:
 *
 * <pre>{@code
 * public class Semaforos {
 *
 *     private final Semaphore mutex;
 *     private final Semaphore[] respuestaLista;
 *     // ... demás semáforos según el diseño
 *
 *     public Semaforos(int maxProcesos) {
 *         mutex = new Semaphore(1);
 *         respuestaLista = new Semaphore[maxProcesos];
 *         for (int i = 0; i < maxProcesos; i++) {
 *             respuestaLista[i] = new Semaphore(0);
 *         }
 *         // ...
 *     }
 *
 *     public Semaphore getMutex() { return mutex; }
 *     public Semaphore getRespuestaLista(int id) { return respuestaLista[id]; }
 *     // ...
 * }
 * }</pre>
 *
 * <h2>La lista de eventos no está aquí</h2>
 *
 * La lista de eventos ({@code CopyOnWriteArrayList<String>}) es una
 * estructura thread-safe por diseño de la biblioteca estándar de Java
 * y no necesita protección con semáforos. Por esta razón, no forma
 * parte de este contenedor. La lista de eventos se crea y se pasa
 * como referencia independiente a los procesos que la necesitan, y
 * cada proceso la expone a través del método {@code getEventos()} de
 * su interfaz.
 */
public class DatosCompartidos implements Constantes {

    // ---------------------------------------------------------------
    // Variables compartidas
    // ---------------------------------------------------------------

    /* VARIABLE COMPARTIDA — Buffer FIFO de peticiones al gestor
     * de memoria.
     * Los Procesos depositan peticiones al final (producen); el
     * Gestor las extrae desde el principio (consume) y puede
     * reinsertar las que no pudo resolver.
     * Protegida por los semáforos que el alumno defina; todo acceso
     * (add, remove, size) debe realizarse dentro de la sección
     * crítica correspondiente. */
    private final ArrayList<Peticion> bufferPeticiones;

    /* VARIABLE COMPARTIDA — Número de marcos físicos libres en el
     * sistema.
     * Leída y escrita por el Gestor al resolver peticiones de inicio
     * y de ejecución; los Procesos no acceden directamente a ella.
     * Protegida por los semáforos que el alumno defina; su valor se
     * lee y modifica únicamente dentro de la sección crítica. */
    private int marcosDisponibles;

    /* VARIABLE COMPARTIDA — Resultado de la última petición resuelta
     * para cada proceso, indexado por identificador.
     * Escrita por el Gestor tras resolver una petición; leída por
     * el Proceso correspondiente para conocer el resultado.
     * Valores: 2 (inicio exitoso), 1 (marco adicional asignado),
     * 0 (sin marco, el proceso debe reemplazar por FIFO).
     * Protegida por los semáforos que el alumno defina; la escritura
     * del Gestor y la lectura del Proceso se coordinan mediante
     * señalización. */
    private final int[] respuestaPeticion;

    /* VARIABLE COMPARTIDA — Marcos físicos asignados a cada proceso,
     * indexado por identificador.
     * Leída y escrita por el Gestor al asignar marcos o verificar
     * el límite MAX_MARCOS_POR_PROCESO; actualizada también al
     * liberar marcos cuando un proceso finaliza.
     * Protegida por los semáforos que el alumno defina; todo acceso
     * se realiza dentro de la sección crítica. */
    private final int[] marcosPorProceso;

    /** Número máximo de procesos que puede gestionar el sistema. */
    private final int maxProcesos;

    // ===============================================================
    // Constructor
    // ===============================================================

    /**
     * Crea un contenedor con las variables compartidas inicializadas
     * según el estado inicial del sistema: todos los marcos físicos
     * disponibles, arrays a cero, y buffer vacío.
     *
     * @param maxProcesos número máximo de procesos que el sistema
     *                    puede crear durante la simulación; determina
     *                    el tamaño de los arrays indexados por proceso
     * @throws IllegalArgumentException si maxProcesos es menor o
     *                                  igual a cero
     */
    public DatosCompartidos(int maxProcesos) {
        if (maxProcesos <= 0) {
            throw new IllegalArgumentException(
                    "El número máximo de procesos debe ser positivo: "
                            + maxProcesos);
        }

        this.maxProcesos = maxProcesos;
        this.bufferPeticiones = new ArrayList<>();
        this.marcosDisponibles = TOTAL_MARCOS_FISICOS;
        this.respuestaPeticion = new int[maxProcesos];
        this.marcosPorProceso = new int[maxProcesos];
    }

    // ===============================================================
    // Buffer de peticiones (tipo clase → solo get)
    // ===============================================================

    /**
     * Devuelve la referencia directa al buffer de peticiones.
     * El alumno es responsable de manipularlo correctamente
     * ({@code add}, {@code remove}, {@code size}, etc.) y de
     * proteger cada acceso con los semáforos adecuados.
     *
     * @return referencia al buffer (nunca null)
     */
    public ArrayList<Peticion> getBufferPeticiones() {
        return bufferPeticiones;
    }

    // ===============================================================
    // Marcos disponibles (tipo primitivo → get y set)
    // ===============================================================

    /**
     * Devuelve el número de marcos físicos actualmente libres.
     *
     * @return marcos disponibles
     */
    public int getMarcosDisponibles() {
        return marcosDisponibles;
    }

    /**
     * Establece el número de marcos físicos libres.
     *
     * @param marcosDisponibles nuevo valor
     */
    public void setMarcosDisponibles(int marcosDisponibles) {
        this.marcosDisponibles = marcosDisponibles;
    }

    // ===============================================================
    // Respuesta a peticiones (tipo primitivo → get y set por índice)
    // ===============================================================

    /**
     * Devuelve el resultado de la última petición resuelta para
     * el proceso indicado.
     *
     * @param idProceso identificador del proceso
     * @return resultado: 2 (inicio OK), 1 (marco asignado),
     *         0 (sin marco)
     */
    public int getRespuesta(int idProceso) {
        return respuestaPeticion[idProceso];
    }

    /**
     * Establece el resultado de una petición para el proceso indicado.
     *
     * @param idProceso identificador del proceso
     * @param valor     resultado a comunicar
     */
    public void setRespuesta(int idProceso, int valor) {
        respuestaPeticion[idProceso] = valor;
    }

    // ===============================================================
    // Marcos por proceso (tipo primitivo → get y set por índice)
    // ===============================================================

    /**
     * Devuelve el número de marcos físicos actualmente asignados
     * al proceso indicado.
     *
     * @param idProceso identificador del proceso
     * @return marcos asignados al proceso
     */
    public int getMarcosProceso(int idProceso) {
        return marcosPorProceso[idProceso];
    }

    /**
     * Establece el número de marcos físicos asignados al proceso
     * indicado.
     *
     * @param idProceso identificador del proceso
     * @param marcos    nuevo valor
     */
    public void setMarcosProceso(int idProceso, int marcos) {
        marcosPorProceso[idProceso] = marcos;
    }

    // ===============================================================
    // Dimensión (solo lectura)
    // ===============================================================

    /**
     * Devuelve el número máximo de procesos que puede gestionar
     * el sistema.
     *
     * @return número máximo de procesos
     */
    public int getMaxProcesos() {
        return maxProcesos;
    }
}
