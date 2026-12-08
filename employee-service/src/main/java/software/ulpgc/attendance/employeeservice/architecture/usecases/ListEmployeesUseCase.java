package software.ulpgc.attendance.employeeservice.architecture.usecases;

import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.ports.out.EmployeeRepository;

import java.util.Comparator;
import java.util.List;

public final class ListEmployeesUseCase {
    private final EmployeeRepository employees;

    public ListEmployeesUseCase(EmployeeRepository employees) {
        this.employees = employees;
    }

    public List<Employee> execute() {
        return employees.getAll().stream()
                .sorted(Comparator.comparing(employee -> employee.id().value()))
                .toList();
    }
}