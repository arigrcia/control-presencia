package software.ulpgc.attendance.attendancequeryclient.infrastructure;

import com.google.gson.Gson;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public record Configuration(String attendance) {

    public static Configuration load(String resource) {
        InputStream stream = Optional.ofNullable(Configuration.class.getResourceAsStream(resource))
                .orElseThrow(() -> new IllegalStateException("Missing configuration file " + resource));
        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, Configuration.class);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}