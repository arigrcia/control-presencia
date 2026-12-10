package software.ulpgc.attendance.attendancequeryclient.architecture.model;

import java.time.LocalDateTime;

public record ClockEvent(String employee, String building, LocalDateTime time, Type type) {
    public ClockEvent {
        if (employee == null || employee.isBlank()) throw new IllegalArgumentException("Clock event requires an employee");
        if (building == null || building.isBlank()) throw new IllegalArgumentException("Clock event requires a building");
        if (time == null) throw new IllegalArgumentException("Clock event requires a time");
        if (type == null) throw new IllegalArgumentException("Clock event requires a type In or Out");
    }

    public enum Type {
        In, Out
    }
}