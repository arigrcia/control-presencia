package software.ulpgc.attendance.eventstore.architecture.ports.out;

public interface EventStore {
    void store(String event);
}