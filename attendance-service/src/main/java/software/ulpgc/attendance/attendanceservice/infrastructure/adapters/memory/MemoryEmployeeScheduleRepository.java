package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory;

import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.EmployeeScheduleRepository;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class MemoryEmployeeScheduleRepository implements EmployeeScheduleRepository {
    private final List<EmployeeSchedule> employeeSchedules = new CopyOnWriteArrayList<>();

    @Override
    public void save(EmployeeSchedule employeeSchedule) {
        employeeSchedules.add(employeeSchedule);
    }

    @Override
    public List<EmployeeSchedule> getByEmployee(EmployeeId employee) {
        return employeeSchedules.stream()
                .filter(employeeSchedule -> employeeSchedule.employee().equals(employee))
                .toList();
    }
}