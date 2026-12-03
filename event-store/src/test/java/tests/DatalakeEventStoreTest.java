package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.attendance.eventstore.infrastructure.adapters.datalake.DatalakeEventStore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public class DatalakeEventStoreTest {
    private static final String MORNING_EVENT =
            "{\"ts\":\"2026-12-01T08:00:00Z\",\"ss\":\"qr-reader-01\",\"building\":\"B01\",\"employee\":\"E001\",\"type\":\"In\"}";
    private static final String AFTERNOON_EVENT =
            "{\"ts\":\"2026-12-01T15:00:00Z\",\"ss\":\"qr-reader-01\",\"building\":\"B01\",\"employee\":\"E001\",\"type\":\"Out\"}";

    @TempDir
    Path root;

    @Test
    @DisplayName("Stores an event in the file of its month and day")
    void stores_event_in_file_of_its_day() throws IOException {
        new DatalakeEventStore(root).store(MORNING_EVENT);

        assertThat(Files.readAllLines(root.resolve("2026-12").resolve("01.jsonl")))
                .containsExactly(MORNING_EVENT);
    }

    @Test
    @DisplayName("Appends events of the same day as new lines")
    void appends_events_of_same_day() throws IOException {
        DatalakeEventStore store = new DatalakeEventStore(root);

        store.store(MORNING_EVENT);
        store.store(AFTERNOON_EVENT);

        assertThat(Files.readAllLines(root.resolve("2026-12").resolve("01.jsonl")))
                .containsExactly(MORNING_EVENT, AFTERNOON_EVENT);
    }
}