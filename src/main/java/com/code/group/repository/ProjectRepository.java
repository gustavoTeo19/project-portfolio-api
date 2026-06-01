package com.code.group.repository;

import com.code.group.entity.Project;
import com.code.group.enums.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long>, JpaSpecificationExecutor<Project> {

    List<Project> findByStatus(ProjectStatus status);

    Page<Project> findAll(Pageable pageable);

    @Query("SELECT COUNT(DISTINCT m.id) FROM Project p JOIN p.members m")
    Long countUniqueMembers();

    @Query("SELECT p FROM Project p JOIN p.members m WHERE m.id = :memberId AND p.status NOT IN (:excludedStatuses)")
    List<Project> findActiveProjectsByMemberId(Long memberId, List<ProjectStatus> excludedStatuses);
}