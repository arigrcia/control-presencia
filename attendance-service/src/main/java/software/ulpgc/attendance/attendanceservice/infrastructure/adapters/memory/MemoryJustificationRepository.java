package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory;

import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.Justification;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.JustificationRepository;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class MemoryJustificationRepository implements JustificationRepository {
    private final List<Justification> justifications = new CopyOnWriteArrayList<>();

    @Override
    public void save(Justification justification) {
        justifications.add(justification);
    }

    @Override
    public List<Justification> getByEmployee(EmployeeId employee) {
        return justifications.stream()
                .filter(justification -> justification.employee().equals(employee))
                .toList();
    }
}