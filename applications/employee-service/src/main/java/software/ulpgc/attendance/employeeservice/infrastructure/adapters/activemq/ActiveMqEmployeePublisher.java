package software.ulpgc.attendance.employeeservice.infrastructure.adapters.activemq;

import com.google.gson.JsonObject;
import jakarta.jms.Connection;
import jakarta.jms.JMSException;
import jakarta.jms.MessageProducer;
import jakarta.jms.Session;
import org.apache.activemq.ActiveMQConnectionFactory;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.ports.out.EmployeePublisher;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.json.EmployeeSerializer;

import java.time.Instant;

public final class ActiveMqEmployeePublisher implements EmployeePublisher {
    private static final String SOURCE_SYSTEM = "employee-service";
    private final Session session;
    private final MessageProducer producer;
    private final EmployeeSerializer serializer;

    public ActiveMqEmployeePublisher(String brokerUrl, String topicName, EmployeeSerializer serializer) {
        try {
            Connection connection = new ActiveMQConnectionFactory(brokerUrl).createConnection();
            connection.start();
            this.session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            this.producer = session.createProducer(session.createTopic(topicName));
            this.serializer = serializer;
        } catch (JMSException e) {
            throw new IllegalStateException("Could not connect to broker " + brokerUrl, e);
        }
    }

    @Override
    public synchronized void publish(Employee employee) {
        try {
            producer.send(session.createTextMessage(eventOf(employee)));
        } catch (JMSException e) {
            throw new IllegalStateException("Could not publish employee " + employee.id().value(), e);
        }
    }

    private String eventOf(Employee employee) {
        JsonObject event = serializer.toJson(employee);
        event.addProperty("ts", Instant.now().toString());
        event.addProperty("ss", SOURCE_SYSTEM);
        return event.toString();
    }
}