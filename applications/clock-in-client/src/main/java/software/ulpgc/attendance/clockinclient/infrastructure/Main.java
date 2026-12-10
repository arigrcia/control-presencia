package software.ulpgc.attendance.clockinclient.infrastructure;

import software.ulpgc.attendance.clockinclient.infrastructure.adapters.HttpAttendanceGateway;
import software.ulpgc.attendance.clockinclient.infrastructure.swing.ClockInFrame;

import javax.swing.SwingUtilities;

public final class Main {

    static void main() {
        Configuration configuration = Configuration.load("/configuration.json");
        SwingUtilities.invokeLater(() -> new ClockInFrame(new HttpAttendanceGateway(configuration.attendance())).start());
    }
}