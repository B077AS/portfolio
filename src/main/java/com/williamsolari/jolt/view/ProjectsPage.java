package com.williamsolari.jolt.view;

import com.williamsolari.jolt.service.JoltProjects;
import io.github.b077as.summer.pages.View;

import java.util.List;

@View(value = "jolt/projects", components = "jolt")
public record ProjectsPage(String description, List<JoltProjects.Project> projects, List<JoltProjects.Filter> filters) { }
