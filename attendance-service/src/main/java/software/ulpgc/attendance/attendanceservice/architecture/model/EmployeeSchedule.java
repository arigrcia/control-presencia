package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.LocalDate;

public record EmployeeSchedule(EmployeeId employee, Schedule schedule, DateRange period) {
    public EmployeeSchedule {
        if (employee == null) throw new IllegalArgumentException("Employee schedule requires an employee");
        if (schedule == null) throw new IllegalArgumentException("Employee schedule requires a schedule");
        if (period == null) throw new IllegalArgumentException("Employee schedule requires a period");
    }

    public boolean appliesTo(LocalDate date) {
        return period.contains(date);
    }
}