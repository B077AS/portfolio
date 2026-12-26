package com.williamsolari.summer.view;

import com.williamsolari.summer.model.Module;
import com.williamsolari.summer.service.ExampleProject;
import io.github.b077as.summer.pages.View;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@View(value = "summer/home", components = "summer")
@Getter
@Setter
public class HomePage {
    private String description;
    private ExampleProject example;
    private List<Module> modules;
    /** The Summer that a new project takes from Maven Central. */
    private String version;
}
