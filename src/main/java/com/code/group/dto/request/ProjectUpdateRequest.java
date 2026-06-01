package com.code.group.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ProjectUpdateRequest {

    private String name;
    private LocalDate startDate;
    private LocalDate expectedEndDate;

    @AssertTrue(message = "Previsão de término deve ser posterior à data de início")
    private boolean isExpectedEndDateAfterStartDate() {
        if (startDate == null || expectedEndDate == null) return true;
        return expectedEndDate.isAfter(startDate);
    }
    private LocalDate actualEndDate;

    @DecimalMin(value = "0.0", inclusive = false, message = "Orçamento deve ser maior que zero")
    private BigDecimal totalBudget;

    private String description;
    private Long managerId;
}