package software.ulpgc.attendance.eventstore.architecture.ports.in;

import java.util.function.Consumer;

public interface EventSubscriber {
    void subscribe(Consumer<String> listener);
}