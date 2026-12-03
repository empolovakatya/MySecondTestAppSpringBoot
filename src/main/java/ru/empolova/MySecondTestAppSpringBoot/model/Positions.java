package ru.empolova.MySecondTestAppSpringBoot.model;

import lombok.Getter;

/**
 * Должности сотрудников.
 * positionCoefficient — коэффициент должности для расчёта премии,
 * isManager — признак управленца (менеджер или руководитель).
 */
@Getter
public enum Positions {

    DEV(2.2, false),   // Developer
    HR(1.2, false),    // HR-specialist
    TL(2.6, true),     // Manager (Team Lead)
    PO(2.4, true),     // Product Owner — владелец продукта
    TPM(2.5, true),    // Technical Product Manager — технический продакт менеджер
    CTO(3.0, true);    // Chief Technical Officer — технический директор

    private final double positionCoefficient;
    private final boolean isManager;

    Positions(double positionCoefficient, boolean isManager) {
        this.positionCoefficient = positionCoefficient;
        this.isManager = isManager;
    }
}
