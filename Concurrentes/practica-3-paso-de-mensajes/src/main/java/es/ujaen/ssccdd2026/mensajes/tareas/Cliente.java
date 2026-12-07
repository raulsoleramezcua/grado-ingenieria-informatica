package es.ujaen.ssccdd2026.mensajes.tareas;

import es.ujaen.ssccdd2026.mensajes.Constantes;

import java.util.List;

/**
 * Interfaz que define el contrato de un cliente {@code ProcesoUsuario}
 * de la simulación.
 *
 * Un cliente simula un proceso de usuario que durante su vida genera
 * peticiones de E/S, las publica en el buzón de prioridad
 * correspondiente y queda bloqueado en su buzón privado de respuestas
 * hasta recibir la respuesta del ServidorES. Su ciclo de vida
 * (generar → enviar → esperar respuesta → esperar entre peticiones)
 * está descrito en el README principal y debe coincidir con el
 * pseudocódigo de la Sección 3.1 del análisis y diseño del equipo.
 *
 * La clase que implemente esta interfaz debe registrar todos los
 * eventos significativos de su ejecución en su lista local de eventos,
 * utilizando los formatos definidos en {@link Constantes.EventoCliente}.
 * Esta lista sustituye completamente a la salida por consola: ningún
 * cliente debe escribir en {@code System.out} ni {@code System.err}.
 *
 * Cada cliente gestiona su propia {@code javax.jms.Connection} y su
 * propia {@code javax.jms.Session}; ninguna de las dos se comparte
 * con los demás procesos.
 */
public interface Cliente extends Runnable {

    // ---------------------------------------------------------------
    // Métodos factoría
    // ---------------------------------------------------------------

    /**
     * Crea un cliente que generará un número aleatorio de peticiones
     * en el rango {@code [MIN_PETICIONES_CLIENTE, MAX_PETICIONES_CLIENTE]}.
     *
     * @param id           identificador único del cliente (>= 0)
     * @param urlBroker    URL del intermediario JMS (no nula ni vacía)
     * @param factorTiempo factor de escala temporal (> 0; 1.0 = tiempo real)
     * @return nueva instancia de Cliente
     * @throws IllegalArgumentException si los parámetros son inválidos
     */
    static Cliente crear(int id, String urlBroker, double factorTiempo) {
        return new TareaCliente(id, urlBroker, factorTiempo);
    }

    /**
     * Crea un cliente que generará exactamente {@code numPeticiones}
     * peticiones, útil para tests deterministas.
     *
     * @param id            identificador único del cliente (>= 0)
     * @param urlBroker     URL del intermediario JMS (no nula ni vacía)
     * @param factorTiempo  factor de escala temporal (> 0)
     * @param numPeticiones número exacto de peticiones a generar (> 0)
     * @return nueva instancia de Cliente
     * @throws IllegalArgumentException si los parámetros son inválidos
     */
    static Cliente crear(int id, String urlBroker, double factorTiempo,
                         int numPeticiones) {
        return new TareaCliente(id, urlBroker, factorTiempo, numPeticiones);
    }

    // ---------------------------------------------------------------
    // Métodos del contrato
    // ---------------------------------------------------------------

    /**
     * Indica si el cliente llegó a ejecutar su método {@code run()}.
     * Un cliente cancelado antes de arrancar (por ejemplo, mediante
     * {@code Future.cancel(true)} antes de que el executor inicie su
     * ejecución) devuelve {@code false}.
     *
     * @return {@code true} si {@code run()} se ejecutó al menos
     *         parcialmente
     */
    boolean haEjecutado();

    /**
     * Devuelve el identificador único del cliente.
     *
     * @return identificador (entero no negativo)
     */
    int getId();

    /**
     * Devuelve el número total de peticiones que este cliente debe
     * generar durante su vida. Se determina al crear el cliente y
     * permanece constante.
     *
     * @return peticiones objetivo
     */
    int getPeticionesObjetivo();

    /**
     * Devuelve el número de peticiones que este cliente ha publicado
     * hasta el momento en el buzón de prioridad correspondiente.
     * Comienza en 0 y al terminar la ejecución debe coincidir con
     * {@link #getPeticionesObjetivo()}.
     *
     * @return peticiones enviadas
     */
    int getPeticionesEnviadas();

    /**
     * Devuelve el número de respuestas que este cliente ha recibido
     * por su buzón privado. Comienza en 0 y al terminar la ejecución
     * debe coincidir con {@link #getPeticionesEnviadas()}.
     *
     * @return respuestas recibidas
     */
    int getRespuestasRecibidas();

    /**
     * Devuelve el número de respuestas recibidas marcadas como
     * vencidas por el ServidorES.
     *
     * @return respuestas vencidas
     */
    int getRespuestasVencidas();

    /**
     * Devuelve la lista local de eventos que este cliente ha
     * registrado durante su ejecución. La lista debe ser una
     * {@code CopyOnWriteArrayList} para soportar lectura concurrente
     * desde los tests mientras el cliente sigue activo.
     *
     * @return lista de eventos del cliente (nunca null)
     */
    List<String> getEventos();
}
