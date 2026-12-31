package com.williamsolari.summer.service;

import com.williamsolari.summer.project.NewProject;
import com.williamsolari.summer.project.ProjectEditor;
import com.williamsolari.summer.project.ProjectMaker;
import io.github.b077as.summer.core.Component;

import java.util.List;

/** The application in the editor of the home page. "New project" makes it, so it is code that the tests build and run. */
@Component
public class ExampleProject {
    private final ProjectMaker maker;
    private volatile Made made;

    private record Made(String version, ProjectEditor editor) {
    }

    public ExampleProject(ProjectMaker maker) {
        this.maker = maker;
        now();
    }

    /** Made again when there is a new version of Summer: its pom.xml names it. */
    public ProjectEditor now() {
        String version = maker.version();
        Made last = made;
        if (last == null || !last.version().equals(version)) {
            last = new Made(version, new ProjectEditor(maker, new NewProject("com.example", "beach-notes", "Beach notes", "com.example.notes", "8080",
                    List.of("pages", "data", "login", "jobs", "examples"), "h2"),
                    List.of("NotesController.java", "Notes.java", "home.html"), List.of("config/", "view/", "css/", "test/java/com/example/notes/")));
            made = last;
        }
        return last.editor();
    }
}
