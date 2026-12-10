package software.ulpgc.attendance.attendancequeryclient.architecture.model;

import java.util.List;

public record AttendanceSummary(int days, int present, int absent, int workedMinutes, int incidents) {
    public static AttendanceSummary of(List<DailyEvaluation> evaluations) {
        return new AttendanceSummary(
                evaluations.size(),
                count(evaluations, DailyEvaluation.Status.Present),
                count(evaluations, DailyEvaluation.Status.Absent),
                evaluations.stream().mapToInt(DailyEvaluation::workedMinutes).sum(),
                evaluations.stream().mapToInt(evaluation -> evaluation.incidents().size()).sum());
    }

    private static int count(List<DailyEvaluation> evaluations, DailyEvaluation.Status status) {
        return (int) evaluations.stream().filter(evaluation -> evaluation.status() == status).count();
    }
}