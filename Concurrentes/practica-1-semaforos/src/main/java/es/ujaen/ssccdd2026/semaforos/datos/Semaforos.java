package es.ujaen.ssccdd2026.semaforos.datos;

import es.ujaen.ssccdd2026.semaforos.Constantes;

import java.util.ArrayList;
import java.util.concurrent.Semaphore;

/**
 * Contenedor de los semáforos necesarios para la sincronización de la
 * simulación de gestión de memoria.
 *
 * El alumno debe declarar los atributos, los métodos de acceso y
 * completar el constructor inicializando cada semáforo con el valor
 * inicial adecuado según el diseño de referencia.
 *
 * @author Pedro J. Sanchez
 */
public class Semaforos implements Constantes {
    private Semaphore mutexPeticiones;
    private Semaphore peticionesPendientes;
    private Semaphore huecosBuffer;
    private ArrayList<Semaphore> semRespuesta;
    private Semaphore mutexMemoria;

    /**
     * Crea el contenedor con todos los semáforos inicializados según
     * los valores definidos en el diseño de referencia.
     *
     * @param maxProcesos número máximo de procesos que puede crear
     *                    el sistema; determina el tamaño de las
     *                    estructuras de señalización individual
     * @throws IllegalArgumentException si maxProcesos es menor o
     *                                  igual a cero
     */
    public Semaforos(int maxProcesos) {
        if (maxProcesos <= 0) {
            throw new IllegalArgumentException(
                    "El número máximo de procesos debe ser positivo: "
                            + maxProcesos);
        }

        // TODO: declarar los atributos e inicializar los semáforos
        //       según el diseño de referencia

        this.mutexPeticiones=new Semaphore(1);
        this.peticionesPendientes =new Semaphore(0);
        this.huecosBuffer =new Semaphore(CAPACIDAD_BUFFER);
        this.semRespuesta=new ArrayList<>(NUM_PROCESOS);
        for(int i=0;i<NUM_PROCESOS;i++){
            semRespuesta.add(new Semaphore(0));
        }
        this.mutexMemoria=new Semaphore(1);
    }

    public Semaphore getMutexPeticiones() {
        return mutexPeticiones;
    }

    public Semaphore getPeticionesPendientes() {
        return peticionesPendientes;
    }

    public Semaphore getHuecosBuffer() {
        return huecosBuffer;
    }

    public Semaphore getSemaforoRespuesta(int i) {
        return semRespuesta.get(i);
    }

    public ArrayList<Semaphore> getSemRespuesta() {
        return semRespuesta;
    }

    public Semaphore getMutexMemoria() {
        return mutexMemoria;
    }
}
