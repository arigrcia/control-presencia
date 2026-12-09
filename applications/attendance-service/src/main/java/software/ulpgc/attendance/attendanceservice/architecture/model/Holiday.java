package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.LocalDate;

public record Holiday(LocalDate date, String name) {
    public Holiday {
        if (date == null) throw new IllegalArgumentException("Holiday requires a date");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Holiday requires a name");
    }
}