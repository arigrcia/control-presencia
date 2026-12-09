package software.ulpgc.attendance.attendanceservice.architecture.usecases;

import software.ulpgc.attendance.attendanceservice.architecture.ports.in.EventSubscriber;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.EmployeeRepository;
import software.ulpgc.attendance.attendanceservice.architecture.ports.processing.EmployeeDeserializer;

public final class ListenEmployeeEventsUseCase {
    private final EventSubscriber subscriber;
    private final EmployeeDeserializer deserializer;
    private final EmployeeRepository employees;

    public ListenEmployeeEventsUseCase(EventSubscriber subscriber, EmployeeDeserializer deserializer,
                                       EmployeeRepository employees) {
        this.subscriber = subscriber;
        this.deserializer = deserializer;
        this.employees = employees;
    }

    public void execute() {
        subscriber.subscribe(json -> employees.save(deserializer.deserialize(json)));
    }
}