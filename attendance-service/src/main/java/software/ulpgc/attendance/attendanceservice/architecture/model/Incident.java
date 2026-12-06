package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.LocalDateTime;

public record Incident(IncidentType type, LocalDateTime time, boolean justified) {
    public Incident {
        if (type == null) throw new IllegalArgumentException("Incident requires a type");
        if (time == null) throw new IllegalArgumentException("Incident requires a time");
    }

    public Incident(IncidentType type, LocalDateTime time) {
        this(type, time, false);
    }

    public Incident justify() {
        return new Incident(type, time, true);
    }
}