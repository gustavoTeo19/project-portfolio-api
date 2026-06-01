package com.code.group.enums;

import com.fasterxml.jackson.annotation.JsonValue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public enum RiskClassification {
    BAIXO("Baixo Risco"),
    MEDIO("Médio Risco"),
    ALTO("Alto Risco");

    private final String displayName;

    RiskClassification(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static RiskClassification calculate(BigDecimal budget, LocalDate startDate, LocalDate expectedEndDate) {
        long months = ChronoUnit.MONTHS.between(startDate, expectedEndDate);

        if (budget.compareTo(new BigDecimal("500000")) > 0 || months > 6) {
            return ALTO;
        }
        if (budget.compareTo(new BigDecimal("100000")) <= 0 && months <= 3) {
            return BAIXO;
        }
        return MEDIO;
    }
}