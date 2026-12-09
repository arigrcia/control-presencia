package software.ulpgc.attendance.trackingservice.architecture.ports.out;

import software.ulpgc.attendance.trackingservice.architecture.model.Event;

public interface EventPublisher {
    void publish(Event event);
}