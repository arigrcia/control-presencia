package software.ulpgc.attendance.attendancequeryclient.architecture.model;

import java.time.LocalDate;
import java.util.List;

public record DailyEvaluation(String employee, LocalDate date, Status status,
                              int expectedMinutes, int workedMinutes, List<Incident> incidents) {
    public DailyEvaluation {
        if (employee == null || employee.isBlank()) throw new IllegalArgumentException("Daily evaluation requires an employee");
        if (date == null) throw new IllegalArgumentException("Daily evaluation requires a date");
        if (status == null) throw new IllegalArgumentException("Daily evaluation requires a status");
        if (incidents == null) throw new IllegalArgumentException("Daily evaluation requires a list of incidents");
        incidents = List.copyOf(incidents);
    }

    public boolean has(Incident.Type type) {
        return incidents.stream().anyMatch(incident -> incident.type() == type);
    }

    public enum Status {
        Present, Absent, DayOff, Holiday
    }
}