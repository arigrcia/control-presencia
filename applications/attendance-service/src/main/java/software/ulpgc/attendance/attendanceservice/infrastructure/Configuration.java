package software.ulpgc.attendance.attendanceservice.infrastructure;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.attendance.attendanceservice.architecture.model.Holiday;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

public final class Configuration {
    private static final String DATABASE_PASSWORD_VARIABLE = "POSTGRES_PASSWORD";
    private final String brokerUrl;
    private final String brokerTopic;
    private final String clientId;
    private final String employeeTopic;
    private final String employeeClientId;
    private final String databaseUrl;
    private final String databaseUser;
    private final String databasePassword;
    private final ZoneId timeZone;
    private final int apiPort;
    private final Duration tolerance;
    private final List<Holiday> holidays;

    private Configuration(String brokerUrl, String brokerTopic, String clientId,
                          String employeeTopic, String employeeClientId,
                          String databaseUrl, String databaseUser, String databasePassword, ZoneId timeZone,
                          int apiPort, Duration tolerance, List<Holiday> holidays) {
        this.brokerUrl = brokerUrl;
        this.brokerTopic = brokerTopic;
        this.clientId = clientId;
        this.employeeTopic = employeeTopic;
        this.employeeClientId = employeeClientId;
        this.databaseUrl = databaseUrl;
        this.databaseUser = databaseUser;
        this.databasePassword = databasePassword;
        this.timeZone = timeZone;
        this.apiPort = apiPort;
        this.tolerance = tolerance;
        this.holidays = List.copyOf(holidays);
    }

    public static Configuration load(String fileName) {
        InputStream resource = Configuration.class.getResourceAsStream("/" + fileName);
        if (resource == null) throw new IllegalStateException("Configuration file not found: " + fileName);
        JsonObject json = JsonParser.parseReader(new InputStreamReader(resource, StandardCharsets.UTF_8)).getAsJsonObject();
        return new Configuration(
                json.get("broker-url").getAsString(),
                json.get("broker-topic").getAsString(),
                json.get("client-id").getAsString(),
                json.get("employee-topic").getAsString(),
                json.get("employee-client-id").getAsString(),
                json.get("database-url").getAsString(),
                json.get("database-user").getAsString(),
                readDatabasePassword(),
                ZoneId.of(json.get("time-zone").getAsString()),
                json.get("api-port").getAsInt(),
                Duration.ofMinutes(json.get("tolerance-minutes").getAsLong()),
                holidaysFrom(json.getAsJsonArray("holidays")));
    }

    private static List<Holiday> holidaysFrom(JsonArray array) {
        return array.asList().stream()
                .map(element -> element.getAsJsonObject())
                .map(holiday -> new Holiday(LocalDate.parse(holiday.get("date").getAsString()), holiday.get("name").getAsString()))
                .toList();
    }

    private static String readDatabasePassword() {
        String password = System.getenv(DATABASE_PASSWORD_VARIABLE);
        if (password == null || password.isBlank())
            throw new IllegalStateException("Environment variable " + DATABASE_PASSWORD_VARIABLE + " is not set");
        return password;
    }

    public String brokerUrl() {
        return brokerUrl;
    }

    public String brokerTopic() {
        return brokerTopic;
    }

    public String clientId() {
        return clientId;
    }

    public String employeeTopic() {
        return employeeTopic;
    }

    public String employeeClientId() {
        return employeeClientId;
    }

    public String databaseUrl() {
        return databaseUrl;
    }

    public String databaseUser() {
        return databaseUser;
    }

    public String databasePassword() {
        return databasePassword;
    }

    public ZoneId timeZone() {
        return timeZone;
    }

    public int apiPort() {
        return apiPort;
    }

    public Duration tolerance() {
        return tolerance;
    }

    public List<Holiday> holidays() {
        return holidays;
    }
}