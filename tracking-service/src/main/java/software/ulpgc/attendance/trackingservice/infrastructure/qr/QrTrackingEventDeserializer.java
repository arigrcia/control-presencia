package software.ulpgc.attendance.trackingservice.infrastructure.qr;

import software.ulpgc.attendance.trackingservice.architecture.model.TrackingEvent;
import software.ulpgc.attendance.trackingservice.architecture.ports.processing.TrackingEventDeserializer;

import java.time.Instant;

public final class QrTrackingEventDeserializer implements TrackingEventDeserializer {
    private static final String SEPARATOR = ";";

    @Override
    public TrackingEvent deserialize(String input) {
        String[] fields = input.split(SEPARATOR);
        return new TrackingEvent(Instant.now(), fields[1], fields[0], TrackingEvent.Type.valueOf(fields[2]));
    }
}