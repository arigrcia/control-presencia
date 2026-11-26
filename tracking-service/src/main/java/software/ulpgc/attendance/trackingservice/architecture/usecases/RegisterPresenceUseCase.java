package software.ulpgc.attendance.trackingservice.architecture.usecases;

import software.ulpgc.attendance.trackingservice.architecture.model.TrackingEvent;
import software.ulpgc.attendance.trackingservice.architecture.ports.in.DeviceReader;
import software.ulpgc.attendance.trackingservice.architecture.ports.out.EventPublisher;
import software.ulpgc.attendance.trackingservice.architecture.ports.processing.TrackingEventDeserializer;

public final class RegisterPresenceUseCase implements UseCase {
    private final DeviceReader reader;
    private final TrackingEventDeserializer deserializer;
    private final EventPublisher publisher;

    public RegisterPresenceUseCase(DeviceReader reader, TrackingEventDeserializer deserializer, EventPublisher publisher) {
        this.reader = reader;
        this.deserializer = deserializer;
        this.publisher = publisher;
    }

    @Override
    public void execute() {
        String reading = reader.read();
        TrackingEvent event = deserializer.deserialize(reading);
        publisher.publish(event);
    }
}