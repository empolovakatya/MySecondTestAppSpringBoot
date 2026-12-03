package ru.empolova.MySecondTestAppSpringBoot.service;

import org.junit.jupiter.api.Test;
import ru.empolova.MySecondTestAppSpringBoot.model.Positions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class AnnualBonusServiceImplTest {

    private final AnnualBonusService annualBonusService = new AnnualBonusServiceImpl();

    @Test
    void calculate() {
        // given
        Positions position = Positions.HR;
        double bonus = 2.0;
        int workDays = 243;
        double salary = 100000.00;

        // when — 2026 год не високосный, 365 дней
        double result = annualBonusService.calculate(position, salary, bonus, workDays, 2026);

        // then
        double expected = 360493.8271604938;
        assertThat(result).isCloseTo(expected, within(0.000001));
    }

    @Test
    void calculateInLeapYear() {
        // given
        Positions position = Positions.HR;
        double bonus = 2.0;
        int workDays = 243;
        double salary = 100000.00;

        // when — 2024 год високосный, 366 дней
        double result = annualBonusService.calculate(position, salary, bonus, workDays, 2024);

        // then
        double expected = 361481.48148148146;
        assertThat(result).isCloseTo(expected, within(0.000001));
    }

    @Test
    void calculateQuarterlyBonusForManager() {
        // given
        Positions position = Positions.TL;
        double bonus = 2.0;
        int workDays = 243;
        double salary = 100000.00;

        // when
        double result = annualBonusService.calculateQuarterlyBonus(position, salary, bonus, workDays, 2026);

        // then — четверть годовой премии: 100000 * 2 * 365 * 2.6 / 243 / 4
        double expected = 195267.48971193415;
        assertThat(result).isCloseTo(expected, within(0.000001));
    }

    @Test
    void calculateQuarterlyBonusForNotManagerThrowsException() {
        // given
        Positions position = Positions.DEV;

        // when / then — DEV не управленец, квартальная премия не положена
        assertThatThrownBy(() ->
                annualBonusService.calculateQuarterlyBonus(position, 100000.00, 2.0, 243, 2026))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("только управленцам");
    }
}
