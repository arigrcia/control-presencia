package software.ulpgc.attendance.attendanceservice.architecture.usecases;

import software.ulpgc.attendance.attendanceservice.architecture.domain.ClockEventPolicy;
import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.ClockEventRepository;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.EmployeeRepository;

import java.time.LocalDate;
import java.util.List;

public final class RegisterClockEventUseCase {
    private final EmployeeRepository employees;
    private final ClockEventRepository clockEvents;
    private final ClockEventPolicy policy;

    public RegisterClockEventUseCase(EmployeeRepository employees, ClockEventRepository clockEvents, ClockEventPolicy policy) {
        this.employees = employees;
        this.clockEvents = clockEvents;
        this.policy = policy;
    }

    public void execute(ClockEvent event) {
        if (employees.getById(event.employee()).isEmpty())
            throw new DomainException(ErrorCode.EmployeeNotFound, "Employee not found: " + event.employee().value());
        policy.validate(previousEventsOf(event), event);
        clockEvents.save(event);
    }

    private List<ClockEvent> previousEventsOf(ClockEvent event) {
        LocalDate date = event.time().toLocalDate();
        List<ClockEvent> sameDayEvents = clockEvents.getByEmployeeAndDate(event.employee(), date);
        if (!sameDayEvents.isEmpty() || event.type() == ClockEvent.Type.In) return sameDayEvents;
        return clockEvents.getByEmployeeAndDate(event.employee(), date.minusDays(1));
    }
}