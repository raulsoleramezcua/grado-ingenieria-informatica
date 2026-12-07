package es.ujaen.ssccdd2026.semaforos;

import es.ujaen.ssccdd2026.semaforos.datos.SistemaSimulacion;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("Iniciando la simulación...");
        System.out.println("Duración estimada: " + Constantes.DURACION_SIMULACION_SEG + " segundos.\n");
        double factorTiempo = 1.0;
        int maxProcesos = Constantes.NUM_PROCESOS;

        SistemaSimulacion sistema = SistemaSimulacion.crear(factorTiempo, maxProcesos);

        Thread hiloSistema = new Thread(sistema);
        hiloSistema.start();

        try {
            hiloSistema.join();

            System.out.println("\n==================================================");
            System.out.println("          SIMULACIÓN FINALIZADA");
            System.out.println("==================================================\n");

            List<String> eventos = sistema.getEventos();
            for (String evento : eventos) {
                System.out.println(evento);
            }

            System.out.println("\nEjecución del programa terminada con éxito.");

        } catch (InterruptedException e) {
            System.err.println("El hilo principal ha sido interrumpido de forma inesperada.");
            Thread.currentThread().interrupt();
        }
    }
}