package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

public record DailyEvaluation(EmployeeId employee, LocalDate date, DayStatus status,
                              Duration expectedTime, Duration workedTime, List<Incident> incidents) {
    public DailyEvaluation {
        if (employee == null || date == null || status == null)
            throw new IllegalArgumentException("Daily evaluation requires an employee, a date and a status");
        if (expectedTime == null || workedTime == null)
            throw new IllegalArgumentException("Daily evaluation requires expected and worked time");
        if (incidents == null) throw new IllegalArgumentException("Daily evaluation requires a list of incidents");
        incidents = List.copyOf(incidents);
    }

    public boolean hasIncidents() {
        return !incidents.isEmpty();
    }
}