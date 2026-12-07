package es.ujaen.ssccdd2026.semaforos.datos;

import es.ujaen.ssccdd2026.semaforos.Constantes;
import es.ujaen.ssccdd2026.semaforos.Constantes.EstadoEjecucion;

/**
 * Representa una petición que un proceso envía al gestor de memoria
 * a través del buffer de peticiones compartido.
 *
 * Cada petición identifica al proceso que la origina y el tipo de
 * operación solicitada. Es un objeto inmutable: una vez creada, sus
 * atributos no pueden modificarse.
 *
 * Los dos tipos de petición posibles son:
 * <ul>
 *   <li>{@link EstadoEjecucion#INICIO}: el proceso solicita comenzar
 *       su ejecución y necesita que se le asignen
 *       {@link Constantes#MARCOS_INICIALES} marcos físicos.</li>
 *   <li>{@link EstadoEjecucion#EJECUCION}: el proceso ha sufrido un
 *       fallo de página durante su ejecución y solicita la carga de
 *       un marco lógico.</li>
 * </ul>
 */
public class Peticion {

    /** Identificador del proceso que realiza la petición. */
    private final int idProceso;

    /** Tipo de la petición. */
    private final EstadoEjecucion tipoPeticion;

    /**
     * Crea una nueva petición.
     *
     * @param idProceso    identificador del proceso (debe ser >= 0)
     * @param tipoPeticion tipo de la petición (no puede ser null)
     * @throws IllegalArgumentException si idProceso es negativo
     *                                  o tipoPeticion es null
     */
    public Peticion(int idProceso, EstadoEjecucion tipoPeticion) {
        if (idProceso < 0) {
            throw new IllegalArgumentException(
                    "El identificador del proceso no puede ser negativo: "
                            + idProceso);
        }
        if (tipoPeticion == null) {
            throw new IllegalArgumentException(
                    "El tipo de petición no puede ser null");
        }
        this.idProceso = idProceso;
        this.tipoPeticion = tipoPeticion;
    }

    /**
     * Devuelve el identificador del proceso que originó la petición.
     *
     * @return identificador del proceso (>= 0)
     */
    public int getId() {
        return idProceso;
    }

    /**
     * Devuelve el tipo de la petición.
     *
     * @return tipo de la petición (nunca null)
     */
    public EstadoEjecucion getTipo() {
        return tipoPeticion;
    }

    @Override
    public String toString() {
        return "Peticion{proceso=" + idProceso + ", tipo=" + tipoPeticion + "}";
    }
}
