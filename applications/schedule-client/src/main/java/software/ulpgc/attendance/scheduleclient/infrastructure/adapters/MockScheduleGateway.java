package software.ulpgc.attendance.scheduleclient.infrastructure.adapters;

import software.ulpgc.attendance.scheduleclient.architecture.model.EmployeeSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.ports.ScheduleGateway;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class MockScheduleGateway implements ScheduleGateway {
    private final List<EmployeeSchedule> assigned = new CopyOnWriteArrayList<>();

    @Override
    public void assign(EmployeeSchedule employeeSchedule) {
        assigned.add(employeeSchedule);
    }

    @Override
    public List<EmployeeSchedule> schedules(String employee) {
        return assigned.stream()
                .filter(employeeSchedule -> employeeSchedule.employee().equals(employee))
                .toList();
    }

    public List<EmployeeSchedule> assigned() {
        return List.copyOf(assigned);
    }
}