package com.williamsolari.jolt.controller;

import com.williamsolari.jolt.model.Doc;
import com.williamsolari.jolt.service.JoltChangelog;
import com.williamsolari.jolt.service.JoltDocs;
import com.williamsolari.jolt.service.JoltProjects;
import com.williamsolari.jolt.view.ChangelogPage;
import com.williamsolari.jolt.view.DocPage;
import com.williamsolari.jolt.view.HomePage;
import com.williamsolari.jolt.view.JpackPage;
import com.williamsolari.jolt.view.PrivacyPage;
import com.williamsolari.jolt.view.ProjectsPage;
import io.github.b077as.summer.pages.Redirect;
import io.github.b077as.summer.web.Controller;
import io.github.b077as.summer.web.Get;
import io.github.b077as.summer.web.NotFound;
import io.github.b077as.summer.web.Sitemap;
import lombok.RequiredArgsConstructor;

/** The pages of jolt.williamsolari.com. */
@Controller(site = "jolt")
@RequiredArgsConstructor
public class JoltController {
    private static final String HOME =
            "Jolt is an open source Java framework for desktop apps with web UIs. A native window, the web view your OS "
                    + "already has, and Java talking to your page in one process. No Electron, no JNI. Windows and Linux.";
    private static final String JPACK =
            "jpack ships updates to Java desktop apps: the jars, the bundled Java runtime and any other files, downloaded in "
                    + "the background, verified and swapped in atomically. A Maven plugin, a small native stub and a Java library "
                    + "that fit Jolt apps. Windows and Linux.";
    private static final String PROJECTS =
            "Open source desktop applications built with Jolt: the Parsel mail client, the QueryExe database client, the "
                    + "Endpoint Studio API client and SmartJP for learning Japanese. Windows and Linux.";

    private final JoltDocs docs;
    private final JoltChangelog changelog;
    private final JoltProjects projects;

    @Get("/")
    public HomePage home() {
        HomePage page = new HomePage();
        page.setDescription(HOME);
        page.setFirstDocs(docs.some("getting-started", "messaging", "popout-windows"));
        return page;
    }

    /** There is no index of the docs: it goes straight to the first guide. */
    @Get("/docs")
    public Redirect docs() {
        return Redirect.permanent("/docs/getting-started");
    }

    @Get("/docs/{slug}")
    public DocPage doc(String slug) {
        Doc doc = docs.find(slug).orElseThrow(() -> new NotFound("there is no page " + slug));
        DocPage page = new DocPage();
        page.setDoc(doc);
        page.setBody(docs.text(doc));
        page.setGroups(docs.groups());
        page.setPrevious(docs.previous(doc));
        page.setNext(docs.next(doc));
        return page;
    }

    @Get("/projects")
    public ProjectsPage projects() {
        ProjectsPage page = new ProjectsPage();
        page.setDescription(PROJECTS);
        page.setProjects(projects.all());
        page.setFilters(projects.filters());
        return page;
    }

    /** The Parsel case study used to be here; other sites still link to it. */
    @Get("/parsel")
    public Redirect parsel() {
        return Redirect.permanent("/projects#parsel");
    }

    @Get("/jpack")
    public JpackPage jpack() {
        JpackPage page = new JpackPage();
        page.setDescription(JPACK);
        return page;
    }

    @Get("/privacy")
    public PrivacyPage privacy() {
        return new PrivacyPage();
    }

    @Get("/changelog")
    public ChangelogPage changelog() {
        ChangelogPage page = new ChangelogPage();
        page.setReleases(changelog.releases());
        return page;
    }

    @Get("/sitemap.xml")
    public Sitemap sitemap() {
        var updated = docs.all().getFirst().updated();
        Sitemap pages = new Sitemap().add("/", updated);
        for (Doc d : docs.all()) pages.add(d.path(), d.updated());
        return pages.add("/projects", updated).add("/jpack", updated).add("/changelog", updated).add("/privacy", updated);
    }
}
