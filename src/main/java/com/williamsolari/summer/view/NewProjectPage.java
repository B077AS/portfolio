package com.williamsolari.summer.view;

import com.williamsolari.summer.project.DatabaseKind;
import com.williamsolari.summer.project.NewProject;
import com.williamsolari.summer.project.Part;
import com.williamsolari.summer.project.ProjectFile;
import io.github.b077as.summer.pages.View;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@View(value = "summer/new", components = "summer")
@Getter
@Setter
public class NewProjectPage {
    private NewProject project;
    /** Empty while something is wrong. */
    private List<ProjectFile> files;

    public List<Part> modules() {
        return Part.MODULES;
    }

    public List<Part> extras() {
        return Part.EXTRAS;
    }

    public List<DatabaseKind> databases() {
        return List.of(DatabaseKind.values());
    }

    public List<String> problems() {
        return List.copyOf(project.getProblems().values());
    }
}
