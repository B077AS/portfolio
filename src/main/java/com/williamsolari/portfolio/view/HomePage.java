package com.williamsolari.portfolio.view;

import com.williamsolari.portfolio.model.Project;
import io.github.b077as.summer.pages.View;

import java.util.List;

@View(value = "portfolio/home", components = "portfolio")
public record HomePage(List<Project> projects) { }
