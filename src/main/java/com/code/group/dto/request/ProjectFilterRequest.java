package com.code.group.dto.request;

import com.code.group.enums.ProjectStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ProjectFilterRequest {
    private String name;
    private ProjectStatus status;
    private Long managerId;
    private LocalDate startDateFrom;
    private LocalDate startDateTo;
    private BigDecimal budgetMin;
    private BigDecimal budgetMax;
}