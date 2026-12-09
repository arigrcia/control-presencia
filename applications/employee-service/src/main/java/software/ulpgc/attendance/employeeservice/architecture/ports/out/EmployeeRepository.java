package software.ulpgc.attendance.employeeservice.architecture.ports.out;

import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.model.EmployeeId;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository {
    void save(Employee employee);

    Optional<Employee> getById(EmployeeId id);

    List<Employee> getAll();
}