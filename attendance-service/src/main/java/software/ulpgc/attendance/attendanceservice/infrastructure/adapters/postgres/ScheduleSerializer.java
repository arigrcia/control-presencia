package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.postgres;

import com.google.gson.Gson;
import software.ulpgc.attendance.attendanceservice.architecture.model.Schedule;

public final class ScheduleSerializer {
    private final Gson gson = new Gson();

    public String serialize(Schedule schedule) {
        return gson.toJson(schedule);
    }

    public Schedule deserialize(String json) {
        return gson.fromJson(json, Schedule.class);
    }
}