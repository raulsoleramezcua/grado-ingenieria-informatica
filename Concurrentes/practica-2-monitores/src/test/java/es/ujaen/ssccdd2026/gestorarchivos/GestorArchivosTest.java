package es.ujaen.ssccdd2026.gestorarchivos;

import es.ujaen.ssccdd2026.gestorarchivos.monitor.MonitorRecursos;
import es.ujaen.ssccdd2026.gestorarchivos.tareas.TareaGestorArchivos;
import es.ujaen.ssccdd2026.gestorarchivos.tareas.TareaProceso;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class GestorArchivosTest {

    private MonitorRecursos monitor;
    private CopyOnWriteArrayList<String> eventos;
    private ExecutorService pool;
    private TareaGestorArchivos gestor;

    @BeforeEach
    void setUp() {
        eventos = new CopyOnWriteArrayList<>();
        pool = Executors.newCachedThreadPool();
    }

    @AfterEach
    void tearDown() throws InterruptedException {
        if (pool != null && !pool.isTerminated()) {
            pool.shutdownNow();
            pool.awaitTermination(2, TimeUnit.SECONDS);
        }
    }

    /**
     * TEST 1: Filtro Anti-Avariciosos.
     * Comprueba que si un proceso pide más de lo que tiene el sistema,
     * se le rechaza en la puerta y no altera nada.
     */
    @Test
    void testRechazoInmediatoAvaricioso() throws InterruptedException {
        int[] total = {10, 5, 7};
        monitor = new MonitorRecursos(total);
        gestor = new TareaGestorArchivos(monitor, eventos);
        pool.execute(gestor);

        // Proceso pide 11 del primer recurso (el máximo físico es 10)
        int[] maximosAvariciosos = {11, 0, 0};
        TareaProceso proceso = new TareaProceso(
                1, monitor, maximosAvariciosos, 1,
                new int[][]{{1, 0, 0}}, new int[][]{{1, 0, 0}}, eventos, 1.0
        );
        pool.execute(proceso);

        Thread.sleep(500); // Damos tiempo a que se registre y muera

        assertFalse(proceso.isAceptado(), "El proceso avaricioso debió ser rechazado.");
        assertEquals(0, monitor.getNumProcesosRegistrados(), "No debe haber procesos registrados.");
        assertArrayEquals(total, monitor.getDisponible(), "El invariante de recursos se ha roto.");
    }

    /**
     * TEST 2: El Banquero Básico.
     * Comprueba que una secuencia normal de petición y liberación funciona
     * y mantiene los invariantes de recursos al final.
     */
    @Test
    void testConcesionYFinalizacionLimpia() throws InterruptedException {
        int[] total = {5, 5, 5};
        monitor = new MonitorRecursos(total);
        gestor = new TareaGestorArchivos(monitor, eventos);
        pool.execute(gestor);

        int[] maximos = {3, 3, 3};
        int[][] solicitudes = {{2, 2, 2}};
        int[][] liberaciones = {{2, 2, 2}};

        TareaProceso proceso = new TareaProceso(
                2, monitor, maximos, 1, solicitudes, liberaciones, eventos, 0.1
        );
        pool.execute(proceso);

        Thread.sleep(1000); // Damos tiempo a que trabaje y acabe

        assertTrue(proceso.isAceptado(), "El proceso debió ser aceptado.");
        assertEquals(1, proceso.getSolicitudesCompletadas(), "El proceso debió completar su solicitud.");
        assertArrayEquals(total, monitor.getDisponible(), "La caja fuerte debe estar llena tras la baja.");
    }

    /**
     * TEST 3: Bloqueo y Reevaluación (Lost Wake-up).
     * El test más duro. Comprueba que si P2 pide recursos que no hay, se bloquea.
     * Luego P1 devuelve recursos, el Gestor despierta, lo reevalúa, se lo concede a P2 y P2 termina.
     */
    @Test
    void testBloqueoYDespertar() throws InterruptedException {
        int[] total = {4, 4, 4};
        monitor = new MonitorRecursos(total);
        gestor = new TareaGestorArchivos(monitor, eventos);
        pool.execute(gestor);

        // P1 acapara 3,3,3, trabaja lento, y luego los suelta.
        TareaProceso p1 = new TareaProceso(
                1, monitor, new int[]{4,4,4}, 1,
                new int[][]{{3,3,3}}, new int[][]{{3,3,3}}, eventos, 1.0 // Trabaja 1 segundo
        );

        // P2 intenta pedir 2,2,2. Como solo queda 1,1,1, tiene que bloquearse sí o sí.
        TareaProceso p2 = new TareaProceso(
                2, monitor, new int[]{2,2,2}, 1,
                new int[][]{{2,2,2}}, new int[][]{{2,2,2}}, eventos, 0.1
        );

        pool.execute(p1);
        Thread.sleep(200); // Aseguramos que P1 coge los recursos primero
        pool.execute(p2);  // P2 se bloquea

        Thread.sleep(2500); // Esperamos a que P1 termine y P2 despierte y termine

        assertEquals(1, p1.getSolicitudesCompletadas(), "P1 no terminó.");
        assertEquals(1, p2.getSolicitudesCompletadas(), "P2 nunca fue despertado de su bloqueo.");
        assertArrayEquals(total, monitor.getDisponible(), "P1 o P2 no devolvieron todo al morir.");
    }

    /**
     * TEST 4: El Apagado Forzoso.
     * El test que te salva de suspender. Interrumpimos el sistema mientras
     * hay un proceso bloqueado. Debe forzar el final sin corromper los datos.
     */
    @Test
    void testApagadoSeguroConBloqueados() throws InterruptedException {
        int[] total = {4, 4, 4};
        monitor = new MonitorRecursos(total);
        gestor = new TareaGestorArchivos(monitor, eventos);
        pool.execute(gestor);

        // P1 acapara todo {4,4,4} y se queda durmiendo 10 segundos
        TareaProceso p1 = new TareaProceso(
                1, monitor, new int[]{4,4,4}, 1,
                new int[][]{{4,4,4}}, new int[][]{{4,4,4}}, eventos, 10.0
        );
        pool.execute(p1);
        Thread.sleep(200);

        // P2 intenta pedir {2,2,2} y se bloquea eternamente
        TareaProceso p2 = new TareaProceso(
                2, monitor, new int[]{2,2,2}, 1,
                new int[][]{{2,2,2}}, new int[][]{{2,2,2}}, eventos, 0.1
        );
        pool.execute(p2);
        Thread.sleep(500); // Le damos tiempo a quedarse bloqueado

        // ¡EL APAGADO FORZOSO! (Como pide el enunciado)
        pool.shutdownNow();
        pool.awaitTermination(2, TimeUnit.SECONDS);

        // El invariante de conservación se debe cumplir: P1 y P2 deben haber soltado
        // los recursos en sus bloques "catch / finally" o al ser rechazados forzosamente.
        assertArrayEquals(total, monitor.getDisponible(),
                "El monitor perdió recursos durante la interrupción forzosa.");

        // Comprobamos que el Gestor lanzó su evento de finalización
        long eventosFinGestor = eventos.stream().filter(e -> e.contains("[GESTOR] FIN")).count();
        assertEquals(1, eventosFinGestor, "El Gestor no registró su apagado ordenado.");
    }
    /**
     * TEST 5: Estrés Concurrente Masivo (Modo Aleatorio)
     * Lanza 20 procesos a la vez en modo aleatorio puro.
     * Comprueba que las estructuras del monitor soportan contención extrema
     * sin que salten excepciones de modificación concurrente.
     */
    @Test
    void testEstresConcurrenteMasivo() throws InterruptedException {
        int[] total = {30, 30, 30}; // Caja fuerte grande
        monitor = new MonitorRecursos(total);
        gestor = new TareaGestorArchivos(monitor, eventos);
        pool.execute(gestor);

        // Lanzamos 20 procesos a lo bestia
        for (int i = 0; i < 20; i++) {
            TareaProceso p = new TareaProceso(
                    i + 1, monitor, new int[]{5, 5, 5}, 3, eventos, 0.01
            );
            pool.execute(p);
        }

        // En lugar de esperar al pool (porque el Gestor es infinito),
        // chequeamos periódicamente si los procesos ya se han ido del monitor.
        int intentos = 0;
        while (monitor.getNumProcesosRegistrados() > 0 && intentos < 50) {
            Thread.sleep(100); // Chequeamos cada 0.1s (Máximo 5 segundos)
            intentos++;
        }

        boolean terminaronTodos = monitor.getNumProcesosRegistrados() == 0;

        // Ahora que los procesos han acabado, apagamos el Gestor forzosamente
        pool.shutdownNow();
        pool.awaitTermination(2, TimeUnit.SECONDS);

        // Validaciones
        assertTrue(terminaronTodos, "El sistema se interbloqueó bajo estrés masivo.");
        assertArrayEquals(total, monitor.getDisponible(), "Fuga de recursos detectada tras estrés masivo.");
    }

    /**
     * TEST 6: Interrupción en Fase de Trabajo
     * El test 4 probaba la interrupción estando BLOQUEADO.
     * Este comprueba que si interrumpimos el pool mientras un proceso ya tiene
     * los recursos asignados (está simulando trabajo), el bloque 'catch' lo detecta
     * y los devuelve limpiamente.
     */
    @Test
    void testInterrupcionFaseTrabajo() throws InterruptedException {
        int[] total = {10, 10, 10};
        monitor = new MonitorRecursos(total);
        gestor = new TareaGestorArchivos(monitor, eventos);
        pool.execute(gestor);

        // Proceso que pide recursos y se queda "trabajando" 10 segundos
        TareaProceso p = new TareaProceso(
                1, monitor, new int[]{5, 5, 5}, 1,
                new int[][]{{5, 5, 5}}, new int[][]{{5, 5, 5}}, eventos, 10.0
        );
        pool.execute(p);

        // Damos medio segundo para asegurar que el Gestor ya se los ha concedido
        Thread.sleep(500);

        // Interrumpimos violentamente mientras tiene los recursos en su poder
        pool.shutdownNow();
        pool.awaitTermination(2, TimeUnit.SECONDS);

        assertArrayEquals(total, monitor.getDisponible(),
                "El proceso no devolvió los recursos al ser asesinado mientras trabajaba.");
    }
}