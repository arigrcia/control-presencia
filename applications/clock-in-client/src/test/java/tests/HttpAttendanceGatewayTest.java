package tests;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockinclient.architecture.model.ClockEvent;
import software.ulpgc.attendance.clockinclient.architecture.ports.AttendanceGateway;
import software.ulpgc.attendance.clockinclient.infrastructure.adapters.HttpAttendanceGateway;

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
    private final List<String> requests = new CopyOnWriteArrayList<>();
    private final List<String> bodies = new CopyOnWriteArrayList<>();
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
    @DisplayName("Registering a clock event posts it as JSON to the attendance service")
    void registers_clock_event() {
        gateway.register(new ClockEvent("E001", "B01", LocalDateTime.of(2026, 12, 7, 8, 0), ClockEvent.Type.In));

        assertThat(requests).containsExactly("POST /clock-events");
        JsonObject body = JsonParser.parseString(bodies.getFirst()).getAsJsonObject();
        assertThat(body.get("employee").getAsString()).isEqualTo("E001");
        assertThat(body.get("building").getAsString()).isEqualTo("B01");
        assertThat(body.get("type").getAsString()).isEqualTo("In");
        assertThat(body.get("ss").getAsString()).isEqualTo("clock-in-client");
        assertThat(body.has("ts")).isTrue();
    }

    @Test
    @DisplayName("Lists the clock events of a day returned by the attendance service")
    void lists_clock_events_of_a_day() {
        List<ClockEvent> events = gateway.clockEvents("E001", LocalDate.of(2026, 12, 7));

        assertThat(requests).containsExactly("GET /employees/E001/clock-events?date=2026-12-07");
        assertThat(events).containsExactly(new ClockEvent("E001", "B01", LocalDateTime.of(2026, 12, 7, 8, 12), ClockEvent.Type.In));
    }

    @Test
    @DisplayName("Shows the message of the error returned by the attendance service")
    void shows_error_message() {
        assertThatThrownBy(() -> gateway.clockEvents("E999", LocalDate.of(2026, 12, 7)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Employee not found: E999");
    }

    private void answer(HttpExchange exchange) throws IOException {
        String request = exchange.getRequestMethod() + " " + exchange.getRequestURI();
        requests.add(request);
        bodies.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        if (request.contains("E999")) respond(exchange, 404, "{\"error\":\"EmployeeNotFound\",\"message\":\"Employee not found: E999\"}");
        else if (request.startsWith("GET")) respond(exchange, 200, "[{\"employee\":\"E001\",\"building\":\"B01\",\"time\":\"2026-12-07T08:12\",\"type\":\"In\"}]");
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