package software.ulpgc.attendance.trackingservice.architecture.model;

import java.time.Instant;

public interface Event {
    Instant ts();

    String ss();
}