package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeSchedule;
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
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class ScheduleSerializer {

    public String serialize(Schedule schedule) {
        return scheduleToJson(schedule).toString();
    }

    public String serialize(List<EmployeeSchedule> employeeSchedules) {
        JsonArray array = new JsonArray();
        employeeSchedules.forEach(employeeSchedule -> array.add(employeeScheduleToJson(employeeSchedule)));
        return array.toString();
    }

    public Schedule deserialize(String json) {
        return scheduleFrom(objectFrom(JsonParser.parseString(json), "schedule"));
    }

    private static JsonObject employeeScheduleToJson(EmployeeSchedule employeeSchedule) {
        JsonObject object = new JsonObject();
        object.add("schedule", scheduleToJson(employeeSchedule.schedule()));
        object.addProperty("start", employeeSchedule.period().start().toString());
        object.addProperty("end", employeeSchedule.period().end().toString());
        return object;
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
        String type = textFrom(object.get("type"), "type");
        return switch (type) {
            case "Continuous" -> new ContinuousSchedule(
                    slotFrom(object.get("slot"), "slot"),
                    daysFrom(arrayFrom(object.get("workingDays"), "workingDays")));
            case "Split" -> new SplitSchedule(
                    slotFrom(object.get("firstSlot"), "firstSlot"),
                    slotFrom(object.get("secondSlot"), "secondSlot"),
                    daysFrom(arrayFrom(object.get("workingDays"), "workingDays")));
            case "RotatingShift" -> new RotatingShiftSchedule(
                    LocalDate.parse(textFrom(object.get("cycleStart"), "cycleStart")),
                    cycleFrom(arrayFrom(object.get("cycle"), "cycle")));
            case "OnCall" -> new OnCallSchedule(
                    LocalTime.parse(textFrom(object.get("start"), "start")),
                    Duration.parse(textFrom(object.get("length"), "length")),
                    datesFrom(arrayFrom(object.get("dutyDates"), "dutyDates")));
            default -> throw new IllegalArgumentException("Unknown schedule type: " + type);
        };
    }

    private static JsonObject slotToJson(TimeSlot slot) {
        JsonObject object = new JsonObject();
        object.addProperty("start", slot.start().toString());
        object.addProperty("end", slot.end().toString());
        return object;
    }

    private static TimeSlot slotFrom(JsonElement element, String name) {
        JsonObject object = objectFrom(element, name);
        return new TimeSlot(LocalTime.parse(textFrom(object.get("start"), "start")), LocalTime.parse(textFrom(object.get("end"), "end")));
    }

    private static JsonArray daysToJson(Set<DayOfWeek> days) {
        JsonArray array = new JsonArray();
        days.stream().sorted().forEach(day -> array.add(day.name()));
        return array;
    }

    private static Set<DayOfWeek> daysFrom(JsonArray array) {
        return array.asList().stream()
                .map(element -> DayOfWeek.valueOf(textFrom(element, "workingDays")))
                .collect(Collectors.toSet());
    }

    private static JsonArray cycleToJson(List<Optional<TimeSlot>> cycle) {
        JsonArray array = new JsonArray();
        cycle.forEach(day -> array.add(day.<JsonElement>map(ScheduleSerializer::slotToJson).orElse(JsonNull.INSTANCE)));
        return array;
    }

    private static List<Optional<TimeSlot>> cycleFrom(JsonArray array) {
        return array.asList().stream()
                .map(element -> element.isJsonNull() ? Optional.<TimeSlot>empty() : Optional.of(slotFrom(element, "cycle")))
                .toList();
    }

    private static JsonArray datesToJson(Set<LocalDate> dates) {
        JsonArray array = new JsonArray();
        dates.stream().sorted().forEach(date -> array.add(date.toString()));
        return array;
    }

    private static Set<LocalDate> datesFrom(JsonArray array) {
        return array.asList().stream()
                .map(element -> LocalDate.parse(textFrom(element, "dutyDates")))
                .collect(Collectors.toSet());
    }

    private static JsonObject objectFrom(JsonElement element, String name) {
        return required(element, name, JsonElement::isJsonObject).getAsJsonObject();
    }

    private static JsonArray arrayFrom(JsonElement element, String name) {
        return required(element, name, JsonElement::isJsonArray).getAsJsonArray();
    }

    private static String textFrom(JsonElement element, String name) {
        return required(element, name, JsonElement::isJsonPrimitive).getAsString();
    }

    private static JsonElement required(JsonElement element, String name, Predicate<JsonElement> hasExpectedType) {
        if (element == null || !hasExpectedType.test(element))
            throw new DomainException(ErrorCode.IncompleteData, "Schedule has a missing or invalid field " + name);
        return element;
    }
}