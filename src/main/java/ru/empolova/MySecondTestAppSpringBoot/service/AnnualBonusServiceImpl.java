package ru.empolova.MySecondTestAppSpringBoot.service;

import org.springframework.stereotype.Service;
import ru.empolova.MySecondTestAppSpringBoot.model.Positions;

import java.time.Year;

@Service
public class AnnualBonusServiceImpl implements AnnualBonusService {

    private static final int QUARTERS_IN_YEAR = 4;

    @Override
    public double calculate(Positions positions, double salary, double bonus, int workDays) {
        return calculate(positions, salary, bonus, workDays, Year.now().getValue());
    }

    @Override
    public double calculate(Positions positions, double salary, double bonus, int workDays, int year) {
        int daysInYear = Year.isLeap(year) ? 366 : 365;
        return salary * bonus * daysInYear * positions.getPositionCoefficient() / workDays;
    }

    @Override
    public double calculateQuarterlyBonus(Positions positions, double salary, double bonus, int workDays) {
        return calculateQuarterlyBonus(positions, salary, bonus, workDays, Year.now().getValue());
    }

    @Override
    public double calculateQuarterlyBonus(Positions positions, double salary, double bonus, int workDays, int year) {
        if (!positions.isManager()) {
            throw new IllegalArgumentException(
                    "Квартальная премия положена только управленцам, должность " + positions + " к ним не относится");
        }
        return calculate(positions, salary, bonus, workDays, year) / QUARTERS_IN_YEAR;
    }
}
