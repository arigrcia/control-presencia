package software.ulpgc.attendance.employeeservice.architecture.usecases;

import software.ulpgc.attendance.employeeservice.architecture.domain.DomainException;
import software.ulpgc.attendance.employeeservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.employeeservice.architecture.ports.out.EmployeeRepository;

public final class GetEmployeeUseCase {
    private final EmployeeRepository employees;

    public GetEmployeeUseCase(EmployeeRepository employees) {
        this.employees = employees;
    }

    public Employee execute(EmployeeId id) {
        return employees.getById(id)
                .orElseThrow(() -> new DomainException(ErrorCode.EmployeeNotFound, "Employee not found: " + id.value()));
    }
}