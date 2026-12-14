package software.ulpgc.attendance.attendanceservice.architecture.domain;

import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendanceservice.architecture.model.DayStatus;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.Holiday;
import software.ulpgc.attendance.attendanceservice.architecture.model.Incident;
import software.ulpgc.attendance.attendanceservice.architecture.model.IncidentType;
import software.ulpgc.attendance.attendanceservice.architecture.model.Justification;
import software.ulpgc.attendance.attendanceservice.architecture.model.Schedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.WorkPeriod;
import software.ulpgc.attendance.attendanceservice.architecture.model.WorkSession;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class AttendanceEvaluator {
    private final Duration tolerance;
    private final Set<LocalDate> holidays;

    public AttendanceEvaluator(Duration tolerance) {
        this(tolerance, List.of());
    }

    public AttendanceEvaluator(Duration tolerance, List<Holiday> holidays) {
        if (tolerance == null || tolerance.isNegative()) throw new IllegalArgumentException("Attendance evaluator requires a non negative tolerance");
        if (holidays == null) throw new IllegalArgumentException("Attendance evaluator requires a list of holidays");
        this.tolerance = tolerance;
        this.holidays = holidays.stream().map(Holiday::date).collect(Collectors.toUnmodifiableSet());
    }

    public DailyEvaluation evaluate(EmployeeId employee, LocalDate date, Schedule schedule, List<ClockEvent> events) {
        return evaluate(employee, date, schedule, events, List.of());
    }

    public DailyEvaluation evaluate(EmployeeId employee, LocalDate date, Schedule schedule,
                                    List<ClockEvent> events, List<Justification> justifications) {
        boolean isHoliday = holidays.contains(date);
        boolean isJustified = justifications.stream().anyMatch(justification -> justification.covers(employee, date));
        List<WorkPeriod> periods = isHoliday ? List.of() : schedule.calculatePeriods(date);
        WorkSessions workSessions = WorkSessions.from(events);
        List<Incident> incidents = Stream.concat(
                        periods.stream().flatMap(period -> evaluatePeriod(period, workSessions)),
                        workSessions.unclosedClockIn().map(clockIn -> new Incident(IncidentType.MissingClockOut, clockIn)).stream())
                .map(incident -> isJustified ? incident.justify() : incident)
                .toList();
        return new DailyEvaluation(employee, date, determineStatus(isHoliday, periods, events),
                calculateExpectedTime(periods), workSessions.calculateWorkedTime(), incidents);
    }

    private Stream<Incident> evaluatePeriod(WorkPeriod period, WorkSessions workSessions) {
        List<WorkSession> attendedSessions = workSessions.sessions().stream()
                .filter(session -> overlaps(period, session))
                .toList();
        Optional<LocalDateTime> openClockIn = workSessions.unclosedClockIn()
                .filter(clockIn -> clockIn.isBefore(period.end()));
        if (attendedSessions.isEmpty() && openClockIn.isEmpty())
            return Stream.of(new Incident(IncidentType.Absence, period.start()));
        return Stream.concat(
                detectLateArrival(period, attendedSessions, openClockIn),
                openClockIn.isPresent() ? Stream.empty() : detectEarlyDeparture(period, attendedSessions));
    }

    private Stream<Incident> detectLateArrival(WorkPeriod period, List<WorkSession> sessions, Optional<LocalDateTime> openClockIn) {
        return sessions.stream()
                .map(WorkSession::clockIn)
                .findFirst()
                .or(() -> openClockIn)
                .filter(arrival -> arrival.isAfter(period.start().plus(tolerance)))
                .map(arrival -> new Incident(IncidentType.LateArrival, arrival))
                .stream();
    }

    private Stream<Incident> detectEarlyDeparture(WorkPeriod period, List<WorkSession> sessions) {
        return Stream.of(sessions.getLast().clockOut())
                .filter(departure -> departure.isBefore(period.end().minus(tolerance)))
                .map(departure -> new Incident(IncidentType.EarlyDeparture, departure));
    }

    private static boolean overlaps(WorkPeriod period, WorkSession session) {
        return session.clockIn().isBefore(period.end()) && session.clockOut().isAfter(period.start());
    }

    private static DayStatus determineStatus(boolean isHoliday, List<WorkPeriod> periods, List<ClockEvent> events) {
        if (!events.isEmpty()) return DayStatus.Present;
        if (isHoliday) return DayStatus.Holiday;
        return periods.isEmpty() ? DayStatus.DayOff : DayStatus.Absent;
    }

    private static Duration calculateExpectedTime(List<WorkPeriod> periods) {
        return periods.stream()
                .map(WorkPeriod::duration)
                .reduce(Duration.ZERO, Duration::plus);
    }
}