package com.mayeconcept.taskapi.mapper;

import com.mayeconcept.taskapi.dto.request.CreateProjectRequest;
import com.mayeconcept.taskapi.dto.response.ProjectResponse;
import com.mayeconcept.taskapi.model.Project;

public final class ProjectMapper {
    private ProjectMapper() {

    }
    public static Project toEntity(CreateProjectRequest input) {
        return new Project(
                input.name(),
                input.description(),
                input.startDate(),
                input.endDate()
        );
    }
    public static ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getStatus(),
                project.getStartDate(),
                project.getEndDate(),
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }
}
