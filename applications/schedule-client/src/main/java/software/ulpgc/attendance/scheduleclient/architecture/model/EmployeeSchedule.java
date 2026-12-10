package software.ulpgc.attendance.scheduleclient.architecture.model;

import java.time.LocalDate;

public record EmployeeSchedule(String employee, Schedule schedule, LocalDate start, LocalDate end) {
    public EmployeeSchedule {
        if (employee == null || employee.isBlank()) throw new IllegalArgumentException("Employee schedule requires an employee");
        if (schedule == null) throw new IllegalArgumentException("Employee schedule requires a schedule");
        if (start == null || end == null) throw new IllegalArgumentException("Employee schedule requires a start and an end date");
        if (end.isBefore(start)) throw new IllegalArgumentException("Employee schedule cannot end before it starts");
    }
}