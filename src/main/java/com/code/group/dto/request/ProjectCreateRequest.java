package com.code.group.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ProjectCreateRequest {

    @NotBlank(message = "Nome é obrigatório")
    private String name;

    @NotNull(message = "Data de início é obrigatória")
    private LocalDate startDate;

    @NotNull(message = "Previsão de término é obrigatória")
    private LocalDate expectedEndDate;

    @AssertTrue(message = "Previsão de término deve ser posterior à data de início")
    private boolean isExpectedEndDateAfterStartDate() {
        if (startDate == null || expectedEndDate == null) return true;
        return expectedEndDate.isAfter(startDate);
    }

    private LocalDate actualEndDate;

    @NotNull(message = "Orçamento total é obrigatório")
    @DecimalMin(value = "0.0", inclusive = false, message = "Orçamento deve ser maior que zero")
    private BigDecimal totalBudget;

    private String description;

    @NotNull(message = "Gerente responsável é obrigatório")
    private Long managerId;
}