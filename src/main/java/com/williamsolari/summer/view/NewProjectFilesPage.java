package com.williamsolari.summer.view;

import com.williamsolari.summer.project.ProjectEditor;
import io.github.b077as.summer.pages.View;
import lombok.Getter;
import lombok.Setter;

@View(value = "summer/new-files", components = "summer")
@Getter
@Setter
public class NewProjectFilesPage {
    private ProjectEditor editor;
}
