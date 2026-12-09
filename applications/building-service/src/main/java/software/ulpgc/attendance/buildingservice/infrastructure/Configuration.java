package software.ulpgc.attendance.buildingservice.infrastructure;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public final class Configuration {
    private final Path dataFile;
    private final int apiPort;

    private Configuration(Path dataFile, int apiPort) {
        this.dataFile = dataFile;
        this.apiPort = apiPort;
    }

    public static Configuration load(String fileName) {
        InputStream resource = Configuration.class.getResourceAsStream("/" + fileName);
        if (resource == null) throw new IllegalStateException("Configuration file not found: " + fileName);
        JsonObject json = JsonParser.parseReader(new InputStreamReader(resource, StandardCharsets.UTF_8)).getAsJsonObject();
        return new Configuration(
                Path.of(json.get("data-file").getAsString()),
                json.get("api-port").getAsInt());
    }

    public Path dataFile() {
        return dataFile;
    }

    public int apiPort() {
        return apiPort;
    }
}