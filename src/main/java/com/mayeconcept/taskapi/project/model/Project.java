package com.mayeconcept.taskapi.project.model;

import com.mayeconcept.taskapi.common.persistence.BaseEntity;
import com.mayeconcept.taskapi.enums.ProjectStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "projects")
public class Project extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProjectStatus status = ProjectStatus.ACTIVE;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    protected Project() {
    }

    public Project(
            String name,
            String description,
            LocalDate startDate,
            LocalDate endDate
    ) {
        rename(name);

        if (startDate != null && endDate != null
                && endDate.isBefore(startDate)) {

            throw new IllegalArgumentException(
                    "End date must be on or after start date"
            );
        }

        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void rename(String name) {
        if (name == null || name.isBlank()
                || name.strip().length() > 100) {

            throw new IllegalArgumentException(
                    "Name must contain 1 to 100 characters"
            );
        }

        this.name = name.strip();
    }
    public void updateDescription(String description) {
        this.description = description;
    }
    public void archive() {
        status = ProjectStatus.ARCHIVED;
    }
    public void activate() {
        status = ProjectStatus.ACTIVE;
    }
    public void complete() {
        requireNotArchived();
        status = ProjectStatus.COMPLETED;
    }
    public void putOnHold() {
        requireNotArchived();
        status = ProjectStatus.ON_HOLD;
    }
    private void requireNotArchived() {
        if (status == ProjectStatus.ARCHIVED) {
            throw new IllegalStateException(
                    "Reactivate the archived project first"
            );
        }
    }
}