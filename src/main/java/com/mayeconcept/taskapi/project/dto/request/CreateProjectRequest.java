package com.mayeconcept.taskapi.project.dto.request;


import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateProjectRequest(
        @NotBlank
        @Size(max = 100)
        String name,
        String description,
        LocalDate startDate,
        LocalDate endDate

){
    @AssertTrue (message = "End date must be on or after start date")
    public boolean isDateRangeValid(){
        return startDate == null || endDate == null || !endDate.isBefore(startDate);
    }
}

