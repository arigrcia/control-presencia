package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.trackingservice.architecture.model.TrackingEvent;
import software.ulpgc.attendance.trackingservice.infrastructure.adapters.json.JsonEventSerializer;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

public class JsonEventSerializerTest {

    @Test
    @DisplayName("Should serialize a tracking event to JSON with all its fields")
    void shouldSerializeTrackingEventToJson() {
        TrackingEvent event = new TrackingEvent(Instant.parse("2026-12-01T08:00:00Z"), "qr-reader-01", "B01", "E001", TrackingEvent.Type.In);

        String json = new JsonEventSerializer().serialize(event);

        assertThat(json)
                .contains("\"ts\":\"2026-12-01T08:00:00Z\"")
                .contains("\"ss\":\"qr-reader-01\"")
                .contains("\"building\":\"B01\"")
                .contains("\"employee\":\"E001\"")
                .contains("\"type\":\"In\"");
    }
}