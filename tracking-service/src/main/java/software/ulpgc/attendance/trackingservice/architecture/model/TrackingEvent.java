package software.ulpgc.attendance.trackingservice.architecture.model;

import java.time.Instant;

public record TrackingEvent(Instant ts, String building, String employee, Type type) implements Event {

    public enum Type {
        In, Out
    }
}