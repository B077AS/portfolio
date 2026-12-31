package com.williamsolari.summer.project;

import com.williamsolari.github.GitHub;
import io.github.b077as.summer.core.Component;
import io.github.b077as.summer.core.Summer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.module.ModuleDescriptor.Version;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Makes new projects from the files in {@code resources/summer/new/}. In them, {@code [[name]]} is replaced, and the lines between
 * {@code ~if pages} (or {@code ~if !pages}), {@code ~else} and {@code ~end} are only there if the project has that part.
 */
@Component
public class ProjectMaker {
    private static final Pattern PLACE = Pattern.compile("\\[\\[(\\w+)]]");
    private static final List<String> SOURCES = List.of("pom.xml", "lombok.config", "gitignore", "README.md", "Dockerfile", "compose.yaml",
            "Application.java", "Modules.java", "AccessRules.java", "Services.java", "Note.java", "NewNote.java", "Notes.java", "NotesController.java", "HelloController.java",
            "HomeController.java", "HomePage.java", "LoginController.java", "LoginPage.java", "Account.java", "Accounts.java", "Users.java",
            "Report.java", "Views.java", "Welcome.java", "Projects.java", "application.properties", "local.properties", "layout.html", "home.html", "login.html",
            "app.css", "ApplicationTest.java");

    private final GitHub github;
    private final String own;
    private final Map<String, String> sources = new HashMap<>();

    public ProjectMaker(GitHub github) throws IOException {
        this.github = github;
        try (var file = Summer.class.getResourceAsStream("version.properties")) {
            Properties summer = new Properties();
            summer.load(file);
            own = summer.getProperty("version");
        }
        for (String name : SOURCES) {
            try (var file = ProjectMaker.class.getResourceAsStream("/summer/new/" + name)) {
                if (file == null) throw new IllegalStateException("there is no file summer/new/" + name);
                sources.put(name, new String(file.readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n"));
            }
        }
    }

    /**
     * The Summer that new projects use: the latest release, and never one before that of this website. The files in {@code summer/new}
     * are written for that one, and what GitHub said may be from before the last update.
     */
    public String version() {
        return github.version("summer").filter(latest -> Version.parse(latest).compareTo(Version.parse(own)) > 0).orElse(own);
    }

    /** The files of a project that has no problems, in the order in which one would like to read them. */
    public List<ProjectFile> files(NewProject project) {
        if (!project.getProblems().isEmpty()) throw new IllegalArgumentException(project.getProblems().toString());
        boolean pages = project.has(Part.PAGES), login = project.has(Part.LOGIN), examples = project.has(Part.EXAMPLES);
        boolean server = project.has(Part.DATA) && project.getDatabase().isServer();
        String java = "src/main/java/" + project.packageName().replace('.', '/') + "/", resources = "src/main/resources/";

        boolean redis = project.has(Part.REDIS);

        Files files = new Files(project);
        files.add(true, java + project.className() + ".java", "Application.java");
        files.add(true, java + "config/Modules.java", "Modules.java");
        files.add(login && (pages || project.has(Part.OPENAPI)), java + "config/AccessRules.java", "AccessRules.java");
        files.add(project.has(Part.CLIENT), java + "config/Services.java", "Services.java");
        // without any route there would be no server
        files.add(!examples, java + "controller/HelloController.java", "HelloController.java");
        files.add(examples && pages, java + "controller/HomeController.java", "HomeController.java");
        files.add(login && pages, java + "controller/LoginController.java", "LoginController.java");
        files.add(examples, java + "controller/NotesController.java", "NotesController.java");
        files.add(login, java + "model/Account.java", "Account.java");
        files.add(examples, java + "model/NewNote.java", "NewNote.java");
        files.add(examples, java + "model/Note.java", "Note.java");
        files.add(login, java + "repository/Accounts.java", "Accounts.java");
        files.add(examples, java + "repository/Notes.java", "Notes.java");
        files.add(examples && project.has(Part.CLIENT), java + "service/Projects.java", "Projects.java");
        files.add(examples && project.has(Part.JOBS), java + "service/Report.java", "Report.java");
        files.add(login, java + "service/Users.java", "Users.java");
        files.add(examples && redis, java + "service/Views.java", "Views.java");
        files.add(examples && project.has(Part.MAIL), java + "service/Welcome.java", "Welcome.java");
        files.add(examples && pages, java + "view/HomePage.java", "HomePage.java");
        files.add(login && pages, java + "view/LoginPage.java", "LoginPage.java");
        files.add(true, resources + "application.properties", "application.properties");
        files.add(pages, resources + "static/css/app.css", "app.css");
        files.add(examples && pages, resources + "templates/home.html", "home.html");
        files.add(pages, resources + "templates/components/layout.html", "layout.html");
        files.add(login && pages, resources + "templates/login.html", "login.html");
        files.add(true, "src/test/java/" + project.packageName().replace('.', '/') + "/" + project.className() + "Test.java", "ApplicationTest.java");
        files.add(server || login || project.has(Part.MAIL), "config/application.properties", "local.properties");
        files.add(true, "pom.xml", "pom.xml");
        files.add(true, "README.md", "README.md");
        files.add(server || redis, "compose.yaml", "compose.yaml");
        files.add(project.has(Part.DOCKER), "Dockerfile", "Dockerfile");
        files.add(true, "lombok.config", "lombok.config");
        files.add(true, ".gitignore", "gitignore");
        return files.all;
    }

    /** All files in one folder with the name of the project. */
    public byte[] zip(NewProject project) {
        var bytes = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(bytes, StandardCharsets.UTF_8)) {
            for (ProjectFile file : files(project)) {
                zip.putNextEntry(new ZipEntry(project.getArtifact() + "/" + file.path()));
                zip.write(file.text().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return bytes.toByteArray();
    }

    private final class Files {
        private final List<ProjectFile> all = new ArrayList<>();
        private final Set<String> conditions = new HashSet<>();
        private final Map<String, String> places;

        private Files(NewProject project) {
            for (Part part : project.getParts()) conditions.add(part.id());
            if (project.has(Part.DATA)) {
                conditions.add(project.getDatabase().id());
                if (project.getDatabase().isServer()) conditions.add("dbserver");
            }
            if (conditions.contains("dbserver") || project.has(Part.REDIS)) conditions.add("compose");
            places = Map.of("summer", version(), "group", project.getGroup(), "artifact", project.getArtifact(), "package", project.packageName(),
                    "Name", project.className(), "title", project.shownTitle(), "port", project.getPort(), "database", project.getArtifact().replace('-', '_'));
        }

        private void add(boolean wanted, String path, String source) {
            if (wanted) all.add(new ProjectFile(path, filled(source)));
        }

        private String filled(String source) {
            StringBuilder out = new StringBuilder();
            Deque<Boolean> open = new ArrayDeque<>();
            for (String line : sources.get(source).lines().toList()) {
                if (line.startsWith("~if ")) {
                    String name = line.substring(4).strip();
                    open.push(name.startsWith("!") ? !conditions.contains(name.substring(1)) : conditions.contains(name));
                }
                else if (line.equals("~else")) open.push(!open.pop());
                else if (line.equals("~end")) open.pop();
                else if (!open.contains(false)) out.append(line).append('\n');
            }
            if (!open.isEmpty()) throw new IllegalStateException(source + " has an ~if without an ~end");
            // where a part is left out, two empty lines can meet
            String text = out.toString().replaceAll("\n{3,}", "\n\n");
            return PLACE.matcher(text).replaceAll(m -> Matcher.quoteReplacement(places.get(m.group(1))));
        }
    }
}
