package software.ulpgc.attendance.eventstore.infrastructure;

import software.ulpgc.attendance.eventstore.architecture.usecases.StoreEventsUseCase;
import software.ulpgc.attendance.eventstore.architecture.usecases.UseCase;
import software.ulpgc.attendance.eventstore.infrastructure.adapters.activemq.ActiveMqEventSubscriber;
import software.ulpgc.attendance.eventstore.infrastructure.adapters.datalake.DatalakeEventStore;

import java.nio.file.Path;

public final class Main {

    static void main() {
        Configuration configuration = Configuration.load("configuration.json");
        UseCase storeEvents = new StoreEventsUseCase(
                new ActiveMqEventSubscriber(configuration.brokerUrl(), configuration.brokerTopic(), configuration.clientId()),
                new DatalakeEventStore(Path.of(configuration.datalakePath())));
        storeEvents.execute();
    }
}