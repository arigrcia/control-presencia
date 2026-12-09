package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory;

import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.ClockEventRepository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class MemoryClockEventRepository implements ClockEventRepository {
    private final List<ClockEvent> events = new CopyOnWriteArrayList<>();

    @Override
    public void save(ClockEvent event) {
        events.add(event);
    }

    @Override
    public List<ClockEvent> getByEmployeeAndDate(EmployeeId employee, LocalDate date) {
        return events.stream()
                .filter(event -> event.employee().equals(employee))
                .filter(event -> event.time().toLocalDate().equals(date))
                .sorted(Comparator.comparing(ClockEvent::time))
                .toList();
    }
}