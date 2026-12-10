package software.ulpgc.attendance.attendancequeryclient.infrastructure.adapters;

import software.ulpgc.attendance.attendancequeryclient.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendancequeryclient.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendancequeryclient.architecture.ports.AttendanceGateway;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public record MockAttendanceGateway(List<DailyEvaluation> storedEvaluations, List<ClockEvent> storedClockEvents)
        implements AttendanceGateway {
    public MockAttendanceGateway {
        storedEvaluations = List.copyOf(storedEvaluations);
        storedClockEvents = List.copyOf(storedClockEvents);
    }

    @Override
    public List<DailyEvaluation> evaluations(String employee, LocalDate from, LocalDate to) {
        return storedEvaluations.stream()
                .filter(evaluation -> evaluation.employee().equals(employee))
                .filter(evaluation -> !evaluation.date().isBefore(from) && !evaluation.date().isAfter(to))
                .sorted(Comparator.comparing(DailyEvaluation::date))
                .toList();
    }

    @Override
    public List<ClockEvent> clockEvents(String employee, LocalDate date) {
        return storedClockEvents.stream()
                .filter(event -> event.employee().equals(employee))
                .filter(event -> event.time().toLocalDate().equals(date))
                .sorted(Comparator.comparing(ClockEvent::time))
                .toList();
    }
}