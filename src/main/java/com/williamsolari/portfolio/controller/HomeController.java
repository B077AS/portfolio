package com.williamsolari.portfolio.controller;

import com.williamsolari.portfolio.service.ProjectCatalog;
import com.williamsolari.portfolio.view.HomePage;
import io.github.b077as.summer.web.Controller;
import io.github.b077as.summer.web.Get;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final ProjectCatalog catalog;

    @Get("/")
    public HomePage home() {
        HomePage page = new HomePage();
        page.setProjects(catalog.projects());
        return page;
    }
}
