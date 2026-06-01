package com.code.group.service;

import com.code.group.dto.request.AssociateMembersRequest;
import com.code.group.dto.request.ProjectCreateRequest;
import com.code.group.dto.request.ProjectUpdateRequest;
import com.code.group.dto.response.ProjectResponse;
import com.code.group.entity.Member;
import com.code.group.entity.Project;
import com.code.group.enums.ProjectStatus;
import com.code.group.exception.BusinessException;
import com.code.group.exception.ResourceNotFoundException;
import com.code.group.repository.MemberRepository;
import com.code.group.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private ProjectService projectService;

    private Member manager;
    private Member funcionario;
    private Project project;

    @BeforeEach
    void setUp() {
        manager = Member.builder().id(1L).name("Manager").role("gerente").build();
        funcionario = Member.builder().id(2L).name("Func").role("funcionário").build();
        project = Project.builder()
                .id(1L)
                .name("Test Project")
                .startDate(LocalDate.now())
                .expectedEndDate(LocalDate.now().plusMonths(2))
                .totalBudget(new BigDecimal("50000"))
                .manager(manager)
                .status(ProjectStatus.EM_ANALISE)
                .members(new HashSet<>())
                .build();
    }

    @Test
    void create_shouldReturnProjectResponse() {
        ProjectCreateRequest request = new ProjectCreateRequest();
        request.setName("New Project");
        request.setStartDate(LocalDate.now());
        request.setExpectedEndDate(LocalDate.now().plusMonths(2));
        request.setTotalBudget(new BigDecimal("50000"));
        request.setManagerId(1L);

        when(memberRepository.findById(1L)).thenReturn(Optional.of(manager));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> {
            Project p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        ProjectResponse response = projectService.create(request);

        assertThat(response).isNotNull();
        assertThat(response.getName()).isEqualTo("New Project");
        assertThat(response.getStatus()).isEqualTo(ProjectStatus.EM_ANALISE);
    }

    @Test
    void create_shouldThrowWhenManagerNotFound() {
        ProjectCreateRequest request = new ProjectCreateRequest();
        request.setManagerId(99L);

        when(memberRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.create(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateStatus_shouldTransitionCorrectly() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponse response = projectService.updateStatus(1L, ProjectStatus.ANALISE_REALIZADA);

        assertThat(response.getStatus()).isEqualTo(ProjectStatus.ANALISE_REALIZADA);
    }

    @Test
    void updateStatus_shouldThrowWhenSkippingSteps() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> projectService.updateStatus(1L, ProjectStatus.INICIADO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Transição de status inválida");
    }

    @Test
    void updateStatus_shouldAllowCancelFromAnyStatus() {
        project.setStatus(ProjectStatus.EM_ANDAMENTO);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponse response = projectService.updateStatus(1L, ProjectStatus.CANCELADO);

        assertThat(response.getStatus()).isEqualTo(ProjectStatus.CANCELADO);
    }

    @Test
    void updateStatus_shouldNotAllowTransitionFromEncerrado() {
        project.setStatus(ProjectStatus.ENCERRADO);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> projectService.updateStatus(1L, ProjectStatus.CANCELADO))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void delete_shouldSucceedWhenStatusIsEmAnalise() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        doNothing().when(projectRepository).delete(project);

        assertThatCode(() -> projectService.delete(1L)).doesNotThrowAnyException();
    }

    @Test
    void delete_shouldThrowWhenStatusIsIniciado() {
        project.setStatus(ProjectStatus.INICIADO);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> projectService.delete(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("não pode ser excluído");
    }

    @Test
    void delete_shouldThrowWhenStatusIsEmAndamento() {
        project.setStatus(ProjectStatus.EM_ANDAMENTO);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> projectService.delete(1L))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void delete_shouldThrowWhenStatusIsEncerrado() {
        project.setStatus(ProjectStatus.ENCERRADO);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> projectService.delete(1L))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void associateMembers_shouldSucceed() {
        AssociateMembersRequest request = new AssociateMembersRequest();
        request.setMemberIds(List.of(2L));

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberRepository.findById(2L)).thenReturn(Optional.of(funcionario));
        when(projectRepository.findActiveProjectsByMemberId(eq(2L), anyList())).thenReturn(List.of());
        when(projectRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponse response = projectService.associateMembers(1L, request);

        assertThat(response.getMembers()).hasSize(1);
    }

    @Test
    void associateMembers_shouldThrowWhenMemberIsNotFuncionario() {
        Member gerente = Member.builder().id(3L).name("Gerente").role("gerente").build();
        AssociateMembersRequest request = new AssociateMembersRequest();
        request.setMemberIds(List.of(3L));

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberRepository.findById(3L)).thenReturn(Optional.of(gerente));

        assertThatThrownBy(() -> projectService.associateMembers(1L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("funcionário");
    }

    @Test
    void associateMembers_shouldThrowWhenProjectHasMaxMembers() {
        Set<Member> members = new HashSet<>();
        for (int i = 0; i < 10; i++) {
            members.add(Member.builder().id((long)(i + 10)).name("M" + i).role("funcionário").build());
        }
        project.setMembers(members);

        AssociateMembersRequest request = new AssociateMembersRequest();
        request.setMemberIds(List.of(2L));

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberRepository.findById(2L)).thenReturn(Optional.of(funcionario));

        assertThatThrownBy(() -> projectService.associateMembers(1L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("limite máximo");
    }

    @Test
    void associateMembers_shouldThrowWhenMemberAlreadyIn3ActiveProjects() {
        AssociateMembersRequest request = new AssociateMembersRequest();
        request.setMemberIds(List.of(2L));

        List<Project> activeProjects = List.of(
                Project.builder().id(10L).build(),
                Project.builder().id(11L).build(),
                Project.builder().id(12L).build()
        );

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberRepository.findById(2L)).thenReturn(Optional.of(funcionario));
        when(projectRepository.findActiveProjectsByMemberId(eq(2L), anyList())).thenReturn(activeProjects);

        assertThatThrownBy(() -> projectService.associateMembers(1L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("3 projetos ativos");
    }

    @Test
    void removeMember_shouldSucceed() {
        project.getMembers().add(funcionario);
        project.getMembers().add(manager);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberRepository.findById(2L)).thenReturn(Optional.of(funcionario));
        when(projectRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponse response = projectService.removeMember(1L, 2L);

        assertThat(response.getMembers()).doesNotContain(
                response.getMembers().stream()
                        .filter(m -> m.getId().equals(2L))
                        .findFirst().orElse(null)
        );
    }

    @Test
    void removeMember_shouldThrowWhenLastMember() {
        project.getMembers().add(funcionario);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(memberRepository.findById(2L)).thenReturn(Optional.of(funcionario));

        assertThatThrownBy(() -> projectService.removeMember(1L, 2L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("ao menos 1 membro");
    }
}