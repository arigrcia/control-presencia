package software.ulpgc.attendance.trackingservice.architecture.ports.processing;

import software.ulpgc.attendance.trackingservice.architecture.model.TrackingEvent;

public interface TrackingEventDeserializer {
    TrackingEvent deserialize(String input);
}