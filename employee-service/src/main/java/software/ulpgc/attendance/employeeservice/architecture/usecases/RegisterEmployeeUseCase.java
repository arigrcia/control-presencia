package software.ulpgc.attendance.employeeservice.architecture.usecases;

import software.ulpgc.attendance.employeeservice.architecture.domain.DomainException;
import software.ulpgc.attendance.employeeservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.ports.out.EmployeePublisher;
import software.ulpgc.attendance.employeeservice.architecture.ports.out.EmployeeRepository;

public final class RegisterEmployeeUseCase {
    private final EmployeeRepository employees;
    private final EmployeePublisher publisher;

    public RegisterEmployeeUseCase(EmployeeRepository employees, EmployeePublisher publisher) {
        this.employees = employees;
        this.publisher = publisher;
    }

    public void execute(Employee employee) {
        if (employees.getById(employee.id()).isPresent())
            throw new DomainException(ErrorCode.DuplicateEmployee, "Employee already exists: " + employee.id().value());
        employees.save(employee);
        publisher.publish(employee);
    }
}