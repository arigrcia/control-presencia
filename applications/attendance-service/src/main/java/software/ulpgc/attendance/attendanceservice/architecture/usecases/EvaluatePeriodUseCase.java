package software.ulpgc.attendance.attendanceservice.architecture.usecases;

import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendanceservice.architecture.model.DateRange;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class EvaluatePeriodUseCase {
    private static final int MAX_DAYS = 366;
    private final EvaluateDayUseCase evaluateDay;

    public EvaluatePeriodUseCase(EvaluateDayUseCase evaluateDay) {
        this.evaluateDay = evaluateDay;
    }

    public List<DailyEvaluation> execute(EmployeeId employee, DateRange period) {
        if (period.length() > MAX_DAYS)
            throw new DomainException(ErrorCode.DateOutOfRange, "Period cannot be longer than " + MAX_DAYS + " days");
        List<DailyEvaluation> evaluations = new ArrayList<>();
        for (LocalDate date : period) evaluations.add(evaluateDay.execute(employee, date));
        return List.copyOf(evaluations);
    }
}