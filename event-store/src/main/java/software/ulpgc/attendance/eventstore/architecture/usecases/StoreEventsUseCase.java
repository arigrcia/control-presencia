package software.ulpgc.attendance.eventstore.architecture.usecases;

import software.ulpgc.attendance.eventstore.architecture.ports.in.EventSubscriber;
import software.ulpgc.attendance.eventstore.architecture.ports.out.EventStore;

public final class StoreEventsUseCase implements UseCase {
    private final EventSubscriber subscriber;
    private final EventStore store;

    public StoreEventsUseCase(EventSubscriber subscriber, EventStore store) {
        this.subscriber = subscriber;
        this.store = store;
    }

    @Override
    public void execute() {
        subscriber.subscribe(store::store);
    }
}