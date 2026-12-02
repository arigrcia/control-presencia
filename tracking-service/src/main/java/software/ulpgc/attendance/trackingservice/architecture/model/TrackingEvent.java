package software.ulpgc.attendance.trackingservice.architecture.model;

import java.time.Instant;

public record TrackingEvent(Instant ts, String ss, String building, String employee, Type type) implements Event {

    public TrackingEvent {
        if (ts == null) throw new IllegalArgumentException("Tracking event requires a timestamp");
        if (isBlank(ss)) throw new IllegalArgumentException("Tracking event requires a source system");
        if (isBlank(building)) throw new IllegalArgumentException("Tracking event requires a building");
        if (isBlank(employee)) throw new IllegalArgumentException("Tracking event requires an employee");
        if (type == null) throw new IllegalArgumentException("Tracking event requires a type In or Out");
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public enum Type {
        In, Out
    }
}