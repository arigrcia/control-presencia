package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.attendance.attendanceservice.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendanceservice.architecture.model.Incident;

import java.util.List;

public final class DailyEvaluationSerializer {

    public String serialize(DailyEvaluation evaluation) {
        return evaluationToJson(evaluation).toString();
    }

    public String serialize(List<DailyEvaluation> evaluations) {
        JsonArray array = new JsonArray();
        evaluations.forEach(evaluation -> array.add(evaluationToJson(evaluation)));
        return array.toString();
    }

    private static JsonObject evaluationToJson(DailyEvaluation evaluation) {
        JsonObject object = new JsonObject();
        object.addProperty("employee", evaluation.employee().value());
        object.addProperty("date", evaluation.date().toString());
        object.addProperty("status", evaluation.status().name());
        object.addProperty("expectedMinutes", evaluation.expectedTime().toMinutes());
        object.addProperty("workedMinutes", evaluation.workedTime().toMinutes());
        object.add("incidents", incidentsToJson(evaluation));
        return object;
    }

    private static JsonArray incidentsToJson(DailyEvaluation evaluation) {
        JsonArray array = new JsonArray();
        evaluation.incidents().forEach(incident -> array.add(incidentToJson(incident)));
        return array;
    }

    private static JsonObject incidentToJson(Incident incident) {
        JsonObject object = new JsonObject();
        object.addProperty("type", incident.type().name());
        object.addProperty("time", incident.time().toString());
        object.addProperty("justified", incident.justified());
        return object;
    }
}