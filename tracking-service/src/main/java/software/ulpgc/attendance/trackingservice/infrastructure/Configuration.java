package software.ulpgc.attendance.trackingservice.infrastructure;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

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
        try {
            JsonObject json = JsonParser.parseString(Files.readString(Path.of(fileName))).getAsJsonObject();
            return new Configuration(
                    json.get("broker-url").getAsString(),
                    json.get("broker-topic").getAsString(),
                    json.get("employee-service-url").getAsString(),
                    json.get("building-service-url").getAsString());
        } catch (IOException e) {
            throw new IllegalStateException("No se ha podido leer el fichero de configuración " + fileName, e);
        }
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