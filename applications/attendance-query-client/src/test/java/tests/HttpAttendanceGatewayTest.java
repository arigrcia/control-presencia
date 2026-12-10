package tests;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendancequeryclient.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendancequeryclient.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendancequeryclient.architecture.model.Incident;
import software.ulpgc.attendance.attendancequeryclient.architecture.ports.AttendanceGateway;
import software.ulpgc.attendance.attendancequeryclient.infrastructure.adapters.HttpAttendanceGateway;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class HttpAttendanceGatewayTest {
    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 7);
    private static final String EVALUATIONS = "[{\"employee\":\"E001\",\"date\":\"2026-12-07\",\"status\":\"Present\","
            + "\"expectedMinutes\":420,\"workedMinutes\":408,"
            + "\"incidents\":[{\"type\":\"LateArrival\",\"time\":\"2026-12-07T08:12\",\"justified\":false}]}]";
    private static final String CLOCK_EVENTS = "[{\"employee\":\"E001\",\"building\":\"B01\",\"time\":\"2026-12-07T08:12\",\"type\":\"In\"}]";
    private final List<String> requests = new CopyOnWriteArrayList<>();
    private HttpServer server;
    private AttendanceGateway gateway;

    @BeforeEach
    void startFakeAttendanceService() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/", this::answer);
        server.start();
        gateway = new HttpAttendanceGateway("http://localhost:" + server.getAddress().getPort());
    }

    @AfterEach
    void stopFakeAttendanceService() {
        server.stop(0);
    }

    @Test
    @DisplayName("Reads the evaluations of a period with their incidents")
    void reads_evaluations_of_a_period() {
        List<DailyEvaluation> evaluations = gateway.evaluations("E001", MONDAY, MONDAY.plusDays(4));

        assertThat(requests).containsExactly("GET /employees/E001/evaluations?from=2026-12-07&to=2026-12-11");
        assertThat(evaluations).containsExactly(new DailyEvaluation("E001", MONDAY, DailyEvaluation.Status.Present, 420, 408,
                List.of(new Incident(Incident.Type.LateArrival, LocalDateTime.of(2026, 12, 7, 8, 12), false))));
    }

    @Test
    @DisplayName("Reads the clock events of a day")
    void reads_clock_events_of_a_day() {
        List<ClockEvent> events = gateway.clockEvents("E001", MONDAY);

        assertThat(requests).containsExactly("GET /employees/E001/clock-events?date=2026-12-07");
        assertThat(events).containsExactly(new ClockEvent("E001", "B01", LocalDateTime.of(2026, 12, 7, 8, 12), ClockEvent.Type.In));
    }

    @Test
    @DisplayName("Shows the message of the error returned by the attendance service")
    void shows_error_message() {
        assertThatThrownBy(() -> gateway.evaluations("E999", MONDAY, MONDAY))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Employee not found: E999");
    }

    private void answer(HttpExchange exchange) throws IOException {
        String request = exchange.getRequestMethod() + " " + exchange.getRequestURI();
        requests.add(request);
        if (request.contains("E999")) respond(exchange, 404, "{\"error\":\"EmployeeNotFound\",\"message\":\"Employee not found: E999\"}");
        else if (request.contains("/evaluations")) respond(exchange, 200, EVALUATIONS);
        else respond(exchange, 200, CLOCK_EVENTS);
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}