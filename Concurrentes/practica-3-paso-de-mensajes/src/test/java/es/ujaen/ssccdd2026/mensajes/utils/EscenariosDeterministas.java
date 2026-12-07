package es.ujaen.ssccdd2026.mensajes.utils;

import es.ujaen.ssccdd2026.mensajes.Constantes;
import es.ujaen.ssccdd2026.mensajes.Constantes.Operacion;
import es.ujaen.ssccdd2026.mensajes.Constantes.Prioridad;
import es.ujaen.ssccdd2026.mensajes.Constantes.Recurso;
import es.ujaen.ssccdd2026.mensajes.Constantes.TipoMensaje;
import es.ujaen.ssccdd2026.mensajes.datos.Peticion;
import es.ujaen.ssccdd2026.mensajes.datos.Respuesta;
import es.ujaen.ssccdd2026.mensajes.tareas.Cliente;
import es.ujaen.ssccdd2026.mensajes.tareas.GestorDisco;
import es.ujaen.ssccdd2026.mensajes.tareas.GestorImpresora;
import es.ujaen.ssccdd2026.mensajes.tareas.GestorRed;
import es.ujaen.ssccdd2026.mensajes.tareas.Servidor;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Catálogo de escenarios deterministas para construir tareas y datos
 * de prueba con valores fijos y reproducibles.
 *
 * Esta utilidad cumple dos objetivos pedagógicos:
 *
 * <ol>
 *   <li>Permitir al alumno escribir <strong>tests deterministas</strong>
 *       sobre sus implementaciones de {@code TareaXxx} sin tener que
 *       recordar valores numéricos exactos en cada test ni sortear
 *       configuraciones de forma manual.</li>
 *   <li>Servir como vocabulario común con la batería de evaluación del
 *       profesor: los escenarios documentados aquí son los mismos sobre
 *       los que se construyen los tests del Bloque 2 y de la rama
 *       determinista del Bloque 4.</li>
 * </ol>
 *
 * <h2>Por qué hay varias variantes por rol</h2>
 *
 * El catálogo expone, para cada tipo de tarea, <strong>varios
 * escenarios alternativos</strong> (no uno solo). Esto evita que el
 * alumno pueda cebar su implementación a un único caso fijo: la
 * batería de evaluación elige el escenario concreto que se ejecuta y
 * varía entre repeticiones. La implementación correcta debe superar
 * todos los escenarios del enumerado correspondiente, no solamente
 * uno.
 *
 * La clase es de uso exclusivo en {@code src/test/java}, no forma
 * parte del código entregable y no debe ser modificada por el equipo:
 * añadir o cambiar escenarios rompería la equivalencia entre los
 * tests propios y los del profesor.
 */
public final class EscenariosDeterministas {

    private EscenariosDeterministas() {
        // utilidad estática — no instanciable
    }

    // =================================================================
    // 1. ESCENARIOS DE CONFIGURACIÓN DE TAREAS
    // =================================================================

    /**
     * Carga de trabajo de un proceso {@code Cliente}: número fijo de
     * peticiones que el cliente publicará durante su ejecución. Permite
     * al test deterministar el número exacto de eventos
     * {@code PETICION_ENVIADA} y {@code RESPUESTA_RECIBIDA} que debe
     * producir el cliente.
     */
    public enum CargaCliente {
        /** Una sola petición — útil para depurar paso a paso. */
        UNITARIA(1),
        /** Carga muy ligera (2 peticiones). */
        MINIMA(2),
        /** Carga ligera (3 peticiones). */
        LIGERA(3),
        /** Carga reducida (5 peticiones). */
        REDUCIDA(5),
        /** Carga media (10 peticiones). */
        MEDIA(10),
        /** Carga amplia (15 peticiones, equivalente a {@code MIN_PETICIONES_CLIENTE}). */
        AMPLIA(Constantes.MIN_PETICIONES_CLIENTE),
        /** Carga máxima del enunciado (20 peticiones). */
        MAXIMA(Constantes.MAX_PETICIONES_CLIENTE);

        private final int numPeticiones;

        CargaCliente(int numPeticiones) {
            this.numPeticiones = numPeticiones;
        }

        public int numPeticiones() {
            return numPeticiones;
        }
    }

    /**
     * Aforo (concurrencia interna) del proceso {@code GestorRed}.
     * Determina cuántas peticiones puede procesar simultáneamente.
     * Permite al test verificar que la cuota declarada se respeta en
     * cualquier instante.
     */
    public enum AforoRed {
        /** Aforo K = 1: procesamiento estrictamente serie. */
        SERIE(1),
        /** Aforo K = 2: el del escenario por defecto. */
        DUAL(2),
        /** Aforo K = 3. */
        TRIPLE(3),
        /** Aforo K = 4. */
        MEDIA(4),
        /** Aforo K = 6. */
        ELEVADA(6),
        /** Aforo K = 8: concurrencia amplia para tests de carga. */
        AMPLIA(8);

        private final int kConexiones;

        AforoRed(int kConexiones) {
            this.kConexiones = kConexiones;
        }

        public int kConexiones() {
            return kConexiones;
        }
    }

    // -----------------------------------------------------------------
    // Construcción de tareas con un escenario predefinido
    // -----------------------------------------------------------------

    /**
     * Construye un cliente con la carga de trabajo predefinida indicada.
     */
    public static Cliente crearCliente(String urlBroker, int idCliente,
                                       double factorTiempo, CargaCliente carga) {
        return Cliente.crear(idCliente, urlBroker, factorTiempo,
                carga.numPeticiones());
    }

    /**
     * Construye un servidor con el factor de tiempo indicado. El
     * ServidorES no tiene parámetros de carga adicionales.
     */
    public static Servidor crearServidor(String urlBroker, double factorTiempo) {
        return Servidor.crear(urlBroker, factorTiempo);
    }

    /**
     * Construye un gestor de disco. La concurrencia interna entre
     * lecturas y la exclusión con escrituras es estructural y no se
     * parametriza: queda determinada por el orden de las peticiones
     * que el test inyecta en {@code colaRecursoDisco()}.
     */
    public static GestorDisco crearGestorDisco(String urlBroker, double factorTiempo) {
        return GestorDisco.crear(urlBroker, factorTiempo);
    }

    /**
     * Construye un gestor de impresora. El procesamiento es FIFO y
     * serie por construcción.
     */
    public static GestorImpresora crearGestorImpresora(String urlBroker,
                                                       double factorTiempo) {
        return GestorImpresora.crear(urlBroker, factorTiempo);
    }

    /**
     * Construye un gestor de red con el aforo predefinido indicado.
     */
    public static GestorRed crearGestorRed(String urlBroker, double factorTiempo,
                                           AforoRed aforo) {
        return GestorRed.crear(urlBroker, factorTiempo, aforo.kConexiones());
    }

    // =================================================================
    // 2. DATASETS DE PETICIONES PARA EL ServidorES
    // =================================================================

    /**
     * Variantes deterministas del flujo de peticiones que el test del
     * ServidorES inyecta en los buzones de prioridad para verificar
     * la política anti-inanición. Cada variante produce un orden
     * esperado distinto de eventos {@code PETICION_ENRUTADA} y, en su
     * caso, {@code PETICION_PROMOCIONADA}.
     */
    public enum EscenarioServidor {
        /** 3 ALTA + 3 NORMAL + 3 BAJA, una por recurso. */
        EQUILIBRADO,
        /** 8 ALTA + 1 NORMAL + 1 BAJA — la prioridad alta domina. */
        ALTA_DOMINANTE,
        /** 1 ALTA + 8 NORMAL + 1 BAJA — la prioridad normal domina. */
        NORMAL_DOMINANTE,
        /** 1 ALTA + 1 NORMAL + 8 BAJA — la prioridad baja domina. */
        BAJA_DOMINANTE,
        /** 10 ALTA + 1 BAJA — verifica promoción de la BAJA. */
        ANTI_INANICION_ALTA,
        /** 10 NORMAL + 1 BAJA — verifica promoción de la BAJA bajo carga NORMAL. */
        ANTI_INANICION_NORMAL,
        /** Alternancia ALTA, NORMAL, BAJA × 3 — orden estricto por turnos. */
        ALTERNADO_TRES,
        /** Llegada acompasada: 6 ALTA seguidas, luego 6 BAJA. */
        BLOQUES_SEPARADOS
    }

    /**
     * Devuelve la secuencia de peticiones asociada al escenario
     * indicado. Las peticiones llevan identificadores correlativos
     * a partir de {@code idPeticionInicial} y se atribuyen al
     * cliente {@code idCliente}.
     */
    public static List<Peticion> peticionesServidor(int idCliente,
                                                    int idPeticionInicial,
                                                    EscenarioServidor escenario) {
        List<Peticion> resultado = switch (escenario) {
            case EQUILIBRADO        -> servidorEquilibrado(idCliente, idPeticionInicial);
            case ALTA_DOMINANTE     -> servidorDominante(idCliente, idPeticionInicial, Prioridad.ALTA);
            case NORMAL_DOMINANTE   -> servidorDominante(idCliente, idPeticionInicial, Prioridad.NORMAL);
            case BAJA_DOMINANTE     -> servidorDominante(idCliente, idPeticionInicial, Prioridad.BAJA);
            case ANTI_INANICION_ALTA    -> servidorAntiInanicion(idCliente, idPeticionInicial, Prioridad.ALTA);
            case ANTI_INANICION_NORMAL  -> servidorAntiInanicion(idCliente, idPeticionInicial, Prioridad.NORMAL);
            case ALTERNADO_TRES     -> servidorAlternado(idCliente, idPeticionInicial);
            case BLOQUES_SEPARADOS  -> servidorBloques(idCliente, idPeticionInicial);
        };
        return List.copyOf(resultado);
    }

    private static List<Peticion> servidorEquilibrado(int idCliente, int idIni) {
        List<Peticion> r = new ArrayList<>();
        Prioridad[] prios = { Prioridad.ALTA, Prioridad.NORMAL, Prioridad.BAJA };
        Recurso[] recs   = { Recurso.DISCO, Recurso.IMPRESORA, Recurso.RED };
        Operacion[] ops  = { Operacion.LECTURA, Operacion.IMPRESION, Operacion.OPERACION_RED };
        int id = idIni;
        for (Prioridad p : prios) {
            for (int i = 0; i < recs.length; i++) {
                r.add(crearPeticion(id++, idCliente, recs[i], ops[i], p,
                        Constantes.MIN_BLOQUES + i));
            }
        }
        return r;
    }

    private static List<Peticion> servidorDominante(int idCliente, int idIni,
                                                     Prioridad dominante) {
        List<Peticion> r = new ArrayList<>();
        Prioridad[] resto = otrasPrioridades(dominante);
        int id = idIni;
        for (int i = 0; i < 8; i++) {
            r.add(crearPeticion(id++, idCliente, Recurso.DISCO,
                    Operacion.LECTURA, dominante, Constantes.MIN_BLOQUES));
        }
        r.add(crearPeticion(id++, idCliente, Recurso.IMPRESORA,
                Operacion.IMPRESION, resto[0], Constantes.MIN_BLOQUES));
        r.add(crearPeticion(id, idCliente, Recurso.RED,
                Operacion.OPERACION_RED, resto[1], Constantes.MIN_BLOQUES));
        return r;
    }

    private static List<Peticion> servidorAntiInanicion(int idCliente, int idIni,
                                                         Prioridad cargaPrincipal) {
        List<Peticion> r = new ArrayList<>();
        int id = idIni;
        for (int i = 0; i < 10; i++) {
            r.add(crearPeticion(id++, idCliente, Recurso.DISCO,
                    Operacion.LECTURA, cargaPrincipal, Constantes.MIN_BLOQUES));
        }
        r.add(crearPeticion(id, idCliente, Recurso.DISCO,
                Operacion.LECTURA, Prioridad.BAJA, Constantes.MIN_BLOQUES));
        return r;
    }

    private static List<Peticion> servidorAlternado(int idCliente, int idIni) {
        List<Peticion> r = new ArrayList<>();
        Prioridad[] turno = { Prioridad.ALTA, Prioridad.NORMAL, Prioridad.BAJA };
        int id = idIni;
        for (int vuelta = 0; vuelta < 3; vuelta++) {
            for (Prioridad p : turno) {
                r.add(crearPeticion(id++, idCliente, Recurso.DISCO,
                        Operacion.LECTURA, p, Constantes.MIN_BLOQUES));
            }
        }
        return r;
    }

    private static List<Peticion> servidorBloques(int idCliente, int idIni) {
        List<Peticion> r = new ArrayList<>();
        int id = idIni;
        for (int i = 0; i < 6; i++) {
            r.add(crearPeticion(id++, idCliente, Recurso.DISCO,
                    Operacion.LECTURA, Prioridad.ALTA, Constantes.MIN_BLOQUES));
        }
        for (int i = 0; i < 6; i++) {
            r.add(crearPeticion(id++, idCliente, Recurso.DISCO,
                    Operacion.LECTURA, Prioridad.BAJA, Constantes.MIN_BLOQUES));
        }
        return r;
    }

    // =================================================================
    // 3. DATASETS DE PETICIONES PARA EL GestorDisco
    // =================================================================

    /**
     * Variantes deterministas del flujo de peticiones que el test del
     * GestorDisco inyecta en {@code colaRecursoDisco()}. Cada variante
     * fuerza un patrón distinto de exclusión LECTURA/ESCRITURA.
     */
    public enum EscenarioDisco {
        /** 6 LECTURA: deben procesarse intercaladas en paralelo. */
        LECTURAS_PURAS,
        /** 6 ESCRITURA: serializadas, una a una. */
        ESCRITURAS_PURAS,
        /** L L L E L L: la E excluye a las L que la rodean. */
        INTERCALADO_BASICO,
        /** L E L E L E: alternancia estricta. */
        INTERCALADO_DENSO,
        /** L L L L E E: lecturas en paralelo y escrituras serializadas al final. */
        ESCRITURAS_FINALES,
        /** E E L L L L: escrituras al inicio, lecturas en paralelo después. */
        ESCRITURAS_INICIALES
    }

    public static List<Peticion> peticionesDisco(int idCliente, int idPeticionInicial,
                                                 EscenarioDisco escenario) {
        Operacion[] secuencia = switch (escenario) {
            case LECTURAS_PURAS -> new Operacion[] {
                    Operacion.LECTURA, Operacion.LECTURA, Operacion.LECTURA,
                    Operacion.LECTURA, Operacion.LECTURA, Operacion.LECTURA };
            case ESCRITURAS_PURAS -> new Operacion[] {
                    Operacion.ESCRITURA, Operacion.ESCRITURA, Operacion.ESCRITURA,
                    Operacion.ESCRITURA, Operacion.ESCRITURA, Operacion.ESCRITURA };
            case INTERCALADO_BASICO -> new Operacion[] {
                    Operacion.LECTURA, Operacion.LECTURA, Operacion.LECTURA,
                    Operacion.ESCRITURA,
                    Operacion.LECTURA, Operacion.LECTURA };
            case INTERCALADO_DENSO -> new Operacion[] {
                    Operacion.LECTURA, Operacion.ESCRITURA,
                    Operacion.LECTURA, Operacion.ESCRITURA,
                    Operacion.LECTURA, Operacion.ESCRITURA };
            case ESCRITURAS_FINALES -> new Operacion[] {
                    Operacion.LECTURA, Operacion.LECTURA,
                    Operacion.LECTURA, Operacion.LECTURA,
                    Operacion.ESCRITURA, Operacion.ESCRITURA };
            case ESCRITURAS_INICIALES -> new Operacion[] {
                    Operacion.ESCRITURA, Operacion.ESCRITURA,
                    Operacion.LECTURA, Operacion.LECTURA,
                    Operacion.LECTURA, Operacion.LECTURA };
        };
        List<Peticion> r = new ArrayList<>(secuencia.length);
        int id = idPeticionInicial;
        for (Operacion op : secuencia) {
            r.add(crearPeticion(id++, idCliente, Recurso.DISCO, op,
                    Prioridad.NORMAL, Constantes.MIN_BLOQUES));
        }
        return List.copyOf(r);
    }

    // =================================================================
    // 4. DATASETS DE PETICIONES PARA EL GestorImpresora
    // =================================================================

    /**
     * Variantes deterministas del flujo de impresiones que el test
     * inyecta en {@code colaRecursoImpresora()}. Todas verifican el
     * procesamiento estrictamente FIFO; lo que cambia es el patrón
     * de tamaños, que se utiliza como marca para identificar cada
     * petición individual en los eventos {@code PETICION_PROCESADA}.
     */
    public enum EscenarioImpresora {
        /** Tamaños 1, 2, 3, 4, 5, 6, 7, 8 (uno por valor legal). */
        TAMANOS_CRECIENTES,
        /** Tamaños 8, 7, 6, 5, 4, 3, 2, 1. */
        TAMANOS_DECRECIENTES,
        /** Tamaños 1, 8, 2, 7, 3, 6, 4, 5 (alternancia extremos-centro). */
        TAMANOS_ALTERNADOS,
        /** 5 impresiones, todas con tamaño {@code MIN_BLOQUES}. */
        TAMANO_FIJO_PEQUENO,
        /** 5 impresiones, todas con tamaño {@code MAX_BLOQUES}. */
        TAMANO_FIJO_GRANDE
    }

    public static List<Peticion> peticionesImpresora(int idCliente, int idPeticionInicial,
                                                     EscenarioImpresora escenario) {
        int[] tamanos = switch (escenario) {
            case TAMANOS_CRECIENTES   -> generarRango(Constantes.MIN_BLOQUES, Constantes.MAX_BLOQUES);
            case TAMANOS_DECRECIENTES -> invertir(generarRango(Constantes.MIN_BLOQUES, Constantes.MAX_BLOQUES));
            case TAMANOS_ALTERNADOS   -> new int[] { 1, 8, 2, 7, 3, 6, 4, 5 };
            case TAMANO_FIJO_PEQUENO  -> repetir(Constantes.MIN_BLOQUES, 5);
            case TAMANO_FIJO_GRANDE   -> repetir(Constantes.MAX_BLOQUES, 5);
        };
        List<Peticion> r = new ArrayList<>(tamanos.length);
        int id = idPeticionInicial;
        for (int tam : tamanos) {
            r.add(crearPeticion(id++, idCliente, Recurso.IMPRESORA,
                    Operacion.IMPRESION, Prioridad.NORMAL, tam));
        }
        return List.copyOf(r);
    }

    // =================================================================
    // 5. DATASETS DE PETICIONES PARA EL GestorRed
    // =================================================================

    /**
     * Variantes deterministas del flujo de peticiones que el test
     * inyecta en {@code colaRecursoRed()}. Permiten verificar que la
     * cuota {@code kConexiones} se respeta bajo distintos volúmenes
     * y patrones de tamaño.
     */
    public enum EscenarioRed {
        /** 5 peticiones idénticas — ráfaga corta. */
        RAFAGA_CORTA,
        /** 12 peticiones idénticas — ráfaga media. */
        RAFAGA_MEDIA,
        /** 25 peticiones idénticas — ráfaga larga. */
        RAFAGA_LARGA,
        /** 8 peticiones con tamaño creciente, una por cada valor legal. */
        TAMANOS_CRECIENTES,
        /** 6 peticiones con tamaño alternado MIN / MAX. */
        TAMANOS_ALTERNADOS
    }

    public static List<Peticion> peticionesRed(int idCliente, int idPeticionInicial,
                                               EscenarioRed escenario) {
        int[] tamanos = switch (escenario) {
            case RAFAGA_CORTA   -> repetir(Constantes.MIN_BLOQUES, 5);
            case RAFAGA_MEDIA   -> repetir(Constantes.MIN_BLOQUES, 12);
            case RAFAGA_LARGA   -> repetir(Constantes.MIN_BLOQUES, 25);
            case TAMANOS_CRECIENTES -> generarRango(Constantes.MIN_BLOQUES, Constantes.MAX_BLOQUES);
            case TAMANOS_ALTERNADOS -> new int[] {
                    Constantes.MIN_BLOQUES, Constantes.MAX_BLOQUES,
                    Constantes.MIN_BLOQUES, Constantes.MAX_BLOQUES,
                    Constantes.MIN_BLOQUES, Constantes.MAX_BLOQUES };
        };
        List<Peticion> r = new ArrayList<>(tamanos.length);
        int id = idPeticionInicial;
        for (int tam : tamanos) {
            r.add(crearPeticion(id++, idCliente, Recurso.RED,
                    Operacion.OPERACION_RED, Prioridad.NORMAL, tam));
        }
        return List.copyOf(r);
    }

    // =================================================================
    // 6. RESPUESTAS Y DATASETS PARA TESTS DE ROBUSTEZ
    // =================================================================

    /**
     * Construye una respuesta válida emparejada con la petición
     * indicada. Utilidad para los tests que simulan al gestor
     * publicando respuestas en {@code colaRespuestasServidor()}.
     */
    public static Respuesta respuestaPara(Peticion peticion, Duration tiempoServicio) {
        return new Respuesta(
                TipoMensaje.NORMAL,
                peticion.idPeticion(),
                peticion.idCliente(),
                peticion.recurso(),
                peticion.prioridad(),
                peticion.instanteEnvio(),
                tiempoServicio,
                false);
    }

    /**
     * Cargas JSON malformadas que el test puede publicar como
     * {@code TextMessage} en cualquiera de las colas observadas por
     * el alumno. Sirven para verificar que la {@code TareaXxx}
     * destinataria emite el evento {@code MENSAJE_INVALIDO} y
     * continúa procesando el resto del flujo.
     */
    public static final class CargasMalformadas {

        private CargasMalformadas() {
            // sólo constantes
        }

        /** No es JSON válido. */
        public static final String JSON_INVALIDO = "{ esto no es JSON valido";

        /** JSON sintácticamente correcto pero con un recurso inexistente
         *  en el enumerado {@link Recurso}. */
        public static final String JSON_RECURSO_DESCONOCIDO =
                "{\"tipo\":\"NORMAL\",\"idPeticion\":1,\"idCliente\":0,"
                        + "\"recurso\":\"DISCO_RAPIDO\",\"operacion\":\"LECTURA\","
                        + "\"prioridad\":\"ALTA\",\"tamBloques\":1,"
                        + "\"instanteEnvio\":\"2025-01-01T00:00:00Z\"}";

        /** JSON sintácticamente correcto pero con una operación
         *  inexistente en el enumerado {@link Operacion}. */
        public static final String JSON_OPERACION_DESCONOCIDA =
                "{\"tipo\":\"NORMAL\",\"idPeticion\":2,\"idCliente\":0,"
                        + "\"recurso\":\"DISCO\",\"operacion\":\"DEFRAGMENTAR\","
                        + "\"prioridad\":\"ALTA\",\"tamBloques\":1,"
                        + "\"instanteEnvio\":\"2025-01-01T00:00:00Z\"}";

        /** JSON sintácticamente correcto pero al que le falta el
         *  campo discriminador {@code tipo}. */
        public static final String JSON_FALTA_TIPO =
                "{\"idPeticion\":3,\"idCliente\":0,"
                        + "\"recurso\":\"DISCO\",\"operacion\":\"LECTURA\","
                        + "\"prioridad\":\"ALTA\",\"tamBloques\":1,"
                        + "\"instanteEnvio\":\"2025-01-01T00:00:00Z\"}";
    }

    /**
     * Construye una respuesta sintácticamente válida cuyo
     * {@code idPeticion} no se corresponde con ninguna petición
     * realmente enrutada. Utilidad para verificar que el ServidorES
     * o el cliente emiten {@code RESPUESTA_DESCARTADA}.
     */
    public static Respuesta respuestaEspuria(int idPeticionInexistente,
                                             int idCliente) {
        return new Respuesta(
                TipoMensaje.NORMAL,
                idPeticionInexistente,
                idCliente,
                Recurso.DISCO,
                Prioridad.NORMAL,
                Instant.now().minusSeconds(1),
                Duration.ofMillis(100),
                false);
    }

    /**
     * Construye una petición sintácticamente válida pero dirigida a
     * un recurso que no coincide con el gestor que la consumirá.
     * Utilidad para verificar que el gestor emite
     * {@code PETICION_DESCARTADA} cuando el test la inyecta en su
     * cola.
     */
    public static Peticion peticionRecursoIncorrecto(int idPeticion, int idCliente,
                                                     Recurso recursoIncorrecto,
                                                     Operacion operacion) {
        return new Peticion(
                TipoMensaje.NORMAL,
                idPeticion,
                idCliente,
                recursoIncorrecto,
                operacion,
                Prioridad.NORMAL,
                Constantes.MIN_BLOQUES,
                Instant.now());
    }

    // =================================================================
    // Auxiliares privados
    // =================================================================

    private static Peticion crearPeticion(int idPeticion, int idCliente,
                                          Recurso recurso, Operacion operacion,
                                          Prioridad prioridad, int tamBloques) {
        return new Peticion(
                TipoMensaje.NORMAL,
                idPeticion,
                idCliente,
                recurso,
                operacion,
                prioridad,
                tamBloques,
                Instant.now());
    }

    private static Prioridad[] otrasPrioridades(Prioridad p) {
        Prioridad[] todas = { Prioridad.ALTA, Prioridad.NORMAL, Prioridad.BAJA };
        Prioridad[] resto = new Prioridad[2];
        int j = 0;
        for (Prioridad x : todas) {
            if (x != p) {
                resto[j++] = x;
            }
        }
        return resto;
    }

    private static int[] generarRango(int desde, int hasta) {
        int[] rango = new int[hasta - desde + 1];
        for (int i = 0; i < rango.length; i++) {
            rango[i] = desde + i;
        }
        return rango;
    }

    private static int[] invertir(int[] valores) {
        int[] inverso = new int[valores.length];
        for (int i = 0; i < valores.length; i++) {
            inverso[i] = valores[valores.length - 1 - i];
        }
        return inverso;
    }

    private static int[] repetir(int valor, int veces) {
        int[] valores = new int[veces];
        for (int i = 0; i < veces; i++) {
            valores[i] = valor;
        }
        return valores;
    }
}
