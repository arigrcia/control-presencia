package software.ulpgc.attendance.trackingservice.infrastructure.adapters.activemq;

import jakarta.jms.Connection;
import jakarta.jms.JMSException;
import jakarta.jms.MessageProducer;
import jakarta.jms.Session;
import org.apache.activemq.ActiveMQConnectionFactory;
import software.ulpgc.attendance.trackingservice.architecture.model.Event;
import software.ulpgc.attendance.trackingservice.architecture.ports.out.EventPublisher;
import software.ulpgc.attendance.trackingservice.infrastructure.adapters.json.JsonEventSerializer;

public final class ActiveMqEventPublisher implements EventPublisher {
    private final Session session;
    private final MessageProducer producer;
    private final JsonEventSerializer serializer;

    public ActiveMqEventPublisher(String brokerUrl, String topicName, JsonEventSerializer serializer) {
        try {
            Connection connection = new ActiveMQConnectionFactory(brokerUrl).createConnection();
            connection.start();
            this.session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            this.producer = session.createProducer(session.createTopic(topicName));
            this.serializer = serializer;
        } catch (JMSException e) {
            throw new IllegalStateException("No se ha podido conectar con el broker " + brokerUrl, e);
        }
    }

    @Override
    public void publish(Event event) {
        try {
            producer.send(session.createTextMessage(serializer.serialize(event)));
        } catch (JMSException e) {
            throw new IllegalStateException("No se ha podido publicar el evento en el broker", e);
        }
    }
}