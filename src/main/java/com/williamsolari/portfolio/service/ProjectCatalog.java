package com.williamsolari.portfolio.service;

import com.williamsolari.portfolio.model.Project;
import io.github.b077as.json.Json77;
import io.github.b077as.summer.core.Component;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;

@Slf4j
@Component
public class ProjectCatalog {
    private final List<Project> projects;

    public ProjectCatalog() throws IOException {
        try (var file = ProjectCatalog.class.getResourceAsStream("/portfolio/projects.json")) {
            projects = List.of(Json77.builder().build().read(file, Project[].class));
        }
        log.info("Loaded {} projects", projects.size());
    }

    public List<Project> projects() {
        return projects;
    }
}
