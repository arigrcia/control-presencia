package software.ulpgc.attendance.attendanceservice.architecture.model;

public record EmployeeId(String value) {
    public EmployeeId {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Employee id cannot be blank");
    }
}