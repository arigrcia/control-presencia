package software.ulpgc.attendance.scheduleclient.infrastructure.swing;

import software.ulpgc.attendance.scheduleclient.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.EmployeeSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.RotatingShiftSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.Schedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.SplitSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.TimeSlot;
import software.ulpgc.attendance.scheduleclient.architecture.ports.ScheduleGateway;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class ScheduleFrame {
    private static final String TITLE = "Schedules";
    private static final String CONTINUOUS = "Continuous";
    private static final String SPLIT = "Split";
    private static final String ROTATING_SHIFT = "Rotating shift";
    private static final String ON_CALL = "On call";
    private static final Set<DayOfWeek> WEEKDAYS = Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);
    private final ScheduleGateway schedules;
    private final JFrame frame = new JFrame(TITLE);
    private final JTextField employee = new JTextField("E001", 8);
    private final JTextField start = new JTextField(LocalDate.now().toString(), 8);
    private final JTextField end = new JTextField(LocalDate.now().plusMonths(6).toString(), 8);
    private final JComboBox<String> type = new JComboBox<>(new String[]{CONTINUOUS, SPLIT, ROTATING_SHIFT, ON_CALL});
    private final JTextField continuousSlot = new JTextField("08:00-15:00");
    private final List<JCheckBox> continuousDays = dayBoxes();
    private final JTextField firstSlot = new JTextField("10:00-14:00");
    private final JTextField secondSlot = new JTextField("19:00-23:00");
    private final List<JCheckBox> splitDays = dayBoxes();
    private final JTextField cycleStart = new JTextField(LocalDate.now().toString());
    private final JTextField cycle = new JTextField("07:00-15:00, 15:00-23:00, 23:00-07:00, off, off");
    private final JTextField onCallStart = new JTextField("20:00");
    private final JTextField onCallHours = new JTextField("12");
    private final JTextField dutyDates = new JTextField(LocalDate.now().plusDays(1) + ", " + LocalDate.now().plusDays(8));
    private final JLabel status = new JLabel("Choose a type of schedule, fill it in and press Assign");
    private final DefaultListModel<String> assigned = new DefaultListModel<>();
    private final Map<String, Supplier<Schedule>> builders = Map.of(
            CONTINUOUS, this::continuous,
            SPLIT, this::split,
            ROTATING_SHIFT, this::rotatingShift,
            ON_CALL, this::onCall);

    public ScheduleFrame(ScheduleGateway schedules) {
        this.schedules = schedules;
    }

    public void start() {
        CardLayout cards = new CardLayout();
        JPanel forms = new JPanel(cards);
        forms.add(form(row("Time slot", continuousSlot), row("Working days", days(continuousDays))), CONTINUOUS);
        forms.add(form(row("First slot", firstSlot), row("Second slot", secondSlot), row("Working days", days(splitDays))), SPLIT);
        forms.add(form(row("Cycle start", cycleStart), row("Cycle (slot or off)", cycle)), ROTATING_SHIFT);
        forms.add(form(row("Start time", onCallStart), row("Length in hours", onCallHours), row("Duty dates", dutyDates)), ON_CALL);
        type.addActionListener(event -> cards.show(forms, (String) type.getSelectedItem()));
        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(header(), BorderLayout.NORTH);
        content.add(forms, BorderLayout.CENTER);
        content.add(footer(), BorderLayout.SOUTH);
        frame.setContentPane(content);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(860, 460);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel header() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        header.add(new JLabel("Employee"));
        header.add(employee);
        header.add(new JLabel("From"));
        header.add(start);
        header.add(new JLabel("To"));
        header.add(end);
        header.add(type);
        JButton assign = new JButton("Assign");
        assign.addActionListener(event -> assign());
        header.add(assign);
        JButton show = new JButton("Show");
        show.addActionListener(event -> showSchedules());
        header.add(show);
        return header;
    }

    private JPanel footer() {
        JScrollPane list = new JScrollPane(new JList<>(assigned));
        list.setBorder(BorderFactory.createTitledBorder("Assigned schedules, the last one applies when they overlap"));
        list.setPreferredSize(new Dimension(0, 150));
        JPanel footer = new JPanel(new BorderLayout(8, 8));
        footer.add(status, BorderLayout.NORTH);
        footer.add(list, BorderLayout.CENTER);
        return footer;
    }

    private static JComponent[] row(String label, JComponent field) {
        return new JComponent[]{new JLabel(label), field};
    }

    private static JPanel form(JComponent[]... rows) {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        Stream.of(rows).flatMap(Stream::of).forEach(form::add);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(form, BorderLayout.NORTH);
        return wrapper;
    }

    private static List<JCheckBox> dayBoxes() {
        return Stream.of(DayOfWeek.values())
                .map(day -> new JCheckBox(day.name().substring(0, 3), WEEKDAYS.contains(day)))
                .toList();
    }

    private static JPanel days(List<JCheckBox> boxes) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        boxes.forEach(panel::add);
        return panel;
    }

    private static Set<DayOfWeek> selected(List<JCheckBox> boxes) {
        return Stream.of(DayOfWeek.values())
                .filter(day -> boxes.get(day.ordinal()).isSelected())
                .collect(Collectors.toSet());
    }

    private void assign() {
        attempt(() -> {
            EmployeeSchedule employeeSchedule = new EmployeeSchedule(employee(),
                    builders.get((String) type.getSelectedItem()).get(),
                    LocalDate.parse(start.getText().trim()), LocalDate.parse(end.getText().trim()));
            schedules.assign(employeeSchedule);
            listSchedules();
            status.setText(type.getSelectedItem() + " schedule assigned to " + employeeSchedule.employee()
                    + " from " + employeeSchedule.start() + " to " + employeeSchedule.end());
        });
    }

    private void showSchedules() {
        attempt(() -> {
            listSchedules();
            status.setText("Schedules assigned to " + employee() + ": " + assigned.size());
        });
    }

    private void listSchedules() {
        assigned.clear();
        schedules.schedules(employee()).forEach(employeeSchedule -> assigned.addElement(describe(employeeSchedule)));
    }

    private static String describe(EmployeeSchedule employeeSchedule) {
        return employeeSchedule.start() + " to " + employeeSchedule.end() + "   " + describe(employeeSchedule.schedule());
    }

    private static String describe(Schedule schedule) {
        return switch (schedule) {
            case ContinuousSchedule(var slot, var workingDays) -> "Continuous " + slot + " on " + describe(workingDays);
            case SplitSchedule(var firstSlot, var secondSlot, var workingDays) ->
                    "Split " + firstSlot + " and " + secondSlot + " on " + describe(workingDays);
            case RotatingShiftSchedule(var cycleStart, var cycle) -> "Rotating shift from " + cycleStart + ": "
                    + cycle.stream().map(day -> day.map(TimeSlot::toString).orElse("off")).collect(Collectors.joining(", "));
            case OnCallSchedule(var start, var length, var dutyDates) -> "On call at " + start + " for " + length.toHours() + " hours on "
                    + dutyDates.stream().sorted().map(LocalDate::toString).collect(Collectors.joining(", "));
        };
    }

    private static String describe(Set<DayOfWeek> days) {
        return days.stream().sorted().map(day -> day.name().substring(0, 3)).collect(Collectors.joining(" "));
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

    private Schedule continuous() {
        return new ContinuousSchedule(TimeSlot.parse(continuousSlot.getText()), selected(continuousDays));
    }

    private Schedule split() {
        return new SplitSchedule(TimeSlot.parse(firstSlot.getText()), TimeSlot.parse(secondSlot.getText()), selected(splitDays));
    }

    private Schedule rotatingShift() {
        return new RotatingShiftSchedule(LocalDate.parse(cycleStart.getText().trim()), RotatingShiftSchedule.cycleOf(cycle.getText()));
    }

    private Schedule onCall() {
        return new OnCallSchedule(LocalTime.parse(onCallStart.getText().trim()),
                Duration.ofHours(Long.parseLong(onCallHours.getText().trim())), OnCallSchedule.datesOf(dutyDates.getText()));
    }
}