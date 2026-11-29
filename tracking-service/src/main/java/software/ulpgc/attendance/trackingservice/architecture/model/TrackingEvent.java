package software.ulpgc.attendance.trackingservice.architecture.model;

import java.time.Instant;

public record TrackingEvent(Instant ts, String building, String employee, Type type) implements Event {

    public TrackingEvent {
        if (ts == null) throw new IllegalArgumentException("El fichaje necesita la fecha y hora");
        if (isBlank(building)) throw new IllegalArgumentException("El fichaje necesita el edificio");
        if (isBlank(employee)) throw new IllegalArgumentException("El fichaje necesita el empleado");
        if (type == null) throw new IllegalArgumentException("El fichaje necesita el tipo In u Out");
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public enum Type {
        In, Out
    }
}