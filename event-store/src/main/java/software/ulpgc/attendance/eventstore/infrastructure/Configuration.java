package software.ulpgc.attendance.eventstore.infrastructure;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class Configuration {
    private final String brokerUrl;
    private final String brokerTopic;
    private final String clientId;
    private final String datalakePath;

    private Configuration(String brokerUrl, String brokerTopic, String clientId, String datalakePath) {
        this.brokerUrl = brokerUrl;
        this.brokerTopic = brokerTopic;
        this.clientId = clientId;
        this.datalakePath = datalakePath;
    }

    public static Configuration load(String fileName) {
        InputStream resource = Configuration.class.getResourceAsStream("/" + fileName);
        if (resource == null) throw new IllegalStateException("Configuration file not found: " + fileName);
        JsonObject json = JsonParser.parseReader(new InputStreamReader(resource, StandardCharsets.UTF_8)).getAsJsonObject();
        return new Configuration(
                json.get("broker-url").getAsString(),
                json.get("broker-topic").getAsString(),
                json.get("client-id").getAsString(),
                json.get("datalake-path").getAsString());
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

    public String datalakePath() {
        return datalakePath;
    }
}