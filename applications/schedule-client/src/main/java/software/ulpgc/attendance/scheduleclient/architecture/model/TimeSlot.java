package software.ulpgc.attendance.scheduleclient.architecture.model;

import java.time.LocalTime;

public record TimeSlot(LocalTime start, LocalTime end) {
    public TimeSlot {
        if (start == null || end == null) throw new IllegalArgumentException("Time slot requires a start and an end");
        if (start.equals(end)) throw new IllegalArgumentException("Time slot cannot start and end at the same time");
    }

    public static TimeSlot parse(String text) {
        String[] times = text.trim().split("-");
        if (times.length != 2) throw new IllegalArgumentException("Time slot must look like 08:00-15:00: " + text.trim());
        return new TimeSlot(LocalTime.parse(times[0].trim()), LocalTime.parse(times[1].trim()));
    }

    @Override
    public String toString() {
        return start + "-" + end;
    }
}