package software.ulpgc.attendance.attendanceservice.architecture.domain;

public final class DomainException extends RuntimeException {
    private final ErrorCode code;

    public DomainException(ErrorCode code, String message) {
        super(message);
        if (code == null) throw new IllegalArgumentException("Domain exception requires an error code");
        this.code = code;
    }

    public ErrorCode code() {
        return code;
    }
}