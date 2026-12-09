package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.activemq;

import jakarta.jms.Connection;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageConsumer;
import jakarta.jms.Session;
import jakarta.jms.TextMessage;
import jakarta.jms.Topic;
import org.apache.activemq.ActiveMQConnectionFactory;
import software.ulpgc.attendance.attendanceservice.architecture.ports.in.EventSubscriber;

import java.util.function.Consumer;

public final class ActiveMqEventSubscriber implements EventSubscriber {
    private final String brokerUrl;
    private final String topicName;
    private final String clientId;

    public ActiveMqEventSubscriber(String brokerUrl, String topicName, String clientId) {
        this.brokerUrl = brokerUrl;
        this.topicName = topicName;
        this.clientId = clientId;
    }

    @Override
    public void subscribe(Consumer<String> listener) {
        try {
            Connection connection = new ActiveMQConnectionFactory(brokerUrl).createConnection();
            connection.setClientID(clientId);
            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            Topic topic = session.createTopic(topicName);
            MessageConsumer consumer = session.createDurableSubscriber(topic, clientId);
            consumer.setMessageListener(message -> deliver(message, listener));
            connection.start();
        } catch (JMSException e) {
            throw new IllegalStateException("Could not subscribe to topic " + topicName, e);
        }
    }

    private static void deliver(Message message, Consumer<String> listener) {
        try {
            listener.accept(textOf(message));
        } catch (RuntimeException e) {
            System.err.println("Rejected event: " + e.getMessage());
        }
    }

    private static String textOf(Message message) {
        try {
            return ((TextMessage) message).getText();
        } catch (JMSException e) {
            throw new IllegalStateException("Could not read message text", e);
        }
    }
}