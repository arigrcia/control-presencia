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
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class AttendanceEvaluator {
    private final Duration tolerance;

    public AttendanceEvaluator(Duration tolerance) {
        if (tolerance == null || tolerance.isNegative()) throw new IllegalArgumentException("Attendance evaluator requires a non negative tolerance");
        this.tolerance = tolerance;
    }

    public DailyEvaluation evaluate(EmployeeId employee, LocalDate date, Schedule schedule, List<ClockEvent> events) {
        List<WorkPeriod> periods = schedule.calculatePeriods(date);
        WorkSessions workSessions = WorkSessions.from(events);
        List<Incident> incidents = Stream.concat(
                        periods.stream().flatMap(period -> evaluatePeriod(period, workSessions)),
                        workSessions.unclosedClockIn().map(clockIn -> new Incident(IncidentType.MissingClockOut, clockIn)).stream())
                .toList();
        return new DailyEvaluation(employee, date, determineStatus(periods, events),
                calculateExpectedTime(periods), workSessions.calculateWorkedTime(), incidents);
    }

    private Stream<Incident> evaluatePeriod(WorkPeriod period, WorkSessions workSessions) {
        List<WorkSession> attendedSessions = workSessions.sessions().stream()
                .filter(session -> overlaps(period, session))
                .toList();
        if (attendedSessions.isEmpty())
            return isOpenDuring(workSessions.unclosedClockIn(), period)
                    ? Stream.empty()
                    : Stream.of(new Incident(IncidentType.Absence, period.start()));
        return attendedSessions.stream().flatMap(session -> evaluateSession(period, session));
    }

    private Stream<Incident> evaluateSession(WorkPeriod period, WorkSession session) {
        Stream<Incident> lateArrival = session.clockIn().isAfter(period.start().plus(tolerance))
                ? Stream.of(new Incident(IncidentType.LateArrival, session.clockIn()))
                : Stream.empty();
        Stream<Incident> earlyDeparture = session.clockOut().isBefore(period.end().minus(tolerance))
                ? Stream.of(new Incident(IncidentType.EarlyDeparture, session.clockOut()))
                : Stream.empty();
        return Stream.concat(lateArrival, earlyDeparture);
    }

    private static boolean overlaps(WorkPeriod period, WorkSession session) {
        return session.clockIn().isBefore(period.end()) && session.clockOut().isAfter(period.start());
    }

    private static boolean isOpenDuring(Optional<LocalDateTime> unclosedClockIn, WorkPeriod period) {
        return unclosedClockIn.filter(clockIn -> clockIn.isBefore(period.end())).isPresent();
    }

    private static DayStatus determineStatus(List<WorkPeriod> periods, List<ClockEvent> events) {
        if (!events.isEmpty()) return DayStatus.Present;
        return periods.isEmpty() ? DayStatus.DayOff : DayStatus.Absent;
    }

    private static Duration calculateExpectedTime(List<WorkPeriod> periods) {
        return periods.stream()
                .map(WorkPeriod::duration)
                .reduce(Duration.ZERO, Duration::plus);
    }
}