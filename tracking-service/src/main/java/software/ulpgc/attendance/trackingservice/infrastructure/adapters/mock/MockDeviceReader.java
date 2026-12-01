package software.ulpgc.attendance.trackingservice.infrastructure.adapters.mock;

import software.ulpgc.attendance.trackingservice.architecture.ports.in.DeviceReader;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;

public final class MockDeviceReader implements DeviceReader {
    @Override
    public String read() {
        return "E001;B01;In";
    }

    public void onRead(ActionListener listener) {
        SwingUtilities.invokeLater(() -> showWindow(listener));
    }

    private static void showWindow(ActionListener listener) {
        JFrame frame = new JFrame("Lector de fichajes");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(300, 200);
        frame.setLayout(new FlowLayout());
        JButton button = new JButton("Fichar");
        button.addActionListener(listener);
        frame.add(button);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}