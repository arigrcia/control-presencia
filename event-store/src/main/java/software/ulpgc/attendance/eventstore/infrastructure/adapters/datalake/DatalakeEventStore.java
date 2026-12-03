package software.ulpgc.attendance.eventstore.infrastructure.adapters.datalake;

import com.google.gson.JsonParser;
import software.ulpgc.attendance.eventstore.architecture.ports.out.EventStore;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public final class DatalakeEventStore implements EventStore {
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("dd");
    private final Path root;

    public DatalakeEventStore(Path root) {
        this.root = root;
    }

    @Override
    public void store(String event) {
        Path file = fileOf(dateOf(event));
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, event + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not store event in " + file, e);
        }
    }

    private Path fileOf(LocalDate date) {
        return root.resolve(MONTH_FORMAT.format(date)).resolve(DAY_FORMAT.format(date) + ".jsonl");
    }

    private static LocalDate dateOf(String event) {
        String ts = JsonParser.parseString(event).getAsJsonObject().get("ts").getAsString();
        return LocalDate.ofInstant(Instant.parse(ts), ZoneOffset.UTC);
    }
}