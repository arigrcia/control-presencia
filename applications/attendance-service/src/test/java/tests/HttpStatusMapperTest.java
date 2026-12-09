package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.spark.HttpStatusMapper;

import static org.assertj.core.api.Assertions.assertThat;

public class HttpStatusMapperTest {
    private final HttpStatusMapper mapper = new HttpStatusMapper();

    @Test
    @DisplayName("Maps missing employees and schedules to not found")
    void maps_missing_resources_to_404() {
        assertThat(mapper.statusOf(ErrorCode.EmployeeNotFound)).isEqualTo(404);
        assertThat(mapper.statusOf(ErrorCode.ScheduleNotAssigned)).isEqualTo(404);
    }

    @Test
    @DisplayName("Maps duplicate and inconsistent clock events to conflict")
    void maps_clock_event_conflicts_to_409() {
        assertThat(mapper.statusOf(ErrorCode.DuplicateClockEvent)).isEqualTo(409);
        assertThat(mapper.statusOf(ErrorCode.InconsistentClockEvent)).isEqualTo(409);
    }

    @Test
    @DisplayName("Maps a date out of range to unprocessable entity")
    void maps_date_out_of_range_to_422() {
        assertThat(mapper.statusOf(ErrorCode.DateOutOfRange)).isEqualTo(422);
    }

    @Test
    @DisplayName("Maps incomplete data to bad request")
    void maps_incomplete_data_to_400() {
        assertThat(mapper.statusOf(ErrorCode.IncompleteData)).isEqualTo(400);
    }
}