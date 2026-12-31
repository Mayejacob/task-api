package com.mayeconcept.taskapi.controller;


import com.mayeconcept.taskapi.common.response.ApiResponse;
import com.mayeconcept.taskapi.common.response.PageData;
import com.mayeconcept.taskapi.enums.ProjectStatus;
import com.mayeconcept.taskapi.dto.request.CreateProjectRequest;
import com.mayeconcept.taskapi.dto.response.ProjectResponse;
import com.mayeconcept.taskapi.service.ProjectService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.UUID;

@io.swagger.v3.oas.annotations.tags.Tag(name = "Projects")
@io.swagger.v3.oas.annotations.security.SecurityRequirement(
        name = "bearerAuth"
)
@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(
            ProjectService projectService
    ){
        this.projectService = projectService;
    }

    @io.swagger.v3.oas.annotations.Operation(summary = "Create an active project")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<ApiResponse<ProjectResponse>> create(@Valid @RequestBody CreateProjectRequest input) {
        var saved = projectService.create(input);
        return ResponseEntity.created(URI.create("/api/projects/" + saved.id()))
                .body(ApiResponse.created("Project created", saved));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProjectResponse> find(
            @PathVariable UUID id
    ) {
        var project = projectService.find(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
        return ApiResponse.ok("Project retrieved", project);
    }

    @io.swagger.v3.oas.annotations.Operation(summary = "Search projects", description = "Search names and descriptions, optionally by status. Page numbers start at 1. Newest projects first.")
    @GetMapping
    public ApiResponse<PageData<ProjectResponse>> list(
            @RequestParam(required = false)
            @Size(max = 100)
            String search,

            @RequestParam(required = false)
            ProjectStatus status,

            @RequestParam(defaultValue = "1")
            @Min(1)
            @Max(1000000)
            int page,

            @RequestParam(defaultValue = "20")
            @Min(1)
            @Max(100)
            int perPage

    ){
        var result = projectService.list(
                search,
                status,
                page,
                perPage
        );

        return ApiResponse.ok(
                "Projects retrieved successfully",
                PageData.from(result)
        );
    }
    @GetMapping("/count")
    public ApiResponse<Long> count() {
        return ApiResponse.ok("Total projects", projectService.count());
    }

    @GetMapping("/status")
    public ApiResponse<String> status() {
        return ApiResponse.ok("Project module is running", "UP");
    }
}