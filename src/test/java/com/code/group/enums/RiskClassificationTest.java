package com.code.group.enums;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class RiskClassificationTest {

    @Test
    void calculate_shouldReturnBaixoRisk() {
        BigDecimal budget = new BigDecimal("50000");
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusMonths(2);

        assertThat(RiskClassification.calculate(budget, start, end)).isEqualTo(RiskClassification.BAIXO);
    }

    @Test
    void calculate_shouldReturnMedioRiskByBudget() {
        BigDecimal budget = new BigDecimal("200000");
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusMonths(2);

        assertThat(RiskClassification.calculate(budget, start, end)).isEqualTo(RiskClassification.MEDIO);
    }

    @Test
    void calculate_shouldReturnMedioRiskByDuration() {
        BigDecimal budget = new BigDecimal("50000");
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusMonths(4);

        assertThat(RiskClassification.calculate(budget, start, end)).isEqualTo(RiskClassification.MEDIO);
    }

    @Test
    void calculate_shouldReturnAltoRiskByBudget() {
        BigDecimal budget = new BigDecimal("600000");
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusMonths(2);

        assertThat(RiskClassification.calculate(budget, start, end)).isEqualTo(RiskClassification.ALTO);
    }

    @Test
    void calculate_shouldReturnAltoRiskByDuration() {
        BigDecimal budget = new BigDecimal("50000");
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusMonths(8);

        assertThat(RiskClassification.calculate(budget, start, end)).isEqualTo(RiskClassification.ALTO);
    }

    @Test
    void calculate_shouldReturnAltoRiskWhenBothExceed() {
        BigDecimal budget = new BigDecimal("600000");
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusMonths(8);

        assertThat(RiskClassification.calculate(budget, start, end)).isEqualTo(RiskClassification.ALTO);
    }
}