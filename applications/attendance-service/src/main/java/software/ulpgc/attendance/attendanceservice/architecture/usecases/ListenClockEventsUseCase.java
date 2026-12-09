package software.ulpgc.attendance.attendanceservice.architecture.usecases;

import software.ulpgc.attendance.attendanceservice.architecture.ports.in.EventSubscriber;
import software.ulpgc.attendance.attendanceservice.architecture.ports.processing.ClockEventDeserializer;

public final class ListenClockEventsUseCase {
    private final EventSubscriber subscriber;
    private final ClockEventDeserializer deserializer;
    private final RegisterClockEventUseCase registerClockEvent;

    public ListenClockEventsUseCase(EventSubscriber subscriber, ClockEventDeserializer deserializer,
                                    RegisterClockEventUseCase registerClockEvent) {
        this.subscriber = subscriber;
        this.deserializer = deserializer;
        this.registerClockEvent = registerClockEvent;
    }

    public void execute() {
        subscriber.subscribe(json -> registerClockEvent.execute(deserializer.deserialize(json)));
    }
}