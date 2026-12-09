package software.ulpgc.attendance.trackingservice.infrastructure.adapters.mock;

import software.ulpgc.attendance.trackingservice.architecture.model.Event;
import software.ulpgc.attendance.trackingservice.architecture.ports.out.EventPublisher;

public final class MockEventPublisher implements EventPublisher {
    @Override
    public void publish(Event event) {
        System.out.println(event);
    }
}