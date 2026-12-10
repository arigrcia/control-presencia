package software.ulpgc.attendance.clockinclient.infrastructure.adapters;

import software.ulpgc.attendance.clockinclient.architecture.model.ClockEvent;
import software.ulpgc.attendance.clockinclient.architecture.ports.AttendanceGateway;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class MockAttendanceGateway implements AttendanceGateway {
    private final List<ClockEvent> events = new CopyOnWriteArrayList<>();

    @Override
    public void register(ClockEvent event) {
        events.add(event);
    }

    @Override
    public List<ClockEvent> clockEvents(String employee, LocalDate date) {
        return events.stream()
                .filter(event -> event.employee().equals(employee))
                .filter(event -> event.time().toLocalDate().equals(date))
                .sorted(Comparator.comparing(ClockEvent::time))
                .toList();
    }
}