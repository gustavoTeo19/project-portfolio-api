package com.code.group.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
public class PortfolioReportResponse {
    private Map<String, Long> projectCountByStatus;
    private Map<String, BigDecimal> totalBudgetByStatus;
    private Double averageClosedProjectDurationDays;
    private Long totalUniqueMembersAllocated;
}