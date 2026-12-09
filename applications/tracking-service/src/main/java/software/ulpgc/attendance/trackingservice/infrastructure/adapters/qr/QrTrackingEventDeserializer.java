package software.ulpgc.attendance.trackingservice.infrastructure.adapters.qr;

import software.ulpgc.attendance.trackingservice.architecture.model.TrackingEvent;
import software.ulpgc.attendance.trackingservice.architecture.ports.processing.TrackingEventDeserializer;

import java.time.Instant;

public final class QrTrackingEventDeserializer implements TrackingEventDeserializer {
    private static final String SEPARATOR = ";";
    private static final int FIELD_COUNT = 3;
    private final String sourceSystem;

    public QrTrackingEventDeserializer(String sourceSystem) {
        this.sourceSystem = sourceSystem;
    }

    @Override
    public TrackingEvent deserialize(String input) {
        String[] fields = input.split(SEPARATOR, -1);
        if (fields.length != FIELD_COUNT)
            throw new IllegalArgumentException("QR text must be employee;building;type but was: " + input);
        return new TrackingEvent(Instant.now(), sourceSystem, fields[1], fields[0], TrackingEvent.Type.valueOf(fields[2]));
    }
}