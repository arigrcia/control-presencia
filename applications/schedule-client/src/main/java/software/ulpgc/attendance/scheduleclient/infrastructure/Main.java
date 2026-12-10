package software.ulpgc.attendance.scheduleclient.infrastructure;

import software.ulpgc.attendance.scheduleclient.infrastructure.adapters.HttpScheduleGateway;
import software.ulpgc.attendance.scheduleclient.infrastructure.swing.ScheduleFrame;

import javax.swing.SwingUtilities;

public final class Main {

    static void main() {
        Configuration configuration = Configuration.load("/configuration.json");
        SwingUtilities.invokeLater(() -> new ScheduleFrame(new HttpScheduleGateway(configuration.attendance())).start());
    }
}