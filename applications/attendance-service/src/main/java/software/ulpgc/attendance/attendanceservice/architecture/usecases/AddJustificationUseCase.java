package software.ulpgc.attendance.attendanceservice.architecture.usecases;

import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.Justification;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.EmployeeRepository;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.JustificationRepository;

public final class AddJustificationUseCase {
    private final EmployeeRepository employees;
    private final JustificationRepository justifications;

    public AddJustificationUseCase(EmployeeRepository employees, JustificationRepository justifications) {
        this.employees = employees;
        this.justifications = justifications;
    }

    public void execute(Justification justification) {
        if (employees.getById(justification.employee()).isEmpty())
            throw new DomainException(ErrorCode.EmployeeNotFound, "Employee not found: " + justification.employee().value());
        justifications.save(justification);
    }
}