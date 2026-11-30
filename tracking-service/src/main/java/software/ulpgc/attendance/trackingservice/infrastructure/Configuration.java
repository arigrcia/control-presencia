package software.ulpgc.attendance.trackingservice.infrastructure;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class Configuration {
    private final String brokerUrl;
    private final String brokerTopic;
    private final String employeeServiceUrl;
    private final String buildingServiceUrl;

    private Configuration(String brokerUrl, String brokerTopic, String employeeServiceUrl, String buildingServiceUrl) {
        this.brokerUrl = brokerUrl;
        this.brokerTopic = brokerTopic;
        this.employeeServiceUrl = employeeServiceUrl;
        this.buildingServiceUrl = buildingServiceUrl;
    }

    public static Configuration load(String fileName) {
        InputStream resource = Configuration.class.getResourceAsStream("/" + fileName);
        if (resource == null) throw new IllegalStateException("No se ha encontrado el fichero de configuración " + fileName);
        JsonObject json = JsonParser.parseReader(new InputStreamReader(resource, StandardCharsets.UTF_8)).getAsJsonObject();
        return new Configuration(
                json.get("broker-url").getAsString(),
                json.get("broker-topic").getAsString(),
                json.get("employee-service-url").getAsString(),
                json.get("building-service-url").getAsString());
    }

    public String brokerUrl() {
        return brokerUrl;
    }

    public String brokerTopic() {
        return brokerTopic;
    }

    public String employeeServiceUrl() {
        return employeeServiceUrl;
    }

    public String buildingServiceUrl() {
        return buildingServiceUrl;
    }
}