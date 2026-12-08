package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.postgres;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.attendance.attendanceservice.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.RotatingShiftSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.Schedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.SplitSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.TimeSlot;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class ScheduleSerializer {

    public String serialize(Schedule schedule) {
        return scheduleToJson(schedule).toString();
    }

    public Schedule deserialize(String json) {
        return scheduleFrom(JsonParser.parseString(json).getAsJsonObject());
    }

    private static JsonObject scheduleToJson(Schedule schedule) {
        JsonObject object = new JsonObject();
        switch (schedule) {
            case ContinuousSchedule(var slot, var workingDays) -> {
                object.addProperty("type", "Continuous");
                object.add("slot", slotToJson(slot));
                object.add("workingDays", daysToJson(workingDays));
            }
            case SplitSchedule(var firstSlot, var secondSlot, var workingDays) -> {
                object.addProperty("type", "Split");
                object.add("firstSlot", slotToJson(firstSlot));
                object.add("secondSlot", slotToJson(secondSlot));
                object.add("workingDays", daysToJson(workingDays));
            }
            case RotatingShiftSchedule(var cycleStart, var cycle) -> {
                object.addProperty("type", "RotatingShift");
                object.addProperty("cycleStart", cycleStart.toString());
                object.add("cycle", cycleToJson(cycle));
            }
            case OnCallSchedule(var start, var length, var dutyDates) -> {
                object.addProperty("type", "OnCall");
                object.addProperty("start", start.toString());
                object.addProperty("length", length.toString());
                object.add("dutyDates", datesToJson(dutyDates));
            }
        }
        return object;
    }

    private static Schedule scheduleFrom(JsonObject object) {
        String type = object.get("type").getAsString();
        return switch (type) {
            case "Continuous" -> new ContinuousSchedule(
                    slotFrom(object.getAsJsonObject("slot")),
                    daysFrom(object.getAsJsonArray("workingDays")));
            case "Split" -> new SplitSchedule(
                    slotFrom(object.getAsJsonObject("firstSlot")),
                    slotFrom(object.getAsJsonObject("secondSlot")),
                    daysFrom(object.getAsJsonArray("workingDays")));
            case "RotatingShift" -> new RotatingShiftSchedule(
                    LocalDate.parse(object.get("cycleStart").getAsString()),
                    cycleFrom(object.getAsJsonArray("cycle")));
            case "OnCall" -> new OnCallSchedule(
                    LocalTime.parse(object.get("start").getAsString()),
                    Duration.parse(object.get("length").getAsString()),
                    datesFrom(object.getAsJsonArray("dutyDates")));
            default -> throw new IllegalArgumentException("Unknown schedule type: " + type);
        };
    }

    private static JsonObject slotToJson(TimeSlot slot) {
        JsonObject object = new JsonObject();
        object.addProperty("start", slot.start().toString());
        object.addProperty("end", slot.end().toString());
        return object;
    }

    private static TimeSlot slotFrom(JsonObject object) {
        return new TimeSlot(LocalTime.parse(object.get("start").getAsString()), LocalTime.parse(object.get("end").getAsString()));
    }

    private static JsonArray daysToJson(Set<DayOfWeek> days) {
        JsonArray array = new JsonArray();
        days.stream().sorted().forEach(day -> array.add(day.name()));
        return array;
    }

    private static Set<DayOfWeek> daysFrom(JsonArray array) {
        return array.asList().stream()
                .map(element -> DayOfWeek.valueOf(element.getAsString()))
                .collect(Collectors.toSet());
    }

    private static JsonArray cycleToJson(List<Optional<TimeSlot>> cycle) {
        JsonArray array = new JsonArray();
        cycle.forEach(day -> array.add(day.<JsonElement>map(ScheduleSerializer::slotToJson).orElse(JsonNull.INSTANCE)));
        return array;
    }

    private static List<Optional<TimeSlot>> cycleFrom(JsonArray array) {
        return array.asList().stream()
                .map(element -> element.isJsonNull() ? Optional.<TimeSlot>empty() : Optional.of(slotFrom(element.getAsJsonObject())))
                .toList();
    }

    private static JsonArray datesToJson(Set<LocalDate> dates) {
        JsonArray array = new JsonArray();
        dates.stream().sorted().forEach(date -> array.add(date.toString()));
        return array;
    }

    private static Set<LocalDate> datesFrom(JsonArray array) {
        return array.asList().stream()
                .map(element -> LocalDate.parse(element.getAsString()))
                .collect(Collectors.toSet());
    }
}