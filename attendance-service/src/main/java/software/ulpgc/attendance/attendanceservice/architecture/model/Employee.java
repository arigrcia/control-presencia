package software.ulpgc.attendance.attendanceservice.architecture.model;

public record Employee(EmployeeId id, String name) {
    public Employee {
        if (id == null) throw new IllegalArgumentException("Employee requires an id");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Employee requires a name");
    }
}