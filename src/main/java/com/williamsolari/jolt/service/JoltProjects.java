package com.williamsolari.jolt.service;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

/**
 * The official applications built with Jolt, listed on {@code /projects}.
 *
 * <p>Icons are not copied here: the browser loads them from the {@code .github} folder of each repository. Downloads are the
 * files that every project attaches to its GitHub releases, {@code {file}-Setup.exe} and {@code {file}.AppImage}.
 */
@Component
public class JoltProjects {

    /**
     * A button above the list: a Jolt feature and the projects (repo names) using it. This was read from the projects' source
     * code; check there again before changing it.
     */
    public record Filter(String label, Set<String> repos) {
    }

    public static final class Project {
        private final String repo;
        private final String name;
        private final String file;
        private final String summary;
        private final String stack;
        private final LatestRelease release;

        private Project(String repo, String name, String file, String summary, String stack) {
            this.repo = repo;
            this.name = name;
            this.file = file;
            this.summary = summary;
            this.stack = stack;
            this.release = new LatestRelease(name, "https://api.github.com/repos/B077AS/" + repo + "/releases/latest");
        }

        public String repo() {
            return repo;
        }

        public String name() {
            return name;
        }

        public String summary() {
            return summary;
        }

        public String stack() {
            return stack;
        }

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

        /** The latest released version, or null until GitHub has answered. Never waits for GitHub. */
        public String version() {
            return release.isKnown() ? release.version() : null;
        }
    }

    private final List<Project> projects = List.of(
            new Project("parsel", "Parsel", "Parsel",
                    "A desktop mail client for your own mailbox, over IMAP and SMTP with no cloud in between.",
                    "Java 25, Vue 3, SQLite"),
            new Project("query-exe", "QueryExe", "QueryExe",
                    "A database client for MySQL, MariaDB, PostgreSQL, SQL Server, H2 and SQLite, with Redis browsing too.",
                    "Java 25, Vue 3, JDBC"),
            new Project("endpoint-studio", "Endpoint Studio", "EndpointStudio",
                    "A local-first client for REST and SOAP APIs, with collections, checks and imports.",
                    "Java 25, Vue 3"),
            new Project("smartjp", "SmartJP", "SmartJP",
                    "Learn Japanese, kana first and then kanji. A desktop app that also runs as a website you host.",
                    "Java 25, Spring Boot 4, Vue 3"));

    private final List<Filter> filters = List.of(
            filter("Tray", "parsel"),
            filter("Pop-out windows", "parsel"),
            filter("File dialogs", "parsel", "query-exe", "endpoint-studio"),
            filter("File drop", "query-exe", "endpoint-studio"),
            filter("Startup placeholder", "query-exe", "endpoint-studio"),
            filter("Close questions", "parsel", "query-exe"),
            filter("Spring Boot", "smartjp"));

    public List<Project> all() {
        return projects;
    }

    public List<Filter> filters() {
        return filters;
    }

    private static Filter filter(String label, String... repos) {
        return new Filter(label, Set.of(repos));
    }
}
