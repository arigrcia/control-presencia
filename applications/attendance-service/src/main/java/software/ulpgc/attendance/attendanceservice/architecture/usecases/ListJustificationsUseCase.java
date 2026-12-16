package software.ulpgc.attendance.attendanceservice.architecture.usecases;

import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.Justification;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.EmployeeRepository;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.JustificationRepository;

import java.util.List;

public final class ListJustificationsUseCase {
    private final EmployeeRepository employees;
    private final JustificationRepository justifications;

    public ListJustificationsUseCase(EmployeeRepository employees, JustificationRepository justifications) {
        this.employees = employees;
        this.justifications = justifications;
    }

    public List<Justification> execute(EmployeeId employee) {
        if (employees.getById(employee).isEmpty())
            throw new DomainException(ErrorCode.EmployeeNotFound, "Employee not found: " + employee.value());
        return justifications.getByEmployee(employee);
    }
}