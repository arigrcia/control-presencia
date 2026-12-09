package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.LocalDate;

public record Justification(EmployeeId employee, LocalDate date, String reason) {
    public Justification {
        if (employee == null) throw new IllegalArgumentException("Justification requires an employee");
        if (date == null) throw new IllegalArgumentException("Justification requires a date");
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("Justification requires a reason");
    }

    public boolean covers(EmployeeId employee, LocalDate date) {
        return this.employee.equals(employee) && this.date.equals(date);
    }
}