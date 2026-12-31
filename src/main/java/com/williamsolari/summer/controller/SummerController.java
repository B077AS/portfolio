package com.williamsolari.summer.controller;

import com.williamsolari.docs.DocPage;
import com.williamsolari.docs.Docs;
import com.williamsolari.summer.model.Module;
import com.williamsolari.summer.project.ProjectMaker;
import com.williamsolari.summer.service.ExampleProject;
import com.williamsolari.summer.service.SummerDocs;
import com.williamsolari.summer.view.DocsPage;
import com.williamsolari.summer.view.HomePage;
import com.williamsolari.summer.view.PrivacyPage;
import com.williamsolari.summer.view.SearchPage;
import io.github.b077as.summer.pages.Redirect;
import io.github.b077as.summer.web.Controller;
import io.github.b077as.summer.web.Get;
import io.github.b077as.summer.web.NotFound;
import io.github.b077as.summer.web.Sitemap;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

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
            new Module("Redis", "memory", "Values, counters, rankings and locks that all your servers share, also for sessions and caches"),
            new Module("Security", "shield-lock", "Form login, sessions, JWT, OpenID Connect, API keys, second factor, rate limits"),
            new Module("Pages", "file-code", "HTML templates checked by the build, with htmx"),
            new Module("Scheduler", "clock-outline", "Repeated and one-off jobs, also across several servers"),
            new Module("OpenAPI", "api", "API description from your code and its comments, with Swagger UI"),
            new Module("Monitor", "heart-pulse", "/health for load balancers, /metrics for Prometheus, and your own checks"),
            new Module("Mail", "email-outline", "Mail over SMTP, signed and queued"),
            new Module("Client", "swap-horizontal", "Calls to other services"),
            new Module("Test", "test-tube", "The whole application inside a test"),
            new Module("HTTP", "web", "The HTTP server on its own, without the framework"));

    private final ExampleProject example;
    private final SummerDocs docs;
    private final ProjectMaker projects;

    @Get("/")
    public HomePage home() {
        HomePage page = new HomePage();
        page.setDescription(DESCRIPTION);
        page.setExample(example.now());
        page.setModules(MODULES);
        page.setVersion(projects.version());
        return page;
    }

    /** The docs begin with their first page. */
    @Get("/docs")
    public Redirect docs() {
        return new Redirect(docs.now().ready().all().getFirst().path());
    }

    @Get("/docs/{slug}")
    public DocsPage doc(String slug) {
        Docs now = docs.now().ready();
        DocPage doc = now.find(slug).orElseThrow(() -> new NotFound("there is no page " + slug));
        DocsPage page = new DocsPage();
        page.setDoc(doc);
        page.setGroups(now.groups());
        page.setPrevious(now.previous(doc));
        page.setNext(now.next(doc));
        return page;
    }

    /** The whole page, or only what was found when the search field asks while somebody types. */
    @Get("/docs/search")
    public SearchPage search(Optional<String> q) {
        Docs now = docs.now();
        SearchPage page = new SearchPage();
        page.setWords(q.orElse("").strip());
        page.setHits(now.search(page.getWords()));
        page.setGroups(now.groups());
        return page;
    }

    @Get("/privacy")
    public PrivacyPage privacy() {
        return new PrivacyPage();
    }

    @Get("/sitemap.xml")
    public Sitemap sitemap() {
        Sitemap pages = new Sitemap().add("/").add("/new").add("/privacy");
        for (DocPage doc : docs.now().all()) pages.add(doc.path());
        return pages;
    }
}
