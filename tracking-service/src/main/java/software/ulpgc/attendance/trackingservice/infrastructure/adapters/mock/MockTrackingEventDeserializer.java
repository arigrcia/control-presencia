package software.ulpgc.attendance.trackingservice.infrastructure.adapters.mock;

import software.ulpgc.attendance.trackingservice.architecture.model.TrackingEvent;
import software.ulpgc.attendance.trackingservice.architecture.ports.processing.TrackingEventDeserializer;

import java.time.Instant;

public final class MockTrackingEventDeserializer implements TrackingEventDeserializer {
    @Override
    public TrackingEvent deserialize(String input) {
        return new TrackingEvent(Instant.now(), "mock-device", "B01", input, TrackingEvent.Type.In);
    }
}