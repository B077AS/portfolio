package com.williamsolari.summer.service;

import com.williamsolari.summer.project.NewProject;
import com.williamsolari.summer.project.ProjectEditor;
import com.williamsolari.summer.project.ProjectMaker;
import io.github.b077as.summer.core.Component;

import java.util.List;

/** The application in the editor of the home page. "New project" makes it, so it is code that the tests build and run. */
@Component
public class ExampleProject extends ProjectEditor {

    public ExampleProject(ProjectMaker maker) {
        super(maker, new NewProject("com.example", "beach-notes", "Beach notes", "com.example.notes", "8080",
                        List.of("pages", "data", "login", "jobs", "examples"), "h2"),
                List.of("NotesController.java", "Notes.java", "home.html"), List.of("config/", "view/", "css/", "test/java/com/example/notes/"));
    }
}
