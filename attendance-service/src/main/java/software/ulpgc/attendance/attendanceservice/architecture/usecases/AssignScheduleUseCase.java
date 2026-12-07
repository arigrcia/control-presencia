package software.ulpgc.attendance.attendanceservice.architecture.usecases;

import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.EmployeeRepository;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.EmployeeScheduleRepository;

public final class AssignScheduleUseCase {
    private final EmployeeRepository employees;
    private final EmployeeScheduleRepository employeeSchedules;

    public AssignScheduleUseCase(EmployeeRepository employees, EmployeeScheduleRepository employeeSchedules) {
        this.employees = employees;
        this.employeeSchedules = employeeSchedules;
    }

    public void execute(EmployeeSchedule employeeSchedule) {
        if (employees.getById(employeeSchedule.employee()).isEmpty())
            throw new DomainException(ErrorCode.EmployeeNotFound, "Employee not found: " + employeeSchedule.employee().value());
        employeeSchedules.save(employeeSchedule);
    }
}