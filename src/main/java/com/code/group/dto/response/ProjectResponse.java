package com.code.group.dto.response;

import com.code.group.entity.Project;
import com.code.group.enums.ProjectStatus;
import com.code.group.enums.RiskClassification;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

@Data
public class ProjectResponse {
    private Long id;
    private String name;
    private LocalDate startDate;
    private LocalDate expectedEndDate;
    private LocalDate actualEndDate;
    private BigDecimal totalBudget;
    private String description;
    private MemberResponse manager;
    private ProjectStatus status;
    private RiskClassification riskClassification;
    private Set<MemberResponse> members;

    public static ProjectResponse from(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setId(project.getId());
        response.setName(project.getName());
        response.setStartDate(project.getStartDate());
        response.setExpectedEndDate(project.getExpectedEndDate());
        response.setActualEndDate(project.getActualEndDate());
        response.setTotalBudget(project.getTotalBudget());
        response.setDescription(project.getDescription());
        response.setStatus(project.getStatus());
        response.setManager(MemberResponse.from(project.getManager()));
        response.setRiskClassification(RiskClassification.calculate(
                project.getTotalBudget(),
                project.getStartDate(),
                project.getExpectedEndDate()
        ));
        response.setMembers(project.getMembers().stream()
                .map(MemberResponse::from)
                .collect(Collectors.toSet()));
        return response;
    }
}