package software.ulpgc.attendance.attendanceservice.architecture.usecases;

import software.ulpgc.attendance.attendanceservice.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendanceservice.architecture.model.DateRange;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class EvaluatePeriodUseCase {
    private final EvaluateDayUseCase evaluateDay;

    public EvaluatePeriodUseCase(EvaluateDayUseCase evaluateDay) {
        this.evaluateDay = evaluateDay;
    }

    public List<DailyEvaluation> execute(EmployeeId employee, DateRange period) {
        List<DailyEvaluation> evaluations = new ArrayList<>();
        for (LocalDate date : period) evaluations.add(evaluateDay.execute(employee, date));
        return List.copyOf(evaluations);
    }
}