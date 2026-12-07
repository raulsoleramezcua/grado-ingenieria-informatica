package es.ujaen.ssccdd2026.semaforos;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Constantes simbólicas, tipos enumerados y formatos de evento de la
 * simulación de gestión de memoria.
 *
 * Esta interfaz centraliza todos los valores numéricos del problema,
 * los tipos enumerados que los procesos utilizan para comunicarse,
 * y los formatos normalizados de los eventos que se registran durante
 * la simulación.
 *
 * Las clases que participan en la simulación pueden implementar esta
 * interfaz para acceder directamente a las constantes, enumerados y
 * eventos, o bien referenciarlos de forma cualificada
 * ({@code Constantes.TOTAL_MARCOS_FISICOS},
 * {@code Constantes.EstadoEjecucion.INICIO},
 * {@code Constantes.EventoProceso.FALLO_PAGINA}).
 *
 * Además, proporciona un método de utilidad para la generación de
 * números aleatorios en un rango, basado en {@link ThreadLocalRandom}
 * para garantizar un uso seguro desde múltiples hilos sin contención.
 */
public interface Constantes {

    // ---------------------------------------------------------------
    // Marcos de memoria
    // ---------------------------------------------------------------

    /** Número total de marcos de página físicos del sistema. */
    int TOTAL_MARCOS_FISICOS = 30;

    /** Número de marcos físicos que se asignan a un proceso al iniciar. */
    int MARCOS_INICIALES = 2;

    /** Número máximo de marcos físicos que un proceso puede tener
     *  asignados simultáneamente. */
    int MAX_MARCOS_POR_PROCESO = 4;

    /** Número mínimo de marcos lógicos que un proceso puede necesitar. */
    int MIN_MARCOS_LOGICOS = 4;

    /** Número máximo de marcos lógicos que un proceso puede necesitar. */
    int MAX_MARCOS_LOGICOS = 8;

    // ---------------------------------------------------------------
    // Ciclos de ejecución de los procesos
    // ---------------------------------------------------------------

    /** Número mínimo de ciclos de ejecución de un proceso. */
    int MIN_CICLOS_EJECUCION = 8;

    /** Número máximo de ciclos de ejecución de un proceso. */
    int MAX_CICLOS_EJECUCION = 12;

    /** Duración mínima de un ciclo de ejecución, en segundos. */
    int MIN_TIEMPO_CICLO_SEG = 3;

    /** Duración máxima de un ciclo de ejecución, en segundos. */
    int MAX_TIEMPO_CICLO_SEG = 5;

    // ---------------------------------------------------------------
    // Creación de procesos y duración de la simulación
    // ---------------------------------------------------------------

    /** Intervalo mínimo entre la creación de dos procesos consecutivos,
     *  en segundos. */
    int MIN_TIEMPO_CREACION_SEG = 1;

    /** Intervalo máximo entre la creación de dos procesos consecutivos,
     *  en segundos. */
    int MAX_TIEMPO_CREACION_SEG = 3;

    /** Duración total de la simulación, en segundos (4 minutos). */
    int DURACION_SIMULACION_SEG = 240;

    int NUM_PROCESOS=5;

    // ---------------------------------------------------------------
    // Buffer de peticiones
    // ---------------------------------------------------------------

    /** Capacidad máxima del buffer de peticiones compartido. */
    int CAPACIDAD_BUFFER = 5;

    // ---------------------------------------------------------------
    // Tipos enumerados del dominio
    // ---------------------------------------------------------------

    /**
     * Tipo de petición que un proceso envía al gestor de memoria.
     *
     * Distingue las dos situaciones en las que un proceso necesita
     * comunicarse con el gestor: al iniciar su ejecución (necesita
     * sus marcos iniciales) y durante la ejecución (ha sufrido un
     * fallo de página y necesita cargar un marco lógico).
     *
     * Se utiliza como atributo de la clase {@code Peticion} para
     * que el gestor determine cómo resolver cada petición que
     * extrae del buffer.
     */
    enum EstadoEjecucion {

        /**
         * El proceso solicita iniciar su ejecución.
         * El gestor debe asignarle {@link #MARCOS_INICIALES} marcos
         * físicos si hay suficientes disponibles, o posponer la
         * petición reinsertándola en el buffer en caso contrario.
         */
        INICIO,

        /**
         * El proceso ha sufrido un fallo de página durante su ejecución.
         * El gestor evalúa si puede asignarle un marco físico adicional
         * (hay marcos disponibles y el proceso no ha alcanzado
         * {@link #MAX_MARCOS_POR_PROCESO}), o bien le indica que debe
         * reemplazar su marco más antiguo (política FIFO).
         */
        EJECUCION
    }

    /**
     * Motivo por el que el gestor de memoria no puede asignar un marco
     * físico adicional a un proceso durante su ejecución.
     *
     * Cuando un proceso sufre un fallo de página, el gestor puede no
     * ser capaz de asignarle un marco físico nuevo. Este enumerado
     * identifica la causa concreta, que se registra en el evento
     * {@link EventoGestor#SIN_MARCO} para facilitar la trazabilidad
     * y verificación del sistema.
     *
     * En ambos casos, el proceso deberá reemplazar su marco más
     * antiguo por el nuevo marco solicitado (política FIFO).
     */
    enum MotivoFallo {

        /**
         * No quedan marcos físicos libres en el sistema.
         * Todos los {@link #TOTAL_MARCOS_FISICOS} marcos están
         * asignados a procesos activos.
         */
        SIN_DISPONIBLES,

        /**
         * El proceso ya tiene asignado el número máximo de marcos
         * físicos permitido ({@link #MAX_MARCOS_POR_PROCESO}).
         * Aunque haya marcos libres en el sistema, no se le puede
         * asignar uno más.
         */
        MAXIMO_ALCANZADO
    }

    // ---------------------------------------------------------------
    // Formatos de evento — Proceso
    // ---------------------------------------------------------------

    /**
     * Formatos normalizados de los eventos que registra cada proceso
     * durante su ciclo de vida.
     *
     * Cada constante contiene la cadena de formato con marcadores
     * {@code %d} y {@code %s} que el alumno debe completar con los
     * valores concretos mediante el método {@link #registrar}.
     *
     * <p><strong>Uso típico:</strong></p>
     * <pre>{@code
     * // Registrar un fallo de página del proceso 3 en el marco lógico 5
     * datos.registrarEvento(
     *     EventoProceso.FALLO_PAGINA.registrar(3, 5)
     * );
     *
     * // Resultado: "[PROCESO-3] FALLO_PAGINA: marco_logico=5"
     * }</pre>
     *
     * <p><strong>Uso en tests:</strong></p>
     * <pre>{@code
     * // Buscar todos los fallos de página del proceso 3
     * long fallos = eventos.stream()
     *     .filter(e -> e.contains(EventoProceso.FALLO_PAGINA.patron(3)))
     *     .count();
     *
     * // Buscar cualquier evento FALLO_PAGINA de cualquier proceso
     * long totalFallos = eventos.stream()
     *     .filter(e -> e.contains(EventoProceso.FALLO_PAGINA.name()))
     *     .count();
     * }</pre>
     */
    enum EventoProceso {

        /** Solicitud de inicio: el proceso pide al gestor sus marcos
         *  iniciales.
         *  <p>Parámetros: idProceso, marcosLogicos</p> */
        SOLICITUD_INICIO("[PROCESO-%d] SOLICITUD_INICIO: marcos_logicos=%d"),

        /** El gestor ha asignado los marcos iniciales y el proceso
         *  comienza su ejecución.
         *  <p>Parámetros: idProceso, marcosIniciales</p> */
        INICIO("[PROCESO-%d] INICIO: marcos_iniciales=%d"),

        /** El proceso completa un ciclo de ejecución.
         *  <p>Parámetros: idProceso, numeroCiclo, marcoLogico</p> */
        CICLO("[PROCESO-%d] CICLO: numero=%d, marco_logico=%d"),

        /** El proceso accede a un marco lógico que no está en memoria.
         *  <p>Parámetros: idProceso, marcoLogico</p> */
        FALLO_PAGINA("[PROCESO-%d] FALLO_PAGINA: marco_logico=%d"),

        /** El gestor ha asignado un marco nuevo al proceso.
         *  <p>Parámetros: idProceso, marcoLogico, marcosEnMemoria</p> */
        MARCO_ASIGNADO("[PROCESO-%d] MARCO_ASIGNADO: marco_logico=%d, marcos_en_memoria=%d"),

        /** El proceso reemplaza su marco más antiguo (FIFO).
         *  <p>Parámetros: idProceso, marcoNuevo, marcoAntiguo,
         *  marcosEnMemoria</p> */
        MARCO_REEMPLAZADO("[PROCESO-%d] MARCO_REEMPLAZADO: nuevo=%d, antiguo=%d, marcos_en_memoria=%d"),

        /** El proceso finaliza su ejecución (salida final).
         *  <p>Parámetros: idProceso, ciclosCompletados, fallosPagina,
         *  marcosLiberados</p> */
        FIN("[PROCESO-%d] FIN: ciclos=%d, fallos_pagina=%d, marcos_liberados=%d");

        private final String formato;

        EventoProceso(String formato) {
            this.formato = formato;
        }

        /**
         * Genera la cadena de evento completa sustituyendo los
         * marcadores de formato por los valores proporcionados.
         *
         * @param args valores a insertar en el formato, en el orden
         *             indicado en la documentación de cada constante
         *             (el primero es siempre el idProceso)
         * @return cadena de evento lista para registrar
         */
        public String registrar(Object... args) {
            return String.format(formato, args);
        }

        /**
         * Devuelve un patrón de búsqueda para filtrar eventos de este
         * tipo generados por un proceso concreto. Útil en los tests
         * para contar o localizar eventos de un proceso específico.
         *
         * @param idProceso identificador del proceso
         * @return patrón, por ejemplo {@code "[PROCESO-3] FALLO_PAGINA"}
         */
        public String patron(int idProceso) {
            return String.format("[PROCESO-%d] %s", idProceso, name());
        }
    }

    // ---------------------------------------------------------------
    // Formatos de evento — Gestor de memoria
    // ---------------------------------------------------------------

    /**
     * Formatos normalizados de los eventos que registra el gestor de
     * memoria durante su ejecución.
     *
     * <p><strong>Uso típico:</strong></p>
     * <pre>{@code
     * datos.registrarEvento(
     *     EventoGestor.PETICION_RECIBIDA.registrar(idProceso, tipo)
     * );
     * }</pre>
     *
     * <p><strong>Uso en tests:</strong></p>
     * <pre>{@code
     * long peticiones = eventos.stream()
     *     .filter(e -> e.contains(EventoGestor.PETICION_RECIBIDA.patron()))
     *     .count();
     * }</pre>
     */
    enum EventoGestor {

        /** El gestor inicia su ejecución.
         *  <p>Sin parámetros.</p> */
        INICIO("[GESTOR] INICIO"),

        /** El gestor extrae una petición del buffer.
         *  <p>Parámetros: idProceso, tipoPeticion
         *  ({@link EstadoEjecucion})</p> */
        PETICION_RECIBIDA("[GESTOR] PETICION_RECIBIDA: proceso=%d, tipo=%s"),

        /** Asignación exitosa de marcos iniciales a un proceso.
         *  <p>Parámetros: idProceso, marcosAsignados,
         *  marcosDisponibles</p> */
        ASIGNACION_INICIO("[GESTOR] ASIGNACION_INICIO: proceso=%d, marcos=%d, marcos_disponibles=%d"),
        /** Petición de inicio pospuesta por falta de marcos.
         *  <p>Parámetros: idProceso, marcosDisponibles</p> */
        POSPONER_INICIO("[GESTOR] POSPONER_INICIO: proceso=%d, marcos_disponibles=%d"),

        /** Asignación de un marco adicional durante ejecución.
         *  <p>Parámetros: idProceso, marcosProceso,
         *  marcosDisponibles</p> */
        ASIGNACION_MARCO("[GESTOR] ASIGNACION_MARCO: proceso=%d, marcos_proceso=%d, marcos_disponibles=%d"),

        /** No se pudo asignar un marco adicional.
         *  <p>Parámetros: idProceso, motivo
         *  ({@link MotivoFallo})</p> */
        SIN_MARCO("[GESTOR] SIN_MARCO: proceso=%d, motivo=%s"),

        /** El gestor finaliza su ejecución (salida final).
         *  <p>Parámetros: peticionesProcesadas,
         *  fallosAsignacion</p> */
        FIN("[GESTOR] FIN: peticiones=%d, fallos_asignacion=%d");

        private final String formato;

        EventoGestor(String formato) {
            this.formato = formato;
        }

        /**
         * Genera la cadena de evento completa sustituyendo los
         * marcadores de formato por los valores proporcionados.
         *
         * @param args valores a insertar en el formato, en el orden
         *             indicado en la documentación de cada constante
         * @return cadena de evento lista para registrar
         */
        public String registrar(Object... args) {
            return String.format(formato, args);
        }

        /**
         * Devuelve un patrón de búsqueda para filtrar eventos de este
         * tipo. Útil en los tests para contar o localizar eventos
         * del gestor.
         *
         * @return patrón, por ejemplo {@code "[GESTOR] PETICION_RECIBIDA"}
         */
        public String patron() {
            return "[GESTOR] " + name();
        }
    }

    // ---------------------------------------------------------------
    // Formatos de evento — Proceso sistema
    // ---------------------------------------------------------------

    /**
     * Formatos normalizados de los eventos que registra el proceso
     * sistema durante la simulación.
     *
     * <p><strong>Uso típico:</strong></p>
     * <pre>{@code
     * datos.registrarEvento(
     *     EventoSistema.NUEVO_PROCESO.registrar(id, marcosLogicos)
     * );
     * }</pre>
     *
     * <p><strong>Uso en tests:</strong></p>
     * <pre>{@code
     * long creados = eventos.stream()
     *     .filter(e -> e.contains(EventoSistema.NUEVO_PROCESO.patron()))
     *     .count();
     * }</pre>
     */
    enum EventoSistema {

        /** El proceso sistema inicia la simulación.
         *  <p>Parámetros: marcosFisicos</p> */
        INICIO("[SISTEMA] INICIO: marcos_fisicos=%d"),

        /** Se crea un nuevo proceso en la simulación.
         *  <p>Parámetros: idProceso, marcosLogicos</p> */
        NUEVO_PROCESO("[SISTEMA] NUEVO_PROCESO: id=%d, marcos_logicos=%d"),

        /** El proceso sistema inicia la finalización ordenada.
         *  <p>Sin parámetros.</p> */
        FINALIZACION_INICIADA("[SISTEMA] FINALIZACION_INICIADA"),

        /** El proceso sistema finaliza (salida final).
         *  <p>Parámetros: procesosCreados</p> */
        FIN("[SISTEMA] FIN: procesos_creados=%d");

        private final String formato;

        EventoSistema(String formato) {
            this.formato = formato;
        }

        /**
         * Genera la cadena de evento completa sustituyendo los
         * marcadores de formato por los valores proporcionados.
         *
         * @param args valores a insertar en el formato, en el orden
         *             indicado en la documentación de cada constante
         * @return cadena de evento lista para registrar
         */
        public String registrar(Object... args) {
            return String.format(formato, args);
        }

        /**
         * Devuelve un patrón de búsqueda para filtrar eventos de este
         * tipo. Útil en los tests para contar o localizar eventos
         * del proceso sistema.
         *
         * @return patrón, por ejemplo {@code "[SISTEMA] NUEVO_PROCESO"}
         */
        public String patron() {
            return "[SISTEMA] " + name();
        }
    }

    // ---------------------------------------------------------------
    // Generador de números aleatorios
    // ---------------------------------------------------------------

    /**
     * Genera un entero aleatorio en el rango [min, max] (ambos inclusive).
     *
     * Utiliza {@link ThreadLocalRandom}, que es seguro para su uso
     * concurrente desde múltiples hilos sin necesidad de sincronización
     * externa ni contención entre hilos.
     *
     * @param min límite inferior del rango (inclusive)
     * @param max límite superior del rango (inclusive)
     * @return un entero aleatorio en [min, max]
     * @throws IllegalArgumentException si min > max
     */
    static int aleatorioEntre(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException(
                "min (" + min + ") no puede ser mayor que max (" + max + ")");
        }
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }
}
