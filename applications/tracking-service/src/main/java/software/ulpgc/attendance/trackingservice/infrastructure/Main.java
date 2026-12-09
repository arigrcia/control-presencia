package software.ulpgc.attendance.trackingservice.infrastructure;

import software.ulpgc.attendance.trackingservice.architecture.ports.out.EventPublisher;
import software.ulpgc.attendance.trackingservice.architecture.ports.processing.TrackingEventDeserializer;
import software.ulpgc.attendance.trackingservice.architecture.usecases.RegisterPresenceUseCase;
import software.ulpgc.attendance.trackingservice.architecture.usecases.UseCase;
import software.ulpgc.attendance.trackingservice.infrastructure.adapters.activemq.ActiveMqEventPublisher;
import software.ulpgc.attendance.trackingservice.infrastructure.adapters.json.JsonEventSerializer;
import software.ulpgc.attendance.trackingservice.infrastructure.adapters.logging.LoggingEventPublisher;
import software.ulpgc.attendance.trackingservice.infrastructure.adapters.mock.MockDeviceReader;
import software.ulpgc.attendance.trackingservice.infrastructure.adapters.qr.QrTrackingEventDeserializer;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public final class Main {

    static void main() {
        Configuration configuration = Configuration.load("configuration.json");
        MockDeviceReader reader = new MockDeviceReader();
        TrackingEventDeserializer deserializer = new QrTrackingEventDeserializer("qr-reader-01");
        EventPublisher publisher = new LoggingEventPublisher(
                new ActiveMqEventPublisher(configuration.brokerUrl(), configuration.brokerTopic(), new JsonEventSerializer()));
        UseCase registerPresence = new RegisterPresenceUseCase(reader, deserializer, publisher);
        reader.listen(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registerPresence.execute();
            }
        });
    }
}