package com.mayeconcept.taskapi.project.repository;

import com.mayeconcept.taskapi.enums.ProjectStatus;
import com.mayeconcept.taskapi.project.model.Project;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID>, JpaSpecificationExecutor<Project> {

    List<Project> findByStatus(ProjectStatus status);

    boolean existsByNameIgnoreCase(String name);

    long countByStatus(ProjectStatus status);

    List<Project> findByNameContainingIgnoreCase(String text);

    List<Project> findByStartDateAfter(LocalDate date);

    List<Project> findByStatusOrderByCreatedAtDesc(
            ProjectStatus status
    );
}