package software.ulpgc.attendance.attendanceservice.architecture.ports.in;

import java.util.function.Consumer;

public interface EventSubscriber {
    void subscribe(Consumer<String> listener);
}