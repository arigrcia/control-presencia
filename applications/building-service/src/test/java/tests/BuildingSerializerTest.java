package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.buildingservice.architecture.domain.DomainException;
import software.ulpgc.attendance.buildingservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.buildingservice.architecture.model.Building;
import software.ulpgc.attendance.buildingservice.architecture.model.BuildingId;
import software.ulpgc.attendance.buildingservice.infrastructure.adapters.json.BuildingSerializer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class BuildingSerializerTest {
    private static final Building OFFICE_BUILDING = new Building(new BuildingId("B01"), "Office Test Building");
    private final BuildingSerializer serializer = new BuildingSerializer();

    @Test
    @DisplayName("Reads back the same building it writes")
    void reads_back_the_same_building() {
        String json = serializer.serialize(OFFICE_BUILDING);

        assertThat(serializer.deserialize(json)).isEqualTo(OFFICE_BUILDING);
    }

    @Test
    @DisplayName("Rejects a building without name as incomplete data")
    void rejects_building_without_name() {
        assertThatThrownBy(() -> serializer.deserialize("{\"id\":\"B01\"}"))
                .isInstanceOf(DomainException.class)
                .extracting(e -> ((DomainException) e).code())
                .isEqualTo(ErrorCode.IncompleteData);
    }

    @Test
    @DisplayName("Rejects a building with a blank name")
    void rejects_building_with_blank_name() {
        assertThatThrownBy(() -> serializer.deserialize("{\"id\":\"B01\",\"name\":\"\"}"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Rejects a building whose name is not a text")
    void rejects_building_whose_name_is_not_a_text() {
        assertThatThrownBy(() -> serializer.deserialize("{\"id\":\"B01\",\"name\":{}}"))
                .isInstanceOf(DomainException.class)
                .extracting(e -> ((DomainException) e).code())
                .isEqualTo(ErrorCode.IncompleteData);
    }
}