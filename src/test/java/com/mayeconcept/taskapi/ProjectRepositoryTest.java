package com.mayeconcept.taskapi;

import com.mayeconcept.taskapi.enums.ProjectStatus;
import com.mayeconcept.taskapi.model.Project;
import com.mayeconcept.taskapi.repository.ProjectRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProjectRepositoryTest {

        @Autowired
        private ProjectRepository projects;

        @Autowired
        private EntityManager entityManager;

        @Test
        void persistsAndReloadsFromPostgres() {

                String name = "Review-" + UUID.randomUUID();

                LocalDate start = LocalDate.of(2027, 1, 1);

                long before = projects.countByStatus(
                        ProjectStatus.ACTIVE
                );

                Project saved = projects.saveAndFlush(
                        new Project(name, null, start, null)
                );

                UUID id = saved.getId();

                assertEquals(7, id.version());

                entityManager.clear();

                Project loaded = projects.findById(id)
                        .orElseThrow();

                assertEquals(name, loaded.getName());

                assertEquals(
                        ProjectStatus.ACTIVE,
                        loaded.getStatus()
                );

                assertNotNull(loaded.getCreatedAt());
                assertNotNull(loaded.getUpdatedAt());

                assertTrue(
                        projects.existsByNameIgnoreCase(
                                name.toUpperCase(Locale.ROOT)
                        )
                );

                assertEquals(
                        before + 1,
                        projects.countByStatus(ProjectStatus.ACTIVE)
                );

                assertTrue(
                        projects.findByNameContainingIgnoreCase(name)
                                .contains(loaded)
                );

                assertTrue(
                        projects.findByStartDateAfter(start.minusDays(1))
                                .contains(loaded)
                );

                assertTrue(
                        projects.findByStatus(ProjectStatus.ACTIVE)
                                .contains(loaded)
                );

                assertTrue(
                        projects.findByStatusOrderByCreatedAtDesc(
                                ProjectStatus.ACTIVE
                        ).contains(loaded)
                );
        }
}