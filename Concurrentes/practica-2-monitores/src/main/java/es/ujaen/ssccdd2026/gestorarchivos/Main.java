package es.ujaen.ssccdd2026.gestorarchivos;

import es.ujaen.ssccdd2026.gestorarchivos.monitor.MonitorRecursos;
import es.ujaen.ssccdd2026.gestorarchivos.tareas.TareaGestorArchivos;
import es.ujaen.ssccdd2026.gestorarchivos.tareas.TareaProceso;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== INICIANDO SIMULACIÓN DEL GESTOR DE ARCHIVOS ===");

        // 1. Creamos la "libreta" compartida donde todos escribirán sus eventos
        CopyOnWriteArrayList<String> eventos = new CopyOnWriteArrayList<>();

        // 2. Instanciamos el Monitor (la caja fuerte) con los recursos totales del escenario por defecto
        MonitorRecursos monitor = new MonitorRecursos(Constantes.TOTAL_RECURSOS);

        // 3. Creamos e iniciamos el hilo del Gestor (el servidor)
        TareaGestorArchivos gestor = new TareaGestorArchivos(monitor, eventos);
        Thread hiloGestor = new Thread(gestor, "Hilo-Gestor");
        hiloGestor.start();

        // 4. Creamos e iniciamos los hilos de los Procesos (los clientes)
        List<Thread> hilosProcesos = new ArrayList<>();
        double factorTiempo = 0.5; // Ajusta esto si quieres que vaya más rápido o más lento

        for (int i = 0; i < Constantes.NUM_PROCESOS; i++) {
            // Generamos un ID único aleatorio como pide la interfaz
            int idProceso = Constantes.siguienteIdProceso();

            TareaProceso proceso = new TareaProceso(
                    idProceso,
                    monitor,
                    Constantes.MAXIMOS[i],
                    Constantes.SOLICITUDES_POR_PROCESO[i],
                    eventos,
                    factorTiempo
            );

            Thread hilo = new Thread(proceso, "Hilo-Proceso-" + idProceso);
            hilosProcesos.add(hilo);
            hilo.start();
        }

        // 5. Esperamos pacientemente a que todos los procesos terminen su trabajo
        for (Thread hilo : hilosProcesos) {
            try {
                hilo.join();
            } catch (InterruptedException e) {
                System.err.println("El hilo principal fue interrumpido esperando a los procesos.");
            }
        }

        System.out.println("\n--- Todos los procesos han terminado. Apagando Gestor... ---\n");

        // 6. Los procesos han acabado. Le decimos al Gestor que cierre el chiringuito
        hiloGestor.interrupt();
        try {
            hiloGestor.join(); // Esperamos a que el Gestor haga su "apagado seguro" y escriba su evento FIN
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // 7. Imprimimos el log de eventos en orden cronológico
        System.out.println("=== TRAZA DE EVENTOS ===");
        for (String evento : eventos) {
            System.out.println(evento);
        }

        System.out.println("\n=== SIMULACIÓN FINALIZADA CON ÉXITO ===");
    }
}
