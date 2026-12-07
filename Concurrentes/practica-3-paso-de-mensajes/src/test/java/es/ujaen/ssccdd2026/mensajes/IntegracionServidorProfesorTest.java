package es.ujaen.ssccdd2026.mensajes;

import es.ujaen.ssccdd2026.mensajes.jms.OrquestadorClientes;
import es.ujaen.ssccdd2026.mensajes.jms.OrquestadorGestorDisco;
import es.ujaen.ssccdd2026.mensajes.jms.OrquestadorGestorImpresora;
import es.ujaen.ssccdd2026.mensajes.jms.OrquestadorGestorRed;
import es.ujaen.ssccdd2026.mensajes.jms.OrquestadorServidor;
import es.ujaen.ssccdd2026.mensajes.tareas.Cliente;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import javax.jms.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test de integración completo contra el servidor del profesor
 * {@code sinbad2.ujaen.es:8030}.
 *
 * Verifica las propiedades del Bloque 3 descritas en implementacion.md:
 * entrega completa, centralización y terminación ordenada.
 */
@DisplayName("Integración completa — servidor del profesor (sinbad2.ujaen.es:8030)")
class IntegracionServidorProfesorTest {

    /** Factor acelerado para que la prueba complete en ~30 s. */
    private static final double FACTOR = 0.05;

    /**
     * Purga todos los buzones del grupo antes de cada test para evitar que
     * mensajes residuales de ejecuciones anteriores (p.ej. píldoras envenenadas
     * perdidas) interfieran con la prueba.
     */
    @BeforeEach
    void purgarColas() throws JMSException {
        List<String> colas = new ArrayList<>();
        colas.add(Constantes.colaPeticionesAlta());
        colas.add(Constantes.colaPeticionesNormal());
        colas.add(Constantes.colaPeticionesBaja());
        colas.add(Constantes.colaRecursoDisco());
        colas.add(Constantes.colaRecursoImpresora());
        colas.add(Constantes.colaRecursoRed());
        colas.add(Constantes.colaRespuestasServidor());
        for (int id = 0; id < Constantes.NUM_CLIENTES; id++) {
            colas.add(Constantes.colaRespuestasCliente(id));
        }

        ActiveMQConnectionFactory fabrica = new ActiveMQConnectionFactory(Constantes.URL_BROKER);
        try (Connection conexion = fabrica.createConnection();
             Session sesion = conexion.createSession(false, Session.AUTO_ACKNOWLEDGE)) {
            conexion.start();
            for (String nombreCola : colas) {
                try (MessageConsumer consumidor = sesion.createConsumer(sesion.createQueue(nombreCola))) {
                    // receive(timeout) en lugar de receiveNoWait(): el broker remoto tarda
                    // decenas de ms en entregar mensajes persistentes; sin timeout los
                    // mensajes residuales (p.ej. píldoras envenenadas de ejecuciones
                    // anteriores) no llegan a tiempo y quedan en la cola.
                    while (consumidor.receive(1500) != null) { /* drena */ }
                }
            }
        }
    }

    @Test
    @Timeout(value = 300, unit = TimeUnit.SECONDS)
    @DisplayName("Sistema completo arranca, procesa y termina correctamente")
    void sistemaCompleto_arracaYTermina_entregaCompleta() throws InterruptedException {

        OrquestadorServidor       oServ  = OrquestadorServidor.crear(FACTOR);
        OrquestadorGestorDisco    oDisco = OrquestadorGestorDisco.crear(FACTOR);
        OrquestadorGestorImpresora oImp  = OrquestadorGestorImpresora.crear(FACTOR);
        OrquestadorGestorRed      oRed   = OrquestadorGestorRed.crear(FACTOR);
        OrquestadorClientes       oCli   = OrquestadorClientes.crear(FACTOR);

        // Arranque
        oServ.iniciar();
        oDisco.iniciar();
        oImp.iniciar();
        oRed.iniciar();
        oCli.iniciar();

        // Esperamos a que todos los clientes terminen de forma natural
        assertTrue(oCli.esperarTerminacion(240_000L),
                "Los clientes no terminaron en el plazo esperado");

        // Señal de terminación al servidor y gestores
        oServ.terminar();
        oDisco.terminar();
        oImp.terminar();
        oRed.terminar();

        assertTrue(oServ.esperarTerminacion(20_000L),  "ServidorES no terminó a tiempo");
        assertTrue(oDisco.esperarTerminacion(20_000L), "GestorDisco no terminó a tiempo");
        assertTrue(oImp.esperarTerminacion(20_000L),   "GestorImpresora no terminó a tiempo");
        assertTrue(oRed.esperarTerminacion(20_000L),   "GestorRed no terminó a tiempo");

        // --- Propiedades de Bloque 3 ---

        List<Cliente> clientes = oCli.getClientes();

        // 1. Entrega completa: cada cliente recibió todas sus respuestas
        for (Cliente cliente : clientes) {
            assertEquals(cliente.getPeticionesObjetivo(), cliente.getPeticionesEnviadas(),
                    "Cliente " + cliente.getId() + ": enviadas != objetivo");
            assertEquals(cliente.getPeticionesEnviadas(), cliente.getRespuestasRecibidas(),
                    "Cliente " + cliente.getId() + ": respuestas recibidas != enviadas");
        }

        // 2. Conservación cliente ↔ servidor
        int totalEnviadasClientes = clientes.stream()
                .mapToInt(Cliente::getPeticionesEnviadas).sum();

        assertEquals(totalEnviadasClientes, oServ.getServidor().getPeticionesEnrutadas(),
                "Total peticiones enviadas != enrutadas por el servidor");
        assertEquals(oServ.getServidor().getPeticionesEnrutadas(),
                     oServ.getServidor().getRespuestasReenviadas(),
                "Peticiones enrutadas != respuestas reenviadas por el servidor");

        // 3. Terminación: ningún orquestador sigue activo
        assertFalse(oServ.estaActivo(),  "ServidorES sigue activo tras terminar");
        assertFalse(oDisco.estaActivo(), "GestorDisco sigue activo tras terminar");
        assertFalse(oImp.estaActivo(),   "GestorImpresora sigue activo tras terminar");
        assertFalse(oRed.estaActivo(),   "GestorRed sigue activo tras terminar");
        assertFalse(oCli.estaActivo(),   "Clientes siguen activos tras terminar");

        // 4. Vencidas: contador coherente con el servidor
        int vencidasClientes = clientes.stream()
                .mapToInt(Cliente::getRespuestasVencidas).sum();
        assertTrue(vencidasClientes >= 0 &&
                   vencidasClientes <= totalEnviadasClientes,
                "Número de vencidas fuera de rango");

        // Resumen para facilitar la lectura del informe
        System.out.printf(
                "[RESULTADO] Clientes: %d | Peticiones enviadas: %d | " +
                "Enrutadas: %d | Reenviadas: %d | Vencidas(srv): %d | Vencidas(cli): %d%n",
                clientes.size(),
                totalEnviadasClientes,
                oServ.getServidor().getPeticionesEnrutadas(),
                oServ.getServidor().getRespuestasReenviadas(),
                oServ.getServidor().getRespuestasVencidas(),
                vencidasClientes
        );
    }
}
