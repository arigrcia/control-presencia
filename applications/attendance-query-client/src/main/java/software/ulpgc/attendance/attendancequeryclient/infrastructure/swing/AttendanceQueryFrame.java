package software.ulpgc.attendance.attendancequeryclient.infrastructure.swing;

import software.ulpgc.attendance.attendancequeryclient.architecture.model.AttendanceSummary;
import software.ulpgc.attendance.attendancequeryclient.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendancequeryclient.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendancequeryclient.architecture.model.Incident;
import software.ulpgc.attendance.attendancequeryclient.architecture.ports.AttendanceGateway;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class AttendanceQueryFrame {
    private static final String TITLE = "Attendance query";
    private static final String ALL_DAYS = "All days";
    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");
    private static final String[] COLUMNS = {"Date", "Status", "Expected", "Worked", "Incidents"};
    private final AttendanceGateway attendance;
    private final JFrame frame = new JFrame(TITLE);
    private final JTextField employee = new JTextField("E001", 8);
    private final JTextField from = new JTextField(LocalDate.now().minusDays(6).toString(), 8);
    private final JTextField to = new JTextField(LocalDate.now().toString(), 8);
    private final JComboBox<String> incident = new JComboBox<>(incidentOptions());
    private final DefaultTableModel days = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(days);
    private final DefaultListModel<String> clockEvents = new DefaultListModel<>();
    private final JLabel summary = new JLabel("Enter an employee and a period and press Search");
    private final List<LocalDate> shownDates = new ArrayList<>();

    public AttendanceQueryFrame(AttendanceGateway attendance) {
        this.attendance = attendance;
    }

    public void start() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) showClockEvents();
        });
        JSplitPane center = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(table), titled(new JScrollPane(new JList<>(clockEvents)), "Clock events of the selected day"));
        center.setResizeWeight(0.7);
        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(filters(), BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);
        content.add(summary, BorderLayout.SOUTH);
        frame.setContentPane(content);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(760, 480);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel filters() {
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.add(new JLabel("Employee"));
        filters.add(employee);
        filters.add(new JLabel("From"));
        filters.add(from);
        filters.add(new JLabel("To"));
        filters.add(to);
        filters.add(incident);
        JButton search = new JButton("Search");
        search.addActionListener(event -> search());
        filters.add(search);
        return filters;
    }

    private static JScrollPane titled(JScrollPane pane, String title) {
        pane.setBorder(BorderFactory.createTitledBorder(title));
        return pane;
    }

    private static String[] incidentOptions() {
        return Stream.concat(Stream.of(ALL_DAYS), Stream.of(Incident.Type.values()).map(Enum::name)).toArray(String[]::new);
    }

    private void search() {
        attempt(() -> {
            List<DailyEvaluation> evaluations = attendance.evaluations(employee(),
                            LocalDate.parse(from.getText().trim()), LocalDate.parse(to.getText().trim())).stream()
                    .filter(this::matchesIncident)
                    .toList();
            days.setRowCount(0);
            shownDates.clear();
            clockEvents.clear();
            evaluations.forEach(this::addRow);
            summary.setText(describe(AttendanceSummary.of(evaluations)));
        });
    }

    private boolean matchesIncident(DailyEvaluation evaluation) {
        String selected = (String) incident.getSelectedItem();
        return ALL_DAYS.equals(selected) || evaluation.has(Incident.Type.valueOf(selected));
    }

    private void addRow(DailyEvaluation evaluation) {
        shownDates.add(evaluation.date());
        days.addRow(new Object[]{evaluation.date(), evaluation.status(), hours(evaluation.expectedMinutes()),
                hours(evaluation.workedMinutes()), describe(evaluation.incidents())});
    }

    private void showClockEvents() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        attempt(() -> {
            clockEvents.clear();
            attendance.clockEvents(employee(), shownDates.get(row)).forEach(event ->
                    clockEvents.addElement(event.time().format(HOUR) + "   " + event.type() + "   " + event.building()));
        });
    }

    private static String describe(List<Incident> incidents) {
        return incidents.stream()
                .map(incident -> incident.type() + " " + incident.time().format(HOUR) + (incident.justified() ? " (justified)" : ""))
                .collect(Collectors.joining(", "));
    }

    private static String describe(AttendanceSummary summary) {
        return summary.days() + " days   " + summary.present() + " present   " + summary.absent() + " absent   "
                + hours(summary.workedMinutes()) + " worked   " + summary.incidents() + " incidents";
    }

    private static String hours(int minutes) {
        return "%d:%02d".formatted(minutes / 60, minutes % 60);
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