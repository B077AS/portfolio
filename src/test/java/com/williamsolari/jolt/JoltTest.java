package com.williamsolari.jolt;

import com.williamsolari.Crawl;
import com.williamsolari.WilliamSolariApplication;
import com.williamsolari.jolt.service.JoltDocs;
import com.williamsolari.jolt.service.JpackDocs;
import io.github.b077as.json.Json77;
import io.github.b077as.json.JsonObject;
import io.github.b077as.summer.core.Container;
import io.github.b077as.summer.core.Summer;
import io.github.b077as.summer.http.HttpServer;
import io.github.b077as.summer.http.ServerConfig;
import io.github.b077as.summer.scheduler.Jobs;
import io.github.b077as.summer.test.TestClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Jolt site, with a GitHub of its own that answers what a test tells it to. */
class JoltTest {
    private static final String CHANGELOG = "/B077AS/jolt/HEAD/CHANGELOG.md";
    private static final Pattern DATA = Pattern.compile("<script type=\"application/ld\\+json\">(.*?)</script>", Pattern.DOTALL);

    private final Map<String, String> github = new ConcurrentHashMap<>();
    private final Map<String, String> tokens = new ConcurrentHashMap<>();
    private final AtomicInteger questions = new AtomicInteger();
    private volatile int refusal = 500;
    @TempDir
    private Path data;
    private HttpServer githubServer;
    private Container app;
    private TestClient jolt;

    @BeforeEach
    void start() throws Exception {
        githubServer = HttpServer.start(ServerConfig.builder().port(0).host("127.0.0.1").build(), exchange -> {
            String answer = github.get(exchange.request().rawPath());
            if (exchange.request().rawPath().startsWith("/repos/")) questions.incrementAndGet();
            tokens.put(exchange.request().rawPath(), String.valueOf(exchange.request().headers().first("Authorization")));
            if (answer == null) exchange.response().status(refusal);
            else exchange.response().body(answer);
        });
        open();
    }

    private void open() {
        String address = "http://127.0.0.1:" + githubServer.port();
        app = Summer.builder(WilliamSolariApplication.class).property("server.enabled", "false").property("mail.capture", "true")
                .property("scheduler.manual", "true").property("github.api", address).property("github.files", address).property("github.token", "secret").property("github.copy", data.resolve("versions.properties").toString())
                .property("github.zips", address).property("docs.summer.folder", "src/test/docs").property("docs.jolt.folder", "src/test/jolt-docs")
                .property("docs.jpack.folder", "src/test/jpack-docs").start();
        jolt = TestClient.to(app, "jolt");
    }

    @AfterEach
    void stop() {
        app.close();
        githubServer.close();
    }

    private String page(String path) {
        return jolt.get(path).header("Accept", "text/html").send().expect(200).text();
    }

    private void release(String project, String tag) {
        github.put("/repos/B077AS/" + project + "/releases/latest", "{\"tag_name\": \"" + tag + "\", \"draft\": false}");
    }

    private void hourLater() {
        app.get(Jobs.class).advance(Duration.ofHours(1));
    }

    /** Every page is found from the home page, and no link or anchor in any of them leads nowhere. */
    @Test
    void everyLinkLeadsSomewhere() {
        Map<String, String> pages = Crawl.of(jolt);
        for (var d : app.get(JoltDocs.class).now().all()) assertTrue(pages.containsKey(d.path()), d.path());
        for (var d : app.get(JpackDocs.class).now().all()) assertTrue(pages.containsKey(d.path()), d.path());
    }

    @Test
    void searchEnginesAreToldAboutEveryPageOnce() {
        String sitemap = jolt.get("/sitemap.xml").send().expect(200).text();
        assertTrue(jolt.get("/robots.txt").send().expect(200).text().contains("Sitemap: https://jolt.williamsolari.com/sitemap.xml"));
        var addresses = Pattern.compile("<loc>https://jolt\\.williamsolari\\.com(/[^<]*)</loc><lastmod>\\d{4}-\\d\\d-\\d\\d</lastmod>").matcher(sitemap)
                .results().map(m -> m.group(1)).toList();
        assertEquals(app.get(JoltDocs.class).now().all().size() + app.get(JpackDocs.class).now().all().size() + 5, addresses.size());
        Set<String> titles = new HashSet<>();
        for (String path : addresses) {
            String html = page(path);
            assertTrue(html.contains("<link rel=\"canonical\" href=\"https://jolt.williamsolari.com" + path + "\">"), path);
            assertTrue(titles.add(html.substring(html.indexOf("<title>"), html.indexOf("</title>"))), path);
            assertFalse(html.contains("{{") || html.contains("noindex"), path);
            DATA.matcher(html).results().forEach(m -> assertNotNull(Json77.builder().build().read(m.group(1), JsonObject.class), path));
        }
    }

    @Test
    void pagesThatMovedSayWhereTo() {
        Map.of("/docs", "/docs/getting-started", "/jpack/docs", "/jpack/docs/getting-started", "/parsel", "/projects#parsel", "/docs/tray/", "/docs/tray").forEach((from, to) ->
                assertEquals(to, jolt.get(from).header("Accept", "text/html").send().expect(308).header("Location"), from));
    }

    @Test
    void anUnknownPageIsA404ThatIsNotIndexed() {
        for (String path : new String[] {"/nothing", "/docs/nothing", "/jpack/docs/nothing", "/jpack/docs/messaging", "//evil.example/", "/jolt/docs/tray.html", "/docs/%2e%2e"}) {
            var answer = jolt.get(path).header("Accept", "text/html").send();
            assertTrue(answer.status() == 404 || answer.status() == 400, path + " " + answer.status());
            assertNull(answer.header("Location"), path);
            assertTrue(answer.text().contains("<meta name=\"robots\" content=\"noindex\">") && !answer.text().contains("canonical"), path);
        }
    }

    @Test
    void theDocsComeFromMarkdown() {
        String html = page("/docs/messaging");
        assertTrue(html.contains("<h2 id=\"json\">2. Structured data</h2>") && html.contains("<div class=\"callout\">\n<p>Press <kbd>F5</kbd>.</p>"), html);
        assertTrue(html.contains("<code>a</code><br><code>b</code>") && html.contains("\"dateModified\":\"2026-12-08\""), html);
        assertTrue(page("/docs/getting-started").contains("data-lang=\"java\" data-file=\"build.gradle.kts\"") && page("/docs/getting-started").contains("href=\"/docs/messaging#json\""));
    }

    @Test
    void jpackHasDocsOfItsOwn() {
        String html = page("/jpack/docs/getting-started");
        assertTrue(html.contains("<title>Getting started - jpack documentation</title>") && html.contains("href=\"/jpack/docs/launcher#hand-over\""), html);
        assertTrue(html.contains("<a class=\"find\" href=\"/jpack/docs/search\">") && html.contains("action=\"/jpack/docs/search\""), html);
        assertTrue(html.contains("href=\"https://github.com/B077AS/jpack\"") && !html.contains("href=\"/docs/launcher"), html);
        String found = jolt.get("/jpack/docs/search?q=startAfterExit").header("Accept", "text/html").send().expect(200).text();
        assertTrue(found.contains("href=\"/jpack/docs/launcher#hand-over\""), found);
        assertTrue(page("/docs/search?q=startAfterExit").contains("Nothing found"), "the docs of Jolt are searched alone");
        String landing = page("/jpack");
        assertTrue(landing.contains("<a href=\"/jpack/docs/silent-updates\">Silent updates</a>"), landing);
    }

    @Test
    void theSearchAnswersWithAPageOrOnlyTheList() {
        String page = page("/docs/search?q=structured");
        assertTrue(page.contains("</html>") && page.contains("value=\"structured\"") && page.contains("href=\"/docs/messaging#json\"") && page.contains("content=\"noindex\""), page);
        String list = jolt.get("/docs/search?q=structured").header("Accept", "text/html").header("HX-Request", "true").header("HX-Target", "div#results").send().expect(200).text();
        assertTrue(list.strip().startsWith("<div id=\"results\"") && !list.contains("</html>") && list.contains("href=\"/docs/messaging#json\""), list);
        String nothing = page("/docs/search?q=%3Cscript%3E");
        assertTrue(nothing.contains("Nothing found for \"&lt;script&gt;\""), nothing);
        assertFalse(page("/docs/search").contains("Nothing found"));
        assertTrue(page("/docs/messaging").contains("<a class=\"find\" href=\"/docs/search\">"));
    }

    @Test
    void theOtherSiteHasNoneOfIt() {
        TestClient.to(app).get("/docs/tray").header("Accept", "text/html").send().expect(303);
        assertTrue(TestClient.to(app).get("/").send().expect(200).text().contains("https://williamsolari.com/images/og-image.png"));
    }

    @Test
    void versionsComeFromTheReleases() {
        String before = page("/");
        assertFalse(before.contains("class=\"chip\"") || before.contains("softwareVersion"), "none is known yet");
        assertTrue(page("/docs/getting-started").contains("jolt-core:latest"));

        release("jolt", "v1.2.3");
        release("jpack", "0.9.0");
        release("parsel", "<b>1</b>");                    // not a version
        hourLater();
        assertTrue(page("/").contains("<span class=\"chip\">v1.2.3</span>") && page("/").contains("\"softwareVersion\":\"1.2.3\""), page("/"));
        assertTrue(page("/docs/getting-started").contains("jolt-core:1.2.3"));
        assertTrue(page("/jpack").contains("<span class=\"chip\">jpack v0.9.0</span>") && !page("/jpack").contains("v1.2.3</span>"));
        assertTrue(page("/jpack/docs/getting-started").contains("&lt;version&gt;0.9.0&lt;/version&gt;"));
        assertFalse(page("/projects").contains("<small>v&lt;") || page("/projects").contains("<b>1</b>"));

        github.clear();                                    // GitHub is away: what was known stays
        hourLater();
        assertTrue(page("/").contains("v1.2.3"));
    }

    @Test
    void aRestartAsksForNoVersions() {
        for (String project : List.of("summer", "jolt", "jpack", "parsel", "query-exe", "endpoint-studio", "smartjp")) release(project, "v1.2.3");
        hourLater();
        assertTrue(page("/").contains("v1.2.3"));
        app.close();
        int before = questions.get();
        release("jolt", "v1.2.4");
        open();
        assertTrue(page("/").contains("v1.2.3"), "known from the start");
        app.get(Jobs.class).advance(Duration.ofMinutes(1));
        assertEquals(before, questions.get());
        hourLater();
        assertTrue(page("/").contains("v1.2.4"));
    }

    @Test
    void newProjectsFollowTheReleasesOfSummer() {
        TestClient summer = TestClient.to(app, "summer");
        release("summer", "12.0.0");
        hourLater();
        assertTrue(summer.get("/").send().text().contains("-DarchetypeVersion=12.0.0 "));

        release("summer", "12.1.0");
        hourLater();
        String home = summer.get("/").send().text();
        assertEquals(3, home.split("12\\.1\\.0", -1).length - 1, "the command, the pom.xml below it and the one in the editor");
    }

    @Test
    void theTokenGoesOnlyWhereItIsNeeded() {
        hourLater();
        assertEquals("Bearer secret", tokens.get("/repos/B077AS/jolt/releases/latest"));
        assertEquals("null", tokens.get(CHANGELOG));
    }

    @Test
    void whenGitHubRefusesNothingMoreIsAsked() {
        refusal = 403;
        app.get(Jobs.class).advance(Duration.ofMinutes(50));
        assertEquals(1, questions.get());
    }

    @Test
    void theChangelogComesFromTheRepository() {
        assertTrue(page("/changelog").contains("could not be loaded right now"));
        github.put(CHANGELOG, """
                # Changelog
                ## 1.1.0 - 2026-12-01
                ### Added
                - **Bold** `List<String>` and a [link](https://example.com/a?b=1&c=2)
                  - below <script>alert(1)</script>
                - [no](javascript:alert(2)) "><img src=x onerror=alert(3)>
                ### Not verified
                - secret
                ## 1.0.0
                First release. Not verified: Linux
                """);
        hourLater();
        String html = page("/changelog");
        assertFalse(html.contains("could not be loaded"));
        assertTrue(html.contains("<strong>Bold</strong> <code>List&lt;String&gt;</code> and a <a href=\"https://example.com/a?b=1&amp;c=2\" rel=\"noopener\">link</a>"), html);
        assertFalse(html.contains("<script>alert") || html.contains("<img src=x") || html.contains("href=\"javascript:"), html);
        assertTrue(html.contains("<li class=\"rel\" id=\"v1.0.0\">") && html.contains("datetime=\"2026-12-01\"") && html.contains("First release."), html);
        assertFalse(html.contains("secret") || html.contains("Not verified"), html);

        github.put(CHANGELOG, "<html>an error page</html>");
        hourLater();
        assertTrue(page("/changelog").contains("v1.1.0"), "the last good copy stays");
    }
}
