package es.ujaen.ssccdd2026.mensajes.utils;

import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.activemq.broker.BrokerService;

import javax.jms.Connection;
import javax.jms.JMSException;

/**
 * Pequeño broker ActiveMQ embebido en memoria, utilizado por los
 * tests del paquete {@code utils} para validar el envío y la
 * recepción de mensajes JMS sin depender de un servidor externo.
 *
 * Cada instancia arranca un broker propio con un identificador único
 * y un conector {@code vm://...} privado, lo que permite ejecutar
 * los tests en paralelo sin que las colas se mezclen entre ellos.
 */
final class BrokerEmbebido implements AutoCloseable {

    /** Sufijo que se sumará al nombre lógico del broker para
     *  garantizar que dos brokers concurrentes no comparten estado. */
    private static final java.util.concurrent.atomic.AtomicInteger CONTADOR =
            new java.util.concurrent.atomic.AtomicInteger();

    private final BrokerService broker;
    private final String urlConector;

    BrokerEmbebido() throws Exception {
        String nombre = "test-broker-" + CONTADOR.incrementAndGet();
        this.urlConector = "vm://" + nombre + "?broker.persistent=false&broker.useJmx=false";

        broker = new BrokerService();
        broker.setBrokerName(nombre);
        broker.setPersistent(false);
        broker.setUseJmx(false);
        broker.setUseShutdownHook(false);
        broker.start();
        broker.waitUntilStarted();
    }

    /** @return URL JMS para crear conexiones contra este broker. */
    String getUrl() {
        return urlConector;
    }

    /** Crea una nueva {@link Connection} ya iniciada. */
    Connection nuevaConexionIniciada() throws JMSException {
        ActiveMQConnectionFactory fabrica = new ActiveMQConnectionFactory(urlConector);
        Connection conexion = fabrica.createConnection();
        conexion.start();
        return conexion;
    }

    @Override
    public void close() throws Exception {
        broker.stop();
        broker.waitUntilStopped();
    }
}
