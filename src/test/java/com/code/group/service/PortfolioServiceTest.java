package com.code.group.service;

import com.code.group.dto.response.PortfolioReportResponse;
import com.code.group.entity.Member;
import com.code.group.entity.Project;
import com.code.group.enums.ProjectStatus;
import com.code.group.repository.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PortfolioServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private PortfolioService portfolioService;

    @Test
    void generateReport_shouldReturnCorrectCounts() {
        Member manager = Member.builder().id(1L).name("M").role("gerente").build();
        Member func = Member.builder().id(2L).name("F").role("funcionário").build();

        Project p1 = Project.builder()
                .id(1L).name("P1").startDate(LocalDate.now().minusMonths(3))
                .expectedEndDate(LocalDate.now()).actualEndDate(LocalDate.now())
                .totalBudget(new BigDecimal("50000")).manager(manager)
                .status(ProjectStatus.ENCERRADO).members(Set.of(func)).build();

        Project p2 = Project.builder()
                .id(2L).name("P2").startDate(LocalDate.now())
                .expectedEndDate(LocalDate.now().plusMonths(2))
                .totalBudget(new BigDecimal("200000")).manager(manager)
                .status(ProjectStatus.EM_ANDAMENTO).members(Set.of(func)).build();

        when(projectRepository.findAll()).thenReturn(List.of(p1, p2));
        when(projectRepository.countUniqueMembers()).thenReturn(1L);

        PortfolioReportResponse report = portfolioService.generateReport();

        assertThat(report.getProjectCountByStatus()).containsEntry("ENCERRADO", 1L);
        assertThat(report.getProjectCountByStatus()).containsEntry("EM_ANDAMENTO", 1L);
        assertThat(report.getTotalBudgetByStatus()).containsEntry("ENCERRADO", new BigDecimal("50000"));
        assertThat(report.getTotalUniqueMembersAllocated()).isEqualTo(1L);
        assertThat(report.getAverageClosedProjectDurationDays()).isNotNull();
    }

    @Test
    void generateReport_shouldReturnNullAvgWhenNoClosedProjects() {
        when(projectRepository.findAll()).thenReturn(List.of());
        when(projectRepository.countUniqueMembers()).thenReturn(0L);

        PortfolioReportResponse report = portfolioService.generateReport();

        assertThat(report.getAverageClosedProjectDurationDays()).isNull();
        assertThat(report.getTotalUniqueMembersAllocated()).isEqualTo(0L);
    }
}