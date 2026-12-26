package com.williamsolari.summer.view;

import com.williamsolari.summer.model.Module;
import com.williamsolari.summer.service.Examples;
import io.github.b077as.summer.pages.View;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@View(value = "summer/home", components = "summer")
@Getter
@Setter
public class HomePage {
    private String description;
    private List<Examples.Example> examples;
    private List<Module> modules;
}
