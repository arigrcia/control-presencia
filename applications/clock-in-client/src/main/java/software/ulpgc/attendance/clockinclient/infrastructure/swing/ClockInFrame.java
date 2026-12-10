package software.ulpgc.attendance.clockinclient.infrastructure.swing;

import software.ulpgc.attendance.clockinclient.architecture.model.ClockEvent;
import software.ulpgc.attendance.clockinclient.architecture.model.Presence;
import software.ulpgc.attendance.clockinclient.architecture.ports.AttendanceGateway;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class ClockInFrame {
    private static final String TITLE = "Clock in";
    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");
    private final AttendanceGateway attendance;
    private final JFrame frame = new JFrame(TITLE);
    private final JTextField employee = new JTextField("E001", 10);
    private final JTextField building = new JTextField("B01", 10);
    private final JLabel status = new JLabel("Enter an employee and press Refresh");
    private final DefaultListModel<String> events = new DefaultListModel<>();

    public ClockInFrame(AttendanceGateway attendance) {
        this.attendance = attendance;
    }

    public void start() {
        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(header(), BorderLayout.NORTH);
        content.add(new JScrollPane(new JList<>(events)), BorderLayout.CENTER);
        frame.setContentPane(content);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(420, 360);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel header() {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Employee"));
        form.add(employee);
        form.add(new JLabel("Building"));
        form.add(building);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(button("Clock in", () -> clock(ClockEvent.Type.In)));
        buttons.add(button("Clock out", () -> clock(ClockEvent.Type.Out)));
        buttons.add(button("Refresh", this::refresh));
        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.add(form, BorderLayout.NORTH);
        header.add(buttons, BorderLayout.CENTER);
        header.add(status, BorderLayout.SOUTH);
        return header;
    }

    private static JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(event -> action.run());
        return button;
    }

    private void clock(ClockEvent.Type type) {
        attempt(() -> {
            attendance.register(new ClockEvent(employee(), building.getText().trim(), LocalDateTime.now(), type));
            refresh();
        });
    }

    private void refresh() {
        attempt(() -> {
            List<ClockEvent> today = attendance.clockEvents(employee(), LocalDate.now());
            events.clear();
            today.forEach(event -> events.addElement(event.time().format(HOUR) + "   " + event.type() + "   " + event.building()));
            status.setText(describe(Presence.of(today)));
        });
    }

    private String describe(Presence presence) {
        return switch (presence.state()) {
            case Inside -> employee() + " is in since " + presence.since().format(HOUR);
            case Outside -> employee() + " is out since " + presence.since().format(HOUR);
            case NotClockedIn -> employee() + " has not clocked in today";
        };
    }

    private String employee() {
        return employee.getText().trim();
    }

    private void attempt(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(frame, e.getMessage(), TITLE, JOptionPane.ERROR_MESSAGE);
        }
    }
}