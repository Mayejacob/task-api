package com.mayeconcept.taskapi.project.service;

import com.mayeconcept.taskapi.enums.ProjectStatus;
import com.mayeconcept.taskapi.project.dto.request.CreateProjectRequest;
import com.mayeconcept.taskapi.project.dto.response.ProjectResponse;
import com.mayeconcept.taskapi.project.model.Project;
import com.mayeconcept.taskapi.project.repository.ProjectRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.mayeconcept.taskapi.project.mapper.ProjectMapper;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ProjectService {
    private final ProjectRepository projects;

    public ProjectService(ProjectRepository projects) {
        this.projects = projects;
    }

    @Transactional
    public ProjectResponse create(CreateProjectRequest input){
        var saved = projects.save(
                ProjectMapper.toEntity(input)
        );

        return ProjectMapper.toResponse(saved);
    }

    public Optional<ProjectResponse> find(UUID id){
        return projects.findById(id).map(ProjectMapper::toResponse);
    }

    public Page<ProjectResponse> list(
            String search, ProjectStatus status, int page, int perPage
    ){
        Specification<Project> filter =(root, query, cb) -> {
            var predicate = cb.conjunction();
            if(status != null) {
                predicate = cb.and(predicate, cb.equal(root.get("status"), status));
            }
            if (search != null && !search.isBlank()) {
                String term = search.strip().toLowerCase(Locale.ROOT)
                        .replace("!", "!!").replace("%", "!%").replace("_", "!_");
                String pattern = "%" + term + "%";
                predicate = cb.and(predicate, cb.or(
                        cb.like(cb.lower(root.get("name")), pattern, '!'),
                        cb.like(cb.lower(root.get("description")), pattern, '!')));

            }
            return predicate;
        };
        var order = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        var request = PageRequest.of(page - 1, perPage, order);

        return projects.findAll(filter, request).map(ProjectMapper::toResponse);
    }

    public Long count(){
        return projects.count();
    }
}
