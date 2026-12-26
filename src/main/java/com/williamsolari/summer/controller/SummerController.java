package com.williamsolari.summer.controller;

import com.williamsolari.summer.model.Module;
import com.williamsolari.summer.service.Examples;
import com.williamsolari.summer.view.HomePage;
import io.github.b077as.summer.web.Controller;
import io.github.b077as.summer.web.Get;
import io.github.b077as.summer.web.Sitemap;
import lombok.RequiredArgsConstructor;

import java.util.List;

/** The pages of summer.williamsolari.com. */
@Controller(site = "summer")
@RequiredArgsConstructor
public class SummerController {
    private static final String DESCRIPTION =
            "Summer is an open source Java 25 framework for web applications: routes, database, login, web pages, scheduled jobs and mail. "
                    + "The build finds the mistakes, and everything ends up in one jar.";
    private static final List<Module> MODULES = List.of(
            new Module("Starter", "server-network", "Server, routes, JSON and logging: where an application begins"),
            new Module("Data", "database", "SQL repositories, transactions, schema changes, connection pool"),
            new Module("Security", "shield-lock", "Form login, sessions, JWT, OpenID Connect, API keys, second factor, rate limits"),
            new Module("Pages", "file-code", "HTML templates checked by the build, with htmx"),
            new Module("Scheduler", "clock-outline", "Repeated and one-off jobs, also across several servers"),
            new Module("OpenAPI", "api", "API description from your code and its comments, with Swagger UI"),
            new Module("Mail", "email-outline", "Mail over SMTP, signed and queued"),
            new Module("Client", "swap-horizontal", "Calls to other services"),
            new Module("Test", "test-tube", "The whole application inside a test"),
            new Module("HTTP", "web", "The HTTP server on its own, without the framework"));

    private final Examples examples;

    @Get("/")
    public HomePage home() {
        HomePage page = new HomePage();
        page.setDescription(DESCRIPTION);
        page.setExamples(examples.all());
        page.setModules(MODULES);
        return page;
    }

    @Get("/sitemap.xml")
    public Sitemap sitemap() {
        return new Sitemap().add("/");
    }
}
