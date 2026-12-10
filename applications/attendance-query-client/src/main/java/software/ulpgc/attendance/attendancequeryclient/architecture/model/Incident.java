package software.ulpgc.attendance.attendancequeryclient.architecture.model;

import java.time.LocalDateTime;

public record Incident(Type type, LocalDateTime time, boolean justified) {
    public Incident {
        if (type == null) throw new IllegalArgumentException("Incident requires a type");
        if (time == null) throw new IllegalArgumentException("Incident requires a time");
    }

    public enum Type {
        LateArrival, EarlyDeparture, Absence, MissingClockOut
    }
}