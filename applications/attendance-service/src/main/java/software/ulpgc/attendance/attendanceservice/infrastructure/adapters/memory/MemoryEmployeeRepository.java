package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory;

import software.ulpgc.attendance.attendanceservice.architecture.model.Employee;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.EmployeeRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class MemoryEmployeeRepository implements EmployeeRepository {
    private final Map<EmployeeId, Employee> employees = new ConcurrentHashMap<>();

    @Override
    public void save(Employee employee) {
        employees.put(employee.id(), employee);
    }

    @Override
    public Optional<Employee> getById(EmployeeId id) {
        return Optional.ofNullable(employees.get(id));
    }
}