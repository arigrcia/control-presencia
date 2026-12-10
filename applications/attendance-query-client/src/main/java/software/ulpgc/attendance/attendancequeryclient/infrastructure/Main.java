package software.ulpgc.attendance.attendancequeryclient.infrastructure;

import software.ulpgc.attendance.attendancequeryclient.infrastructure.adapters.HttpAttendanceGateway;
import software.ulpgc.attendance.attendancequeryclient.infrastructure.swing.AttendanceQueryFrame;

import javax.swing.SwingUtilities;

public final class Main {

    static void main() {
        Configuration configuration = Configuration.load("/configuration.json");
        SwingUtilities.invokeLater(() -> new AttendanceQueryFrame(new HttpAttendanceGateway(configuration.attendance())).start());
    }
}