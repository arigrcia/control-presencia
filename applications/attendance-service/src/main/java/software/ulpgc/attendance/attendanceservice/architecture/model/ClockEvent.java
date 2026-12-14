package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.LocalDateTime;

public record ClockEvent(EmployeeId employee, String building, String source, LocalDateTime time, Type type) {
    public ClockEvent {
        if (employee == null) throw new IllegalArgumentException("Clock event requires an employee");
        if (building == null || building.isBlank()) throw new IllegalArgumentException("Clock event requires a building");
        if (source == null || source.isBlank()) throw new IllegalArgumentException("Clock event requires a source");
        if (time == null) throw new IllegalArgumentException("Clock event requires a time");
        if (type == null) throw new IllegalArgumentException("Clock event requires a type In or Out");
    }

    public enum Type {
        In, Out
    }
}