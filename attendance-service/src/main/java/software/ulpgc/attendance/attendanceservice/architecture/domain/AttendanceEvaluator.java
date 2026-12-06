package software.ulpgc.attendance.attendanceservice.architecture.domain;

import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendanceservice.architecture.model.DayStatus;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.Incident;
import software.ulpgc.attendance.attendanceservice.architecture.model.IncidentType;
import software.ulpgc.attendance.attendanceservice.architecture.model.Schedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.WorkPeriod;
import software.ulpgc.attendance.attendanceservice.architecture.model.WorkSession;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class AttendanceEvaluator {
    private final Duration tolerance;

    public AttendanceEvaluator(Duration tolerance) {
        if (tolerance == null || tolerance.isNegative()) throw new IllegalArgumentException("Attendance evaluator requires a non negative tolerance");
        this.tolerance = tolerance;
    }

    public DailyEvaluation evaluate(EmployeeId employee, LocalDate date, Schedule schedule, List<ClockEvent> events) {
        List<WorkPeriod> periods = schedule.calculatePeriods(date);
        WorkSessions workSessions = WorkSessions.from(events);
        List<Incident> incidents = new ArrayList<>();
        for (WorkPeriod period : periods) {
            boolean attended = false;
            for (WorkSession session : workSessions.sessions()) {
                if (overlaps(period, session)) {
                    attended = true;
                    if (session.clockIn().isAfter(period.start().plus(tolerance)))
                        incidents.add(new Incident(IncidentType.LateArrival, session.clockIn()));
                    if (session.clockOut().isBefore(period.end().minus(tolerance)))
                        incidents.add(new Incident(IncidentType.EarlyDeparture, session.clockOut()));
                }
            }
            if (!attended && !isOpenDuring(workSessions.unclosedClockIn(), period))
                incidents.add(new Incident(IncidentType.Absence, period.start()));
        }
        workSessions.unclosedClockIn()
                .ifPresent(clockIn -> incidents.add(new Incident(IncidentType.MissingClockOut, clockIn)));
        return new DailyEvaluation(employee, date, determineStatus(periods, events),
                calculateExpectedTime(periods), workSessions.calculateWorkedTime(), incidents);
    }

    private static boolean overlaps(WorkPeriod period, WorkSession session) {
        return session.clockIn().isBefore(period.end()) && session.clockOut().isAfter(period.start());
    }

    private static boolean isOpenDuring(Optional<LocalDateTime> unclosedClockIn, WorkPeriod period) {
        return unclosedClockIn.isPresent() && unclosedClockIn.get().isBefore(period.end());
    }

    private static DayStatus determineStatus(List<WorkPeriod> periods, List<ClockEvent> events) {
        if (!events.isEmpty()) return DayStatus.Present;
        return periods.isEmpty() ? DayStatus.DayOff : DayStatus.Absent;
    }

    private static Duration calculateExpectedTime(List<WorkPeriod> periods) {
        Duration total = Duration.ZERO;
        for (WorkPeriod period : periods) total = total.plus(period.duration());
        return total;
    }
}