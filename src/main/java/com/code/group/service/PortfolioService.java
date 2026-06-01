package com.code.group.service;

import com.code.group.dto.response.PortfolioReportResponse;
import com.code.group.entity.Project;
import com.code.group.enums.ProjectStatus;
import com.code.group.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PortfolioService {

    private final ProjectRepository projectRepository;

    @Transactional(readOnly = true)
    public PortfolioReportResponse generateReport() {
        List<Project> allProjects = projectRepository.findAll();

        Map<String, Long> countByStatus = allProjects.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getStatus().name(),
                        Collectors.counting()
                ));

        Map<String, BigDecimal> budgetByStatus = allProjects.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getStatus().name(),
                        Collectors.reducing(BigDecimal.ZERO, Project::getTotalBudget, BigDecimal::add)
                ));

        OptionalDouble avgDuration = allProjects.stream()
                .filter(p -> p.getStatus() == ProjectStatus.ENCERRADO
                        && p.getActualEndDate() != null
                        && p.getStartDate() != null)
                .mapToLong(p -> ChronoUnit.DAYS.between(p.getStartDate(), p.getActualEndDate()))
                .average();

        Long uniqueMembers = projectRepository.countUniqueMembers();

        return PortfolioReportResponse.builder()
                .projectCountByStatus(countByStatus)
                .totalBudgetByStatus(budgetByStatus)
                .averageClosedProjectDurationDays(avgDuration.isPresent() ? avgDuration.getAsDouble() : null)
                .totalUniqueMembersAllocated(uniqueMembers != null ? uniqueMembers : 0L)
                .build();
    }
}