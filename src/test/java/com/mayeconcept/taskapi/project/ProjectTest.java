package com.mayeconcept.taskapi.project;

import com.mayeconcept.taskapi.enums.ProjectStatus;
import com.mayeconcept.taskapi.project.model.Project;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ProjectTest {

    @Test
    void validatesConstructionAndRename() {

        LocalDate today = LocalDate.of(2027, 1, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> new Project(" ", null, null, null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Project(
                        "API",
                        null,
                        today,
                        today.minusDays(1)
                )
        );

        Project project = new Project(
                " API ",
                null,
                today,
                today
        );

        assertEquals("API", project.getName());

        assertThrows(
                IllegalArgumentException.class,
                () -> project.rename("x".repeat(101))
        );

        assertEquals("API", project.getName());
    }

    @Test
    void archivedProjectMustBeReactivated() {

        Project project = new Project(
                "API",
                null,
                null,
                null
        );

        project.archive();

        assertThrows(
                IllegalStateException.class,
                project::complete
        );

        assertThrows(
                IllegalStateException.class,
                project::putOnHold
        );

        project.activate();
        project.putOnHold();

        assertEquals(
                ProjectStatus.ON_HOLD,
                project.getStatus()
        );

        project.complete();

        assertEquals(
                ProjectStatus.COMPLETED,
                project.getStatus()
        );
    }
}