package software.ulpgc.attendance.attendanceservice.architecture.ports.out;

import software.ulpgc.attendance.attendanceservice.architecture.model.Employee;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;

import java.util.Optional;

public interface EmployeeRepository {
    void save(Employee employee);

    Optional<Employee> getById(EmployeeId id);
}