package com.williamsolari.summer.controller;

import com.williamsolari.summer.project.NewProject;
import com.williamsolari.summer.project.ProjectEditor;
import com.williamsolari.summer.project.ProjectMaker;
import com.williamsolari.summer.view.NewProjectFilesPage;
import com.williamsolari.summer.view.NewProjectPage;
import io.github.b077as.summer.http.Response;
import io.github.b077as.summer.web.BadRequest;
import io.github.b077as.summer.web.Controller;
import io.github.b077as.summer.web.Get;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

/** "New project": choose, look at the files, download them. Everything is in the address, so a choice can be passed on as a link. */
@Controller(value = "/new", site = "summer")
@RequiredArgsConstructor
public class NewProjectController {
    private final ProjectMaker maker;

    @Get
    public NewProjectPage page(Optional<String> group, Optional<String> artifact, Optional<String> title, Optional<String> packageName,
                               Optional<String> port, List<String> with, Optional<String> database) {
        NewProjectPage page = new NewProjectPage();
        page.setProject(artifact.isEmpty() ? NewProject.first() : project(group, artifact, title, packageName, port, with, database));
        page.setFiles(page.getProject().getProblems().isEmpty() ? maker.files(page.getProject()) : List.of());
        return page;
    }

    /** The files in an editor. The page before opens it as a window over itself. */
    @Get("/files")
    public NewProjectFilesPage files(Optional<String> group, Optional<String> artifact, Optional<String> title, Optional<String> packageName,
                                     Optional<String> port, List<String> with, Optional<String> database) {
        NewProject project = artifact.isEmpty() ? NewProject.first() : correct(project(group, artifact, title, packageName, port, with, database));
        NewProjectFilesPage page = new NewProjectFilesPage();
        page.setEditor(ProjectEditor.of(maker, project));
        return page;
    }

    @Get("/project.zip")
    public void download(Optional<String> group, Optional<String> artifact, Optional<String> title, Optional<String> packageName,
                         Optional<String> port, List<String> with, Optional<String> database, Response response) {
        NewProject project = correct(project(group, artifact, title, packageName, port, with, database));
        response.contentType("application/zip")
                .header("Content-Disposition", "attachment; filename=\"" + project.getArtifact() + ".zip\"")
                .body(maker.zip(project));
    }

    private static NewProject correct(NewProject project) {
        if (!project.getProblems().isEmpty()) throw new BadRequest(String.join(". ", project.getProblems().values()));
        return project;
    }

    private static NewProject project(Optional<String> group, Optional<String> artifact, Optional<String> title, Optional<String> packageName,
                                      Optional<String> port, List<String> with, Optional<String> database) {
        return new NewProject(group.orElse("com.example"), artifact.orElse("my-app"), title.orElse(""), packageName.orElse(""), port.orElse("8080"),
                with, database.orElse(""));
    }
}
