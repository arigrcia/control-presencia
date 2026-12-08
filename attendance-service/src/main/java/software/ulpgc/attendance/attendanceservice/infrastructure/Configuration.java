package software.ulpgc.attendance.attendanceservice.infrastructure;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;

public final class Configuration {
    private static final String DATABASE_PASSWORD_VARIABLE = "POSTGRES_PASSWORD";
    private final String brokerUrl;
    private final String brokerTopic;
    private final String clientId;
    private final String databaseUrl;
    private final String databaseUser;
    private final String databasePassword;
    private final ZoneId timeZone;

    private Configuration(String brokerUrl, String brokerTopic, String clientId,
                          String databaseUrl, String databaseUser, String databasePassword, ZoneId timeZone) {
        this.brokerUrl = brokerUrl;
        this.brokerTopic = brokerTopic;
        this.clientId = clientId;
        this.databaseUrl = databaseUrl;
        this.databaseUser = databaseUser;
        this.databasePassword = databasePassword;
        this.timeZone = timeZone;
    }

    public static Configuration load(String fileName) {
        InputStream resource = Configuration.class.getResourceAsStream("/" + fileName);
        if (resource == null) throw new IllegalStateException("Configuration file not found: " + fileName);
        JsonObject json = JsonParser.parseReader(new InputStreamReader(resource, StandardCharsets.UTF_8)).getAsJsonObject();
        return new Configuration(
                json.get("broker-url").getAsString(),
                json.get("broker-topic").getAsString(),
                json.get("client-id").getAsString(),
                json.get("database-url").getAsString(),
                json.get("database-user").getAsString(),
                readDatabasePassword(),
                ZoneId.of(json.get("time-zone").getAsString()));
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
}