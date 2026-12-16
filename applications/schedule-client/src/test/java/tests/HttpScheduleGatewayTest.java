package tests;

import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleclient.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.EmployeeSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.RotatingShiftSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.Schedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.SplitSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.TimeSlot;
import software.ulpgc.attendance.scheduleclient.architecture.ports.ScheduleGateway;
import software.ulpgc.attendance.scheduleclient.infrastructure.adapters.HttpScheduleGateway;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class HttpScheduleGatewayTest {
    private static final LocalDate START = LocalDate.of(2026, 12, 1);
    private static final LocalDate END = LocalDate.of(2027, 6, 30);
    private static final String PERIOD = ",\"start\":\"2026-12-01\",\"end\":\"2027-06-30\"}";
    private static final String ASSIGNED_SCHEDULES = "["
            + "{\"schedule\":{\"type\":\"Continuous\",\"slot\":{\"start\":\"08:00\",\"end\":\"15:00\"},\"workingDays\":[\"MONDAY\"]}" + PERIOD + ","
            + "{\"schedule\":{\"type\":\"Split\",\"firstSlot\":{\"start\":\"10:00\",\"end\":\"14:00\"},"
            + "\"secondSlot\":{\"start\":\"19:00\",\"end\":\"23:00\"},\"workingDays\":[\"SATURDAY\"]}" + PERIOD + ","
            + "{\"schedule\":{\"type\":\"RotatingShift\",\"cycleStart\":\"2026-12-01\","
            + "\"cycle\":[{\"start\":\"07:00\",\"end\":\"15:00\"},null]}" + PERIOD + ","
            + "{\"schedule\":{\"type\":\"OnCall\",\"start\":\"20:00\",\"length\":\"PT12H\",\"dutyDates\":[\"2026-12-11\"]}" + PERIOD
            + "]";
    private final List<String> requests = new CopyOnWriteArrayList<>();
    private final List<String> bodies = new CopyOnWriteArrayList<>();
    private HttpServer server;
    private ScheduleGateway gateway;

    @BeforeEach
    void startFakeAttendanceService() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/", this::answer);
        server.start();
        gateway = new HttpScheduleGateway("http://localhost:" + server.getAddress().getPort());
    }

    @AfterEach
    void stopFakeAttendanceService() {
        server.stop(0);
    }

    @Test
    @DisplayName("Posts a continuous schedule with its period to the employee schedules")
    void posts_continuous_schedule() {
        assign("E001", new ContinuousSchedule(TimeSlot.parse("08:00-15:00"), Set.of(DayOfWeek.TUESDAY, DayOfWeek.MONDAY)));

        assertThat(requests).containsExactly("POST /employees/E001/schedules");
        assertThat(sentBody()).isEqualTo("{\"schedule\":{\"type\":\"Continuous\",\"slot\":{\"start\":\"08:00\",\"end\":\"15:00\"},"
                + "\"workingDays\":[\"MONDAY\",\"TUESDAY\"]},\"start\":\"2026-12-01\",\"end\":\"2027-06-30\"}");
    }

    @Test
    @DisplayName("Sends a split schedule with its two slots")
    void sends_split_schedule() {
        assign("E002", new SplitSchedule(TimeSlot.parse("10:00-14:00"), TimeSlot.parse("19:00-23:00"), Set.of(DayOfWeek.SATURDAY)));

        assertThat(sentSchedule()).isEqualTo("{\"type\":\"Split\",\"firstSlot\":{\"start\":\"10:00\",\"end\":\"14:00\"},"
                + "\"secondSlot\":{\"start\":\"19:00\",\"end\":\"23:00\"},\"workingDays\":[\"SATURDAY\"]}");
    }

    @Test
    @DisplayName("Sends a rotating shift schedule with null for days off")
    void sends_rotating_shift_schedule() {
        assign("E003", new RotatingShiftSchedule(START, RotatingShiftSchedule.cycleOf("07:00-15:00, off")));

        assertThat(sentSchedule()).isEqualTo("{\"type\":\"RotatingShift\",\"cycleStart\":\"2026-12-01\","
                + "\"cycle\":[{\"start\":\"07:00\",\"end\":\"15:00\"},null]}");
    }

    @Test
    @DisplayName("Sends an on-call schedule with its length as an ISO duration")
    void sends_on_call_schedule() {
        assign("E004", new OnCallSchedule(LocalTime.of(20, 0), Duration.ofHours(12),
                Set.of(LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 11))));

        assertThat(sentSchedule()).isEqualTo("{\"type\":\"OnCall\",\"start\":\"20:00\",\"length\":\"PT12H\","
                + "\"dutyDates\":[\"2026-12-11\",\"2026-12-18\"]}");
    }

    @Test
    @DisplayName("Reads the assigned schedules of every type with their period")
    void reads_assigned_schedules() {
        List<EmployeeSchedule> schedules = gateway.schedules("E001");

        assertThat(requests).containsExactly("GET /employees/E001/schedules");
        assertThat(schedules).containsExactly(
                new EmployeeSchedule("E001", new ContinuousSchedule(TimeSlot.parse("08:00-15:00"), Set.of(DayOfWeek.MONDAY)), START, END),
                new EmployeeSchedule("E001", new SplitSchedule(TimeSlot.parse("10:00-14:00"), TimeSlot.parse("19:00-23:00"),
                        Set.of(DayOfWeek.SATURDAY)), START, END),
                new EmployeeSchedule("E001", new RotatingShiftSchedule(START, RotatingShiftSchedule.cycleOf("07:00-15:00, off")), START, END),
                new EmployeeSchedule("E001", new OnCallSchedule(LocalTime.of(20, 0), Duration.ofHours(12),
                        Set.of(LocalDate.of(2026, 12, 11))), START, END));
    }

    @Test
    @DisplayName("Shows the message of the error returned by the attendance service")
    void shows_error_message() {
        assertThatThrownBy(() -> assign("E999", new ContinuousSchedule(TimeSlot.parse("08:00-15:00"), Set.of(DayOfWeek.MONDAY))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Employee not found: E999");
    }

    private void assign(String employee, Schedule schedule) {
        gateway.assign(new EmployeeSchedule(employee, schedule, START, END));
    }

    private String sentBody() {
        return bodies.getFirst();
    }

    private String sentSchedule() {
        return JsonParser.parseString(sentBody()).getAsJsonObject().get("schedule").toString();
    }

    private void answer(HttpExchange exchange) throws IOException {
        String request = exchange.getRequestMethod() + " " + exchange.getRequestURI();
        requests.add(request);
        bodies.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        if (request.contains("E999")) respond(exchange, 404, "{\"error\":\"EmployeeNotFound\",\"message\":\"Employee not found: E999\"}");
        else if (request.startsWith("GET")) respond(exchange, 200, ASSIGNED_SCHEDULES);
        else respond(exchange, 201, "{\"status\":\"created\"}");
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}