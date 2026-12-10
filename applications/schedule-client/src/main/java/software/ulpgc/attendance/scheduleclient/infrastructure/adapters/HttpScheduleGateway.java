package software.ulpgc.attendance.scheduleclient.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import software.ulpgc.attendance.scheduleclient.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.EmployeeSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.RotatingShiftSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.Schedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.SplitSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.TimeSlot;
import software.ulpgc.attendance.scheduleclient.architecture.ports.ScheduleGateway;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

import static software.ulpgc.attendance.scheduleclient.infrastructure.adapters.HttpConnection.encode;

public record HttpScheduleGateway(String url) implements ScheduleGateway {

    @Override
    public void assign(EmployeeSchedule employeeSchedule) {
        JsonObject body = new JsonObject();
        body.add("schedule", scheduleToJson(employeeSchedule.schedule()));
        body.addProperty("start", employeeSchedule.start().toString());
        body.addProperty("end", employeeSchedule.end().toString());
        new HttpConnection(url).post("/employees/" + encode(employeeSchedule.employee()) + "/schedules", body.toString());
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
                JsonArray days = new JsonArray();
                cycle.forEach(day -> days.add(day.<JsonElement>map(HttpScheduleGateway::slotToJson).orElse(JsonNull.INSTANCE)));
                object.add("cycle", days);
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

    private static JsonObject slotToJson(TimeSlot slot) {
        JsonObject object = new JsonObject();
        object.addProperty("start", slot.start().toString());
        object.addProperty("end", slot.end().toString());
        return object;
    }

    private static JsonArray daysToJson(Set<DayOfWeek> days) {
        JsonArray array = new JsonArray();
        days.stream().sorted().forEach(day -> array.add(day.name()));
        return array;
    }

    private static JsonArray datesToJson(Set<LocalDate> dates) {
        JsonArray array = new JsonArray();
        dates.stream().sorted().forEach(date -> array.add(date.toString()));
        return array;
    }
}