package com.code.group.service;

import com.code.group.dto.request.AssociateMembersRequest;
import com.code.group.dto.request.ProjectCreateRequest;
import com.code.group.dto.request.ProjectFilterRequest;
import com.code.group.dto.request.ProjectUpdateRequest;
import com.code.group.dto.response.ProjectResponse;
import com.code.group.entity.Member;
import com.code.group.entity.Project;
import com.code.group.enums.ProjectStatus;
import com.code.group.exception.BusinessException;
import com.code.group.exception.ResourceNotFoundException;
import com.code.group.repository.MemberRepository;
import com.code.group.repository.ProjectRepository;
import com.code.group.repository.ProjectSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private static final int MAX_MEMBERS_PER_PROJECT = 10;
    private static final int MAX_ACTIVE_PROJECTS_PER_MEMBER = 3;
    private static final List<ProjectStatus> EXCLUDED_STATUSES = List.of(ProjectStatus.ENCERRADO, ProjectStatus.CANCELADO);
    private static final Set<ProjectStatus> NON_DELETABLE_STATUSES = Set.of(
            ProjectStatus.INICIADO, ProjectStatus.EM_ANDAMENTO, ProjectStatus.ENCERRADO
    );

    private final ProjectRepository projectRepository;
    private final MemberRepository memberRepository;

    @Transactional
    public ProjectResponse create(ProjectCreateRequest request) {
        Member manager = findMemberById(request.getManagerId());

        Project project = Project.builder()
                .name(request.getName())
                .startDate(request.getStartDate())
                .expectedEndDate(request.getExpectedEndDate())
                .actualEndDate(request.getActualEndDate())
                .totalBudget(request.getTotalBudget())
                .description(request.getDescription())
                .manager(manager)
                .status(ProjectStatus.EM_ANALISE)
                .build();

        return ProjectResponse.from(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponse update(Long id, ProjectUpdateRequest request) {
        Project project = findProjectById(id);

        if (request.getName() != null) project.setName(request.getName());
        if (request.getStartDate() != null) project.setStartDate(request.getStartDate());
        if (request.getExpectedEndDate() != null) project.setExpectedEndDate(request.getExpectedEndDate());
        if (request.getActualEndDate() != null) project.setActualEndDate(request.getActualEndDate());
        if (request.getTotalBudget() != null) project.setTotalBudget(request.getTotalBudget());
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (request.getManagerId() != null) project.setManager(findMemberById(request.getManagerId()));

        return ProjectResponse.from(projectRepository.save(project));
    }

    @Transactional(readOnly = true)
    public ProjectResponse getById(Long id) {
        return ProjectResponse.from(findProjectById(id));
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> list(ProjectFilterRequest filter, Pageable pageable) {
        return projectRepository.findAll(ProjectSpecification.withFilters(filter), pageable)
                .map(ProjectResponse::from);
    }

    @Transactional
    public ProjectResponse updateStatus(Long id, ProjectStatus newStatus) {
        Project project = findProjectById(id);

        if (!project.getStatus().canTransitionTo(newStatus)) {
            throw new BusinessException(String.format(
                    "Transição de status inválida: '%s' -> '%s'",
                    project.getStatus().getDisplayName(),
                    newStatus.getDisplayName()
            ));
        }

        project.setStatus(newStatus);
        if (newStatus == ProjectStatus.ENCERRADO && project.getActualEndDate() == null) {
            project.setActualEndDate(java.time.LocalDate.now());
        }

        return ProjectResponse.from(projectRepository.save(project));
    }

    @Transactional
    public void delete(Long id) {
        Project project = findProjectById(id);

        if (NON_DELETABLE_STATUSES.contains(project.getStatus())) {
            throw new BusinessException(
                    "Projeto com status '" + project.getStatus().getDisplayName() + "' não pode ser excluído"
            );
        }

        projectRepository.delete(project);
    }

    @Transactional
    public ProjectResponse associateMembers(Long id, AssociateMembersRequest request) {
        Project project = findProjectById(id);

        for (Long memberId : request.getMemberIds()) {
            Member member = findMemberById(memberId);

            if (!"funcionário".equalsIgnoreCase(member.getRole())) {
                throw new BusinessException(
                        "Membro '" + member.getName() + "' não tem atribuição de funcionário"
                );
            }

            if (project.getMembers().contains(member)) {
                continue;
            }

            long currentProjectCount = project.getMembers().size();
            if (currentProjectCount >= MAX_MEMBERS_PER_PROJECT) {
                throw new BusinessException(
                        "Projeto já atingiu o limite máximo de " + MAX_MEMBERS_PER_PROJECT + " membros"
                );
            }

            List<Project> activeProjects = projectRepository.findActiveProjectsByMemberId(memberId, EXCLUDED_STATUSES);
            if (activeProjects.size() >= MAX_ACTIVE_PROJECTS_PER_MEMBER) {
                throw new BusinessException(
                        "Membro '" + member.getName() + "' já está alocado em " + MAX_ACTIVE_PROJECTS_PER_MEMBER + " projetos ativos"
                );
            }

            project.getMembers().add(member);
        }

        if (project.getMembers().isEmpty()) {
            throw new BusinessException("Projeto deve ter ao menos 1 membro associado");
        }

        return ProjectResponse.from(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponse removeMember(Long projectId, Long memberId) {
        Project project = findProjectById(projectId);
        Member member = findMemberById(memberId);

        if (!project.getMembers().contains(member)) {
            throw new ResourceNotFoundException("Membro não está associado a este projeto");
        }

        if (project.getMembers().size() <= 1) {
            throw new BusinessException("Projeto deve ter ao menos 1 membro associado");
        }

        project.getMembers().remove(member);
        return ProjectResponse.from(projectRepository.save(project));
    }

    private Project findProjectById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projeto não encontrado: " + id));
    }

    private Member findMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Membro não encontrado: " + id));
    }
}