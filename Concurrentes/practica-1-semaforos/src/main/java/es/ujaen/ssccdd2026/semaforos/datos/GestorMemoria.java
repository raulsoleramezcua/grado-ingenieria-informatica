package es.ujaen.ssccdd2026.semaforos.datos;

import es.ujaen.ssccdd2026.semaforos.tareas.TareaGestorMemoria;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Interfaz que define el contrato del gestor de memoria de la simulación.
 *
 * El gestor de memoria es un proceso dedicado que atiende las peticiones
 * de los procesos de forma secuencial. Opera como un servidor que extrae
 * peticiones del buffer compartido y las resuelve según las reglas de
 * asignación de marcos descritas en el enunciado.
 *
 * La clase que implemente esta interfaz debe registrar todos los eventos
 * significativos de su ejecución en la lista de eventos compartida,
 * utilizando los enumerados de formato definidos en Constantes
 * (EventoGestor). Esta lista sustituye completamente a la salida
 * por consola: el gestor no debe escribir en System.out ni System.err.
 *
 * El gestor debe poder finalizarse limpiamente mediante interrupción
 * del hilo, registrando su evento FIN con el resumen de su actividad
 * (peticiones procesadas y fallos de asignación).
 */
public interface GestorMemoria extends Runnable {

    // ---------------------------------------------------------------
    // Método factoría
    // ---------------------------------------------------------------

    /**
     * Crea un gestor de memoria con las referencias compartidas.
     *
     * @param datos     contenedor de variables compartidas
     * @param semaforos contenedor de semáforos
     * @param eventos   lista de eventos compartida
     * @return nueva instancia de GestorMemoria
     * @throws IllegalArgumentException si algún parámetro es null
     */
    static GestorMemoria crear(DatosCompartidos datos,
                               Semaforos semaforos,
                               CopyOnWriteArrayList<String> eventos) {
        // TODO: sustituir por new TareaGestorMemoria(...)
        return new TareaGestorMemoria(datos, semaforos, eventos);
    }

    // ---------------------------------------------------------------
    // Métodos del contrato
    // ---------------------------------------------------------------

    /**
     * Devuelve el número de fallos de asignación acumulados.
     * Un fallo de asignación se produce cuando el gestor no puede
     * satisfacer completamente una petición de marcos: bien porque
     * no hay marcos disponibles para una petición de inicio, bien
     * porque no puede asignar un marco adicional durante la ejecución
     * (por falta de marcos disponibles o porque el proceso ha alcanzado
     * el máximo de 4 marcos).
     *
     * @return número de fallos de asignación
     */
    int getFallosAsignacion();

    /**
     * Devuelve el número total de peticiones procesadas por el gestor.
     * Incluye tanto peticiones de inicio como peticiones de carga de
     * marco, independientemente de si se resolvieron con éxito o no.
     * Debe coincidir con el número de eventos PETICION_RECIBIDA
     * registrados en la lista de eventos.
     *
     * @return número de peticiones procesadas
     */
    int getPeticionesProcesadas();

    /**
     * Devuelve la referencia a la lista de eventos compartida del sistema.
     * Es la misma lista compartida por todos los procesos, el gestor y
     * el proceso sistema. Se utiliza como sustituto completo de la
     * salida por consola: todos los mensajes que el gestor generaría
     * por pantalla se registran en esta lista mediante los enumerados
     * de formato de Constantes.
     *
     * @return lista de eventos compartida (nunca null)
     */
    List<String> getEventos();
}
