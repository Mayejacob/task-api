package com.mayeconcept.taskapi.project.dto.response;

import com.mayeconcept.taskapi.enums.ProjectStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ProjectResponse (
    UUID id,
    String name,
    String description,
    ProjectStatus status,
    LocalDate startDate,
    LocalDate endDate,
    Instant createdAt,
    Instant updatedAt
){

}


