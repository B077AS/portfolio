package com.williamsolari.jolt.view;

import com.williamsolari.jolt.service.JoltProjects;
import io.github.b077as.summer.pages.View;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@View(value = "jolt/projects", components = "jolt")
@Getter
@Setter
public class ProjectsPage {
    private String description;
    private List<JoltProjects.Project> projects;
    private List<JoltProjects.Filter> filters;
}
