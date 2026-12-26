package com.williamsolari.portfolio.view;

import com.williamsolari.portfolio.model.Project;
import io.github.b077as.summer.pages.View;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@View(value = "portfolio/home", components = "portfolio")
@Getter
@Setter
public class HomePage {
    private List<Project> projects;
}
