package com.williamsolari.jolt.controller;

import com.williamsolari.docs.DocPage;
import com.williamsolari.docs.Docs;
import com.williamsolari.jolt.service.JoltChangelog;
import com.williamsolari.jolt.service.JoltDocs;
import com.williamsolari.jolt.service.JoltProjects;
import com.williamsolari.jolt.service.JoltSite;
import com.williamsolari.jolt.view.ChangelogPage;
import com.williamsolari.jolt.view.DocsPage;
import com.williamsolari.jolt.view.HomePage;
import com.williamsolari.jolt.view.JpackPage;
import com.williamsolari.jolt.view.PrivacyPage;
import com.williamsolari.jolt.view.ProjectsPage;
import com.williamsolari.jolt.view.SearchPage;
import io.github.b077as.summer.pages.Redirect;
import io.github.b077as.summer.web.Controller;
import io.github.b077as.summer.web.Get;
import io.github.b077as.summer.web.NotFound;
import io.github.b077as.summer.web.Sitemap;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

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

    /** The last change to the pages that are not docs. */
    private static final LocalDate UPDATED = LocalDate.of(2026, 12, 8);

    private final JoltSite site;
    private final JoltDocs docs;
    private final JoltChangelog changelog;
    private final JoltProjects projects;

    @Get("/")
    public HomePage home() {
        HomePage page = new HomePage();
        page.setDescription(HOME);
        Docs now = docs.now();
        page.setFirstDocs(Stream.of("getting-started", "messaging", "popout-windows").flatMap(slug -> now.find(slug).stream()).toList());
        return page;
    }

    /** There is no index of the docs: it goes straight to the first guide. */
    @Get("/docs")
    public Redirect docs() {
        return Redirect.permanent("/docs/getting-started");
    }

    @Get("/docs/{slug}")
    public DocsPage doc(String slug) {
        Docs now = docs.now().ready();
        DocPage doc = now.find(slug).orElseThrow(() -> new NotFound("there is no page " + slug));
        DocsPage page = new DocsPage();
        page.setDoc(doc);
        page.setBody(doc.html().replace("{{version}}", site.version().orElse("latest")));
        page.setGroups(now.groups());
        page.setPrevious(now.previous(doc));
        page.setNext(now.next(doc));
        return page;
    }

    /** The whole page, or only what was found when the search window asks while somebody types. */
    @Get("/docs/search")
    public SearchPage search(Optional<String> q) {
        Docs now = docs.now();
        SearchPage page = new SearchPage();
        page.setWords(q.orElse("").strip());
        page.setHits(now.search(page.getWords()));
        page.setGroups(now.groups());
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
        Sitemap pages = new Sitemap();
        for (String path : List.of("/", "/projects", "/jpack", "/changelog", "/privacy")) pages.add(path, UPDATED);
        for (DocPage doc : docs.now().all()) pages.add(doc.path(), doc.updated().orElse(null));
        return pages;
    }
}
