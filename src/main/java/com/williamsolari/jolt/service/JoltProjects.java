package com.williamsolari.jolt.service;

import com.williamsolari.github.GitHub;
import io.github.b077as.summer.core.Component;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

/**
 * The official applications built with Jolt, listed on {@code /projects}.
 *
 * <p>Icons are not copied here: the browser loads them from the {@code .github} folder of each repository. Downloads are the
 * files that every project attaches to its GitHub releases, {@code {file}-Setup.exe} and {@code {file}.AppImage}.
 */
@Component
@RequiredArgsConstructor
public class JoltProjects {

    /**
     * A button above the list: a Jolt feature and the projects using it (repo names, with a space between them). This was read
     * from the source code of the projects; check there again before changing it.
     */
    public record Filter(String label, String repos) {
    }

    /** @param version the latest released one; empty until GitHub has answered */
    public record Project(String repo, String name, String file, String summary, String stack, Optional<String> version) {
        public String github() {
            return "https://github.com/B077AS/" + repo;
        }

        /** Parsel keeps its icon directly in {@code .github}, the others one level down. */
        public String icon() {
            return "https://raw.githubusercontent.com/B077AS/" + repo + "/HEAD/.github/"
                    + (repo.equals("parsel") ? "" : "assets/") + "icon.png";
        }

        public String windowsDownload() {
            return github() + "/releases/latest/download/" + file + "-Setup.exe";
        }

        public String linuxDownload() {
            return github() + "/releases/latest/download/" + file + ".AppImage";
        }
    }

    private static final List<Project> PROJECTS = List.of(
            project("parsel", "Parsel", "Parsel",
                    "A desktop mail client for your own mailbox, over IMAP and SMTP with no cloud in between.",
                    "Java 25, Vue 3, SQLite"),
            project("query-exe", "QueryExe", "QueryExe",
                    "A database client for MySQL, MariaDB, PostgreSQL, SQL Server, H2 and SQLite, with Redis browsing too.",
                    "Java 25, Vue 3, JDBC"),
            project("endpoint-studio", "Endpoint Studio", "EndpointStudio",
                    "A local-first client for REST and SOAP APIs, with collections, checks and imports.",
                    "Java 25, Vue 3"),
            project("smartjp", "SmartJP", "SmartJP",
                    "Learn Japanese, kana first and then kanji. A desktop app that also runs as a website you host.",
                    "Java 25, Spring Boot 4, Vue 3"));

    private static final List<Filter> FILTERS = List.of(
            filter("Tray", "parsel"),
            filter("Pop-out windows", "parsel"),
            filter("File dialogs", "parsel", "query-exe", "endpoint-studio"),
            filter("File drop", "query-exe", "endpoint-studio"),
            filter("Startup placeholder", "query-exe", "endpoint-studio"),
            filter("Close questions", "parsel", "query-exe"),
            filter("Spring Boot", "smartjp"));

    private final GitHub github;

    public List<Project> all() {
        return PROJECTS.stream().map(p -> new Project(p.repo(), p.name(), p.file(), p.summary(), p.stack(), github.version(p.repo()))).toList();
    }

    public List<Filter> filters() {
        return FILTERS;
    }

    private static Project project(String repo, String name, String file, String summary, String stack) {
        return new Project(repo, name, file, summary, stack, Optional.empty());
    }

    private static Filter filter(String label, String... repos) {
        return new Filter(label, String.join(" ", repos));
    }
}
