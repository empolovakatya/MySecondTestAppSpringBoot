package ru.empolova.MySecondTestAppSpringBoot.service;

import ru.empolova.MySecondTestAppSpringBoot.model.Positions;

public interface AnnualBonusService {

    /**
     * Годовая премия с учётом количества дней в текущем году
     */
    double calculate(Positions positions, double salary, double bonus, int workDays);

    /**
     * Годовая премия с учётом количества дней в указанном году (365 или 366)
     */
    double calculate(Positions positions, double salary, double bonus, int workDays, int year);

    /**
     * Квартальная премия для управленцев (isManager == true) в текущем году
     */
    double calculateQuarterlyBonus(Positions positions, double salary, double bonus, int workDays);

    /**
     * Квартальная премия для управленцев (isManager == true) в указанном году
     */
    double calculateQuarterlyBonus(Positions positions, double salary, double bonus, int workDays, int year);
}
