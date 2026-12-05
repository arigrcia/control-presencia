package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.LocalDateTime;

public record Incident(IncidentType type, LocalDateTime time) {
    public Incident {
        if (type == null) throw new IllegalArgumentException("Incident requires a type");
        if (time == null) throw new IllegalArgumentException("Incident requires a time");
    }
}