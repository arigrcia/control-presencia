package software.ulpgc.attendance.attendanceservice.architecture.usecases;

import software.ulpgc.attendance.attendanceservice.architecture.domain.AttendanceEvaluator;
import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.Schedule;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.ClockEventRepository;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.EmployeeRepository;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.EmployeeScheduleRepository;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.JustificationRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

public final class EvaluateDayUseCase {
    private final EmployeeRepository employees;
    private final EmployeeScheduleRepository employeeSchedules;
    private final ClockEventRepository clockEvents;
    private final JustificationRepository justifications;
    private final AttendanceEvaluator evaluator;

    public EvaluateDayUseCase(EmployeeRepository employees, EmployeeScheduleRepository employeeSchedules,
                              ClockEventRepository clockEvents, JustificationRepository justifications,
                              AttendanceEvaluator evaluator) {
        this.employees = employees;
        this.employeeSchedules = employeeSchedules;
        this.clockEvents = clockEvents;
        this.justifications = justifications;
        this.evaluator = evaluator;
    }

    public DailyEvaluation execute(EmployeeId employee, LocalDate date) {
        if (employees.getById(employee).isEmpty())
            throw new DomainException(ErrorCode.EmployeeNotFound, "Employee not found: " + employee.value());
        return evaluator.evaluate(employee, date, scheduleOf(employee, date),
                clockEventsOf(employee, date), justifications.getByEmployee(employee));
    }

    private List<ClockEvent> clockEventsOf(EmployeeId employee, LocalDate date) {
        List<ClockEvent> events = clockEvents.getByEmployeeAndDate(employee, date).stream()
                .dropWhile(EvaluateDayUseCase::isClockOut)
                .toList();
        if (events.isEmpty() || isClockOut(events.getLast())) return events;
        return Stream.concat(events.stream(), clockOutOfNextDay(employee, date)).toList();
    }

    private Stream<ClockEvent> clockOutOfNextDay(EmployeeId employee, LocalDate date) {
        return clockEvents.getByEmployeeAndDate(employee, date.plusDays(1)).stream()
                .limit(1)
                .filter(EvaluateDayUseCase::isClockOut);
    }

    private static boolean isClockOut(ClockEvent event) {
        return event.type() == ClockEvent.Type.Out;
    }

    private Schedule scheduleOf(EmployeeId employee, LocalDate date) {
        List<EmployeeSchedule> assignedSchedules = employeeSchedules.getByEmployee(employee);
        if (assignedSchedules.isEmpty())
            throw new DomainException(ErrorCode.ScheduleNotAssigned, "No schedule assigned to employee " + employee.value());
        return assignedSchedules.stream()
                .filter(employeeSchedule -> employeeSchedule.appliesTo(date))
                .map(EmployeeSchedule::schedule)
                .reduce((previous, latest) -> latest)
                .orElseThrow(() -> new DomainException(ErrorCode.DateOutOfRange,
                        "No schedule of employee " + employee.value() + " covers " + date));
    }
}