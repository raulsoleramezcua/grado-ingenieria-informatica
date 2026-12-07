package es.ujaen.ssccdd2026.mensajes.utils;

import es.ujaen.ssccdd2026.mensajes.Constantes;
import es.ujaen.ssccdd2026.mensajes.jms.*;
import es.ujaen.ssccdd2026.mensajes.tareas.Cliente;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IntegracionTest {

    @Test
    @DisplayName("Integración Completa: Todos los orquestadores arrancan y procesan correctamente")
    void integracionCompleta_escenarioPorDefecto() throws InterruptedException {
        // Usamos un factor de tiempo pequeño (0.05) para que el test dure un par de segundos en lugar de minutos
        double factor = 0.05;

        // 1. Crear los cinco orquestadores
        OrquestadorServidor oServidor    = OrquestadorServidor.crear(factor);
        OrquestadorGestorDisco oDisco    = OrquestadorGestorDisco.crear(factor);
        OrquestadorGestorImpresora oImpr = OrquestadorGestorImpresora.crear(factor);
        OrquestadorGestorRed oRed        = OrquestadorGestorRed.crear(factor);
        OrquestadorClientes oClientes    = OrquestadorClientes.crear(factor);

        // 2. Iniciarlos en cualquier orden
        oClientes.iniciar();  // Empiezan a publicar
        oServidor.iniciar();
        oDisco.iniciar();
        oImpr.iniciar();
        oRed.iniciar();

        // 3. Esperar a que los clientes completen sus peticiones
        boolean clientesCerrados = oClientes.esperarTerminacion(60_000L);
        assertTrue(clientesCerrados, "Los clientes no terminaron a tiempo");

        // 4. Disparar la terminación de los demás procesos (Píldoras envenenadas)
        oServidor.terminar();
        oDisco.terminar();
        oImpr.terminar();
        oRed.terminar();

        // Esperamos a que los procesos lean la píldora y cierren
        assertTrue(oServidor.esperarTerminacion(15_000L));
        assertTrue(oDisco.esperarTerminacion(15_000L));
        assertTrue(oImpr.esperarTerminacion(15_000L));
        assertTrue(oRed.esperarTerminacion(15_000L));

        // 5. Verificar invariantes (La magia de la evaluación)
        int enviadas = oClientes.getClientes().stream()
                .mapToInt(Cliente::getPeticionesEnviadas).sum();
        int recibidas = oClientes.getClientes().stream()
                .mapToInt(Cliente::getRespuestasRecibidas).sum();

        assertEquals(enviadas, recibidas, "Toda petición debe recibir respuesta");
        assertEquals(enviadas, oServidor.getServidor().getPeticionesEnrutadas(), "El servidor debe haber enrutado todas las peticiones");
        assertEquals(enviadas, oServidor.getServidor().getRespuestasReenviadas(), "El servidor debe haber reenviado todas las respuestas");

        System.out.println("¡Test completado con éxito! Peticiones procesadas: " + enviadas);
    }
}