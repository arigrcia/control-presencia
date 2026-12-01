package software.ulpgc.attendance.trackingservice.infrastructure;

import software.ulpgc.attendance.trackingservice.architecture.ports.out.EventPublisher;
import software.ulpgc.attendance.trackingservice.architecture.ports.processing.TrackingEventDeserializer;
import software.ulpgc.attendance.trackingservice.architecture.usecases.RegisterPresenceUseCase;
import software.ulpgc.attendance.trackingservice.architecture.usecases.UseCase;
import software.ulpgc.attendance.trackingservice.infrastructure.adapters.mock.MockDeviceReader;
import software.ulpgc.attendance.trackingservice.infrastructure.adapters.mock.MockEventPublisher;
import software.ulpgc.attendance.trackingservice.infrastructure.adapters.qr.QrTrackingEventDeserializer;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public final class Main {

    static void main() {
        MockDeviceReader reader = new MockDeviceReader();
        TrackingEventDeserializer deserializer = new QrTrackingEventDeserializer();
        EventPublisher publisher = new MockEventPublisher();
        UseCase registerPresence = new RegisterPresenceUseCase(reader, deserializer, publisher);
        reader.onRead(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registerPresence.execute();
            }
        });
    }
}