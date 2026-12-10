package software.ulpgc.attendance.attendanceservice.architecture.usecases;

import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.ClockEventRepository;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.EmployeeRepository;

import java.time.LocalDate;
import java.util.List;

public final class ListClockEventsUseCase {
    private final EmployeeRepository employees;
    private final ClockEventRepository clockEvents;

    public ListClockEventsUseCase(EmployeeRepository employees, ClockEventRepository clockEvents) {
        this.employees = employees;
        this.clockEvents = clockEvents;
    }

    public List<ClockEvent> execute(EmployeeId employee, LocalDate date) {
        if (employees.getById(employee).isEmpty())
            throw new DomainException(ErrorCode.EmployeeNotFound, "Employee not found: " + employee.value());
        return clockEvents.getByEmployeeAndDate(employee, date);
    }
}