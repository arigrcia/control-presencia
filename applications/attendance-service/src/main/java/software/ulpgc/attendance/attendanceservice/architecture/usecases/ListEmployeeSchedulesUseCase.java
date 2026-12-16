package software.ulpgc.attendance.attendanceservice.architecture.usecases;

import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.EmployeeRepository;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.EmployeeScheduleRepository;

import java.util.List;

public final class ListEmployeeSchedulesUseCase {
    private final EmployeeRepository employees;
    private final EmployeeScheduleRepository employeeSchedules;

    public ListEmployeeSchedulesUseCase(EmployeeRepository employees, EmployeeScheduleRepository employeeSchedules) {
        this.employees = employees;
        this.employeeSchedules = employeeSchedules;
    }

    public List<EmployeeSchedule> execute(EmployeeId employee) {
        if (employees.getById(employee).isEmpty())
            throw new DomainException(ErrorCode.EmployeeNotFound, "Employee not found: " + employee.value());
        return employeeSchedules.getByEmployee(employee);
    }
}