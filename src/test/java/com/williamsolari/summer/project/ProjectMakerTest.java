package com.williamsolari.summer.project;

import com.williamsolari.github.GitHub;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.io.TempDir;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.zip.ZipInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What somebody downloads from "New project" compiles, and its own test passes. */
class ProjectMakerTest {
    private static final List<Part> CODE = List.of(Part.PAGES, Part.DATA, Part.REDIS, Part.LOGIN, Part.JOBS, Part.MAIL, Part.OPENAPI, Part.CLIENT, Part.EXAMPLES);
    /** A server for the tests of the projects with Redis. They close its connections, so it should be one for tests only. */
    private static final String REDIS = System.getProperty("summer.test.redis");

    private static ProjectMaker maker() throws IOException {
        return maker(Path.of("target/no-versions"));
    }

    /** @param versions the copy of what GitHub said */
    private static ProjectMaker maker(Path versions) throws IOException {
        String nobody = "http://127.0.0.1:1";
        return new ProjectMaker(new GitHub(nobody, nobody, nobody, List.of("summer"), versions.toString(), ""));
    }

    private static NewProject project(String artifact, String database, String... parts) {
        return new NewProject("com.example", artifact, "", "", "8080", List.of(parts), List.of(parts).contains("data") ? database : "none");
    }

    @Test
    void theDatabaseSaysWhetherThereIsOne() {
        assertTrue(chosen(List.of(), "postgresql").has(Part.DATA));
        assertEquals(DatabaseKind.H2, chosen(List.of("data"), "").getDatabase());
        assertFalse(chosen(List.of("data"), "none").has(Part.DATA));
        assertFalse(chosen(List.of(), "").has(Part.DATA));
    }

    private static NewProject chosen(List<String> parts, String database) {
        return new NewProject("com.example", "my-app", "", "", "8080", parts, database);
    }

    private static NewProject wrong(String group, String artifact, String title, String ownPackage, String port) {
        return new NewProject(group, artifact, title, ownPackage, port, List.of(), "h2");
    }

    /**
     * Projects with Redis are only compiled without {@code -Dsummer.test.redis=<url>}.
     * With {@code -Dprojects.all=true} every combination, which takes some minutes. Do so after changing a file in {@code summer/new}.
     * {@code -Dprojects.all=1/4} is the first quarter of them, to run four at once, each in a copy of this project.
     */
    @TestFactory
    Stream<DynamicTest> theProjectsWork(@TempDir Path folder) throws IOException {
        ProjectMaker maker = maker();
        List<String[]> choices = new ArrayList<>();
        String all = System.getProperty("projects.all");
        if (all != null) {
            String[] part = (all.equals("true") ? "1/1" : all).split("/");
            for (int bits = Integer.parseInt(part[0]) - 1; bits < 1 << CODE.size(); bits += Integer.parseInt(part[1])) {
                int chosen = bits;
                choices.add(IntStream.range(0, CODE.size()).filter(i -> (chosen >> i & 1) == 1).mapToObj(i -> CODE.get(i).id()).toArray(String[]::new));
            }
        }
        else {
            for (String line : List.of("", "examples", "pages data", "pages data examples", "pages login", "data login", "login openapi examples", "client mail jobs",
                    "pages data login jobs mail openapi client examples docker", "data jobs examples", "pages login examples",
                    "redis", "redis examples", "redis login openapi client examples", "pages data redis login jobs mail openapi client examples docker")) {
                choices.add(line.isEmpty() ? new String[0] : line.split(" "));
            }
        }
        return choices.stream().map(parts -> DynamicTest.dynamicTest(String.join(" ", parts) + ".", () ->
                build(maker.files(project("my-app", "h2", parts)), folder.resolve("p" + String.join("-", parts)), List.of(parts))));
    }

    private static void build(List<ProjectFile> files, Path folder, List<String> parts) throws IOException {
        Path out = Files.createDirectories(folder.resolve("out"));
        List<Path> java = new ArrayList<>();
        List<Path> tests = new ArrayList<>();
        for (ProjectFile file : files) {
            assertFalse(file.text().contains("[[") || file.text().contains("~if") || file.text().contains("~end"), file.path());
            assertFalse(file.text().contains("\n\n\n"), file.path() + " has two empty lines:\n" + file.text());
            Path to = file.path().startsWith("src/main/resources/") ? out.resolve(file.path().substring(19)) : folder.resolve(file.path());
            Files.createDirectories(to.getParent());
            Files.writeString(to, file.text());
            if (file.path().startsWith("src/test/")) tests.add(to);
            else if (file.path().endsWith(".java")) java.add(to);
        }
        // only the jars that are in its pom.xml
        List<String> missing = Stream.of("data", "redis", "security", "openapi", "pages", "mail").filter(m -> !parts.contains(m.equals("security") ? "login" : m)).toList();
        String all = System.getProperty("java.class.path");
        String libraries = Stream.of(all.split(File.pathSeparator)).filter(jar -> !jar.contains("classes") && missing.stream().noneMatch(m -> jar.contains("summer-" + m)))
                .collect(Collectors.joining(File.pathSeparator));
        compile(java, out, libraries, "lombok.launch.AnnotationProcessorHider$AnnotationProcessor,io.github.b077as.summer.processor.SummerProcessor,"
                + "io.github.b077as.summer.processor.ClaimProcessor");
        compile(tests, out, out + File.pathSeparator + all, null);
        if (parts.contains("redis") && REDIS == null) return;

        Thread thread = Thread.currentThread();
        ClassLoader before = thread.getContextClassLoader();
        try (var loader = new URLClassLoader(new URL[] {out.toUri().toURL()}, new WithoutThisWebsite(before))) {
            thread.setContextClassLoader(loader);
            if (parts.contains("redis")) System.setProperty("redis.url", REDIS);        // wins over the project's own
            var summary = new SummaryGeneratingListener();
            LauncherFactory.create().execute(LauncherDiscoveryRequestBuilder.request()
                    .selectors(DiscoverySelectors.selectClass(loader, "com.example.myapp.MyAppTest")).build(), summary);
            StringBuilder said = new StringBuilder();
            summary.getSummary().getFailures().forEach(f -> said.append(f.getTestIdentifier().getDisplayName()).append(": ").append(f.getException()).append('\n'));
            assertEquals("", said.toString());
            assertTrue(summary.getSummary().getTestsSucceededCount() > 0);
        } finally {
            System.clearProperty("redis.url");
            thread.setContextClassLoader(before);
        }
    }

    /** The libraries, but none of the settings, pages and styles of this website. */
    private static final class WithoutThisWebsite extends ClassLoader {
        private WithoutThisWebsite(ClassLoader all) {
            super(all);
        }

        private static boolean isOurs(URL url) {
            return url != null && url.getProtocol().equals("file");
        }

        @Override
        public URL getResource(String name) {
            URL found = super.getResource(name);
            return isOurs(found) ? null : found;
        }

        @Override
        public Enumeration<URL> getResources(String name) throws IOException {
            return Collections.enumeration(Collections.list(super.getResources(name)).stream().filter(url -> !isOurs(url)).toList());
        }
    }

    private static void compile(List<Path> sources, Path out, String libraries, String processors) throws IOException {
        var problems = new DiagnosticCollector<JavaFileObject>();
        var compiler = ToolProvider.getSystemJavaCompiler();
        List<String> options = new ArrayList<>(List.of("-d", out.toString(), "-classpath", libraries, "-parameters", "-Xlint:all,-processing", "-Werror"));
        if (processors == null) options.add("-proc:none");
        else options.addAll(List.of("-processorpath", System.getProperty("java.class.path"), "-processor", processors));
        try (var manager = compiler.getStandardFileManager(problems, null, StandardCharsets.UTF_8)) {
            boolean ok = compiler.getTask(null, manager, problems, options, null, manager.getJavaFileObjectsFromPaths(sources)).call();
            assertTrue(ok, problems.getDiagnostics().stream().filter(d -> d.getKind() != Diagnostic.Kind.NOTE)
                    .map(d -> (d.getSource() == null ? "" : Path.of(d.getSource().getName()).getFileName() + ":" + d.getLineNumber() + " ") + d.getMessage(Locale.ROOT))
                    .collect(Collectors.joining("\n")));
        }
    }

    @Test
    void everyDatabaseHasItsDriverAndItsAddress() throws IOException {
        for (DatabaseKind kind : DatabaseKind.values()) {
            if (kind == DatabaseKind.NONE) continue;
            List<ProjectFile> files = maker().files(project("beach-shop", kind.id(), "data", "docker"));
            String properties = text(files, "src/main/resources/application.properties");
            assertTrue(properties.contains("db.url=jdbc:" + kind.id() + ":"), properties);
            assertEquals(kind.isServer(), files.stream().anyMatch(f -> f.path().equals("compose.yaml")), kind.id());
            assertEquals(kind.isServer(), files.stream().anyMatch(f -> f.path().equals("config/application.properties")), kind.id());
            if (kind.isServer()) {
                assertTrue(properties.contains("/beach_shop\ndb.user=beach_shop\n"), properties);
                assertTrue(text(files, "config/application.properties").contains("db.password=beach_shop\n"));
                assertTrue(text(files, "compose.yaml").contains("127.0.0.1:"), "the database is for this computer only");
            }
            String pom = text(files, "pom.xml");
            assertTrue(pom.contains("<artifactId>h2</artifactId>"), "the test uses it");
            assertEquals(kind == DatabaseKind.H2 ? 1 : 2, pom.split("<version>[\\d.]+</version>", -1).length - 3, pom);
            assertFalse(properties.contains("password"), "a password belongs into the other file");
        }
    }

    private static String text(List<ProjectFile> files, String path) {
        return files.stream().filter(f -> f.path().equals(path)).findFirst().orElseThrow().text();
    }

    @Test
    void theZipHasOneFolder() throws IOException {
        List<String> names = new ArrayList<>();
        try (var zip = new ZipInputStream(new ByteArrayInputStream(maker().zip(project("beach-shop", "h2", "pages"))))) {
            for (var entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) names.add(entry.getName());
        }
        assertTrue(names.stream().allMatch(n -> n.startsWith("beach-shop/")), names.toString());
        assertTrue(names.contains("beach-shop/src/main/java/com/example/beachshop/BeachShopApp.java"), names.toString());
        assertTrue(names.contains("beach-shop/.gitignore") && names.contains("beach-shop/pom.xml"), names.toString());
    }

    @Test
    void namesAreMadeFromTheProjectsName() {
        assertEquals("MyApp", project("app", "h2").className());
        assertEquals("NotesApp", project("notes", "h2").className());
        assertEquals("MyApp", project("my-app", "h2").className());
        assertEquals("Beach Shop", project("beach-shop", "h2").shownTitle());
        assertEquals("com.example.beachshop", project("beach-shop", "h2").packageName());
    }

    @Test
    void nothingStrangeGetsIntoAProject() throws IOException {
        for (String bad : List.of("", "../x", "a/b", "a\\b", "A", "a b", "a--b", "-a", "1a", "a.b", "a\nb", "a\"b", "a<b", "é", "con", "x".repeat(51))) {
            NewProject project = wrong("com.example", bad, "", "", "8080");
            assertTrue(project.getProblems().containsKey("artifact"), bad);
            assertThrows(IllegalArgumentException.class, () -> maker().zip(project));
        }
        for (String bad : List.of("", "com..example", "com.", ".com", "com.Example", "com/example", "com.class", "java.util", "com.aux", "com.1a",
                "io.github.b077as.summer", "io.github.b077as.summer.web", "a\nb", "x".repeat(101))) {
            assertTrue(wrong(bad, "my-app", "", "", "8080").getProblems().containsKey("group"), bad);
            assertTrue(bad.isEmpty() || wrong("com.example", "my-app", "", bad, "8080").getProblems().containsKey("package"), bad);
        }
        for (String bad : List.of("a\nserver.port=1", "a<b>", "a & b", "a\\u0041", "${user.home}", "\"a\"", " .", "x".repeat(61))) {
            assertTrue(wrong("com.example", "my-app", bad, "", "8080").getProblems().containsKey("title"), bad);
        }
        for (String bad : List.of("", "0", "65536", "99999", "-1", "8080x", "٣", "080")) {
            assertTrue(wrong("com.example", "my-app", "", "", bad).getProblems().containsKey("port"), bad);
        }
        assertTrue(wrong("com.example", "class", "", "", "8080").getProblems().containsKey("artifact"));
        assertTrue(wrong("com.example", "my-app", "William's café no. 2", "org.beach.shop", "80").getProblems().isEmpty());
    }

    @Test
    void newProjectsUseTheLatestSummer(@TempDir Path folder) throws IOException {
        Path versions = Files.writeString(folder.resolve("versions.properties"), "summer=12.3.4\n");
        assertEquals("12.3.4", maker(versions).version());
        Path old = Files.writeString(folder.resolve("old.properties"), "summer=0.1.0\n");
        assertEquals(maker().version(), maker(old).version(), "the files of a new project are written for the Summer of this website");
        assertTrue(text(maker(versions).files(project("my-app", "h2")), "pom.xml").contains("<artifactId>summer-app</artifactId>\n        <version>12.3.4</version>"));

        String pom = Files.readString(Path.of("pom.xml"));
        assertEquals(pom.substring(pom.indexOf("<version>") + 9, pom.indexOf("</version>")), maker().version(), "GitHub has not answered yet");
    }

    @Test
    void redisHasItsAddressAndItsServer() throws IOException {
        ProjectMaker maker = maker();
        List<ProjectFile> files = maker.files(project("my-app", "h2", "redis", "examples"));
        assertTrue(text(files, "pom.xml").contains("<artifactId>summer-redis</artifactId>"));
        String properties = text(files, "src/main/resources/application.properties");
        assertTrue(properties.contains("\nredis.url=redis://localhost:6379\n") && properties.contains("\ncache.store=redis\n"), properties);
        assertFalse(properties.contains("security.store"), properties);
        assertTrue(text(maker.files(project("my-app", "h2", "redis", "login")), "src/main/resources/application.properties").contains("\nsecurity.store=redis\n"));
        assertTrue(text(files, "src/main/java/com/example/myapp/config/Modules.java").contains("        Redis.class,\n"));
        assertTrue(text(files, "src/main/java/com/example/myapp/service/Views.java").contains("redis.counters("));
        String compose = text(files, "compose.yaml");
        assertTrue(compose.contains("127.0.0.1:6379") && !compose.contains("database"), compose);
        compose = text(maker.files(project("my-app", "mysql", "redis", "data")), "compose.yaml");
        assertTrue(compose.contains("127.0.0.1:6379") && compose.contains("127.0.0.1:3306") && compose.endsWith("\nvolumes:\n  database:\n"), compose);
    }
}
