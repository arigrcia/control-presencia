package software.ulpgc.attendance.trackingservice.infrastructure.adapters.logging;

import software.ulpgc.attendance.trackingservice.architecture.model.Event;
import software.ulpgc.attendance.trackingservice.architecture.ports.out.EventPublisher;

public final class LoggingEventPublisher implements EventPublisher {
    private final EventPublisher publisher;

    public LoggingEventPublisher(EventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void publish(Event event) {
        System.out.println("Publicando evento: " + event);
        publisher.publish(event);
    }
}