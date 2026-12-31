package com.williamsolari.summer;

import com.williamsolari.Crawl;
import com.williamsolari.WilliamSolariApplication;
import com.williamsolari.summer.project.ProjectEditor;
import com.williamsolari.summer.project.ProjectMaker;
import com.williamsolari.summer.service.ExampleProject;
import com.williamsolari.docs.Highlight;
import io.github.b077as.json.Json77;
import io.github.b077as.summer.core.Container;
import io.github.b077as.summer.test.SummerTest;
import io.github.b077as.summer.test.TestClient;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SummerTest(value = WilliamSolariApplication.class, properties = {"mail.capture=true", "scheduler.manual=true", "docs.summer.folder=src/test/docs"})
class SummerSiteTest {
    private static String home(Container app) {
        return TestClient.to(app, "summer").get("/").header("Accept", "text/html").send().expect(200).text();
    }

    @Test
    void everyLinkLeadsSomewhere(Container app) {
        Crawl.of(TestClient.to(app, "summer"));
        for (String file : new String[] {"/robots.txt", "/og-image.png", "/shore.svg", "/fonts/jetbrains-mono-latin-400-normal.woff2"}) {
            TestClient.to(app, "summer").get(file).send().expect(200);
        }
    }

    @Test
    void theHomePageShowsEveryModule(Container app) {
        String html = home(app);
        String icons = TestClient.to(app, "summer").get("/icons.svg").send().text();
        for (String m : "starter data redis security pages scheduler openapi monitor mail client test http".split(" ")) {
            assertTrue(html.contains("https://github.com/B077AS/summer/tree/master/summer-" + m + "\""), m);
        }
        var used = java.util.regex.Pattern.compile("/icons\\.svg#([\\w-]+)").matcher(html).results().map(m -> m.group(1)).toList();
        assertTrue(used.size() > 10, used.toString());
        used.forEach(icon -> assertTrue(icons.contains("id=\"" + icon + "\""), icon));
    }

    @Test
    void theHomePageSaysHowToGetSummer(Container app) {
        String html = home(app);
        String version = app.get(ProjectMaker.class).version();
        assertTrue(html.contains("-DarchetypeVersion=" + version + " ") && html.contains("&lt;version&gt;" + version + "&lt;/version&gt;"), html);
    }

    /** What the editor shows is what the link under it downloads. */
    @Test
    void theEditorHasTheFilesOfItsDownload(Container app) throws Exception {
        String html = home(app);
        ProjectEditor example = app.get(ExampleProject.class).now();
        var shown = example.getSources().stream().collect(java.util.stream.Collectors.toMap(ProjectEditor.Source::path, s -> s));
        assertEquals(shown.size(), example.getTree().stream().filter(r -> !r.isFolder()).count());
        assertEquals(java.util.Set.of(-1, 0, 1, 2), shown.values().stream().map(ProjectEditor.Source::tab).collect(java.util.stream.Collectors.toSet()));

        String link = html.substring(html.indexOf("/new/project.zip?"), html.indexOf("\">Download this project")).replace("&amp;", "&");
        try (var in = new java.util.zip.ZipInputStream(new java.io.ByteArrayInputStream(TestClient.to(app, "summer").get(link).send().expect(200).body()))) {
            for (var entry = in.getNextEntry(); entry != null; entry = in.getNextEntry()) {
                var source = shown.remove(entry.getName().substring("beach-notes/".length()));
                assertNotNull(source, entry.getName());
                String code = source.pieces().stream().map(ProjectEditor.Piece::code).collect(java.util.stream.Collectors.joining("\n"));
                assertTrue(html.contains("id=\"" + source.id() + "\"") && source.pieces().stream().allMatch(p -> html.contains(p.code())), source.path());
                String text = code.replaceAll("<[^>]*>", "").replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&amp;", "&");
                assertEquals(new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).stripTrailing(), text, source.path());
            }
        }
        assertTrue(shown.isEmpty(), shown.keySet().toString());
        String controller = example.getSources().stream().filter(s -> s.tab() == 0).findFirst().orElseThrow().pieces().getLast().code();
        assertTrue(controller.contains("<a href=\"#file-src-main-java-com-example-notes-repository-Notes-java\">Notes</a>"), controller);
    }

    @Test
    void searchEnginesGetTheRightAddress(Container app) {
        String html = home(app);
        assertTrue(html.contains("<link rel=\"canonical\" href=\"https://summer.williamsolari.com/\">"), html);
        int at = html.indexOf("application/ld+json\">") + 21;
        assertNotNull(Json77.builder().build().parse(html.substring(at, html.indexOf("</script>", at))));
        assertTrue(TestClient.to(app, "summer").get("/sitemap.xml").send().expect(200).text().contains("<loc>https://summer.williamsolari.com/</loc>"));
    }

    @Test
    void onlyLinksToOtherWebsitesOpenANewTab(Container app) {
        for (String path : List.of("/", "/new", "/privacy", "/docs/first-steps")) {
            String html = TestClient.to(app, "summer").get(path).header("Accept", "text/html").send().expect(200).text();
            var links = Pattern.compile("<a [^>]*href=\"([^\"]*)\"[^>]*>").matcher(html);
            int outside = 0;
            while (links.find()) {
                boolean leaves = links.group(1).startsWith("http");
                assertEquals(leaves, links.group().contains("target=\"_blank\""), path + ": " + links.group());
                if (leaves) outside++;
            }
            assertTrue(outside >= 2, path + " has " + outside);
        }
    }

    @Test
    void theDocsBeginWithTheirFirstPage(Container app) {
        TestClient site = TestClient.to(app, "summer");
        assertEquals("/docs/first-steps", site.get("/docs").header("Accept", "text/html").send().expect(303).header("Location"));
        String html = site.get("/docs/first-steps").header("Accept", "text/html").send().expect(200).text();
        assertTrue(html.contains("<h1>First steps</h1>") && html.contains("aria-current=\"true\">First steps</a>"), html);
        assertTrue(html.contains("<link rel=\"canonical\" href=\"https://summer.williamsolari.com/docs/first-steps\">"), html);
        site.get("/docs/nothing").header("Accept", "text/html").send().expect(404);
        assertTrue(site.get("/sitemap.xml").send().text().contains("<loc>https://summer.williamsolari.com/docs/settings</loc>"));
    }

    /** The menu of a small screen needs no script. In the docs it has the list of pages too. */
    @Test
    void aSmallScreenHasAMenu(Container app) {
        String home = home(app), docs = TestClient.to(app, "summer").get("/docs/first-steps").header("Accept", "text/html").send().expect(200).text();
        for (String html : List.of(home, docs)) {
            assertTrue(html.contains("popovertarget=\"side\"") && html.contains("id=\"side\" popover"), html);
        }
        assertFalse(home.contains("aria-label=\"Docs\""), home);
        String side = docs.substring(docs.indexOf("id=\"side\""), docs.indexOf("</header>"));
        assertTrue(side.contains("aria-label=\"Docs\"") && side.contains("href=\"/docs/first-steps\" aria-current=\"true\""), side);
    }

    @Test
    void theSearchAnswersWithAPageOrOnlyTheList(Container app) {
        TestClient site = TestClient.to(app, "summer");
        String page = site.get("/docs/search?q=pool").header("Accept", "text/html").send().expect(200).text();
        assertTrue(page.contains("</html>") && page.contains("value=\"pool\"") && page.contains("/docs/settings#dbpoolsize"), page);
        String list = site.get("/docs/search?q=pool").header("Accept", "text/html").header("HX-Request", "true").header("HX-Target", "div#results").send().expect(200).text();
        assertTrue(list.strip().startsWith("<div id=\"results\"") && !list.contains("</html>") && list.contains("/docs/settings#dbpoolsize"), list);
        String nothing = site.get("/docs/search?q=%3Cscript%3E").header("Accept", "text/html").send().expect(200).text();
        assertTrue(nothing.contains("Nothing found for \"&lt;script&gt;\""), nothing);
    }

    @Test
    void aNewProjectIsShownAndDownloaded(Container app) throws Exception {
        TestClient site = TestClient.to(app, "summer");
        String page = site.get("/new").header("Accept", "text/html").send().expect(200).text();
        assertTrue(page.contains("my-app.zip, 11 files") && page.contains("placeholder=\"com.example.myapp\""), page);
        assertTrue(page.contains("<link rel=\"canonical\" href=\"https://summer.williamsolari.com/new\">"), page);
        String redis = site.get("/new?artifact=my-app&with=redis").header("Accept", "text/html").send().expect(200).text();
        assertTrue(page.contains("value=\"redis\"") && redis.contains("with=redis"), redis);
        String first = site.get("/new/files").header("Accept", "text/html").send().expect(200).text();
        assertTrue(first.contains("HelloController.java") && !first.contains("NotesController.java"), first);

        String choice = "artifact=beach-shop&group=org.beach&title=&packageName=&port=9000&with=login&with=data&database=postgresql";
        String files = site.get("/new?" + choice).header("Accept", "text/html").header("HX-Request", "true").header("HX-Target", "div#result").send().expect(200).text();
        assertTrue(files.strip().startsWith("<div class=\"result\" id=\"result\"") && !files.contains("</html>") && files.contains("beach-shop.zip"), files);
        String link = files.substring(files.indexOf("/new/files?")).split("\"", 2)[0].replace("&amp;", "&");
        String inside = site.get(link).header("Accept", "text/html").header("Summer-Modal", "1").send().expect(200).text();
        assertTrue(inside.strip().startsWith("<section id=\"modal\"") && !inside.contains("</html>") && inside.contains("java/org.beach.beachshop<"), inside);
        assertTrue(inside.contains("compose.yaml") && inside.contains("aria-label=\"Close\"") && !inside.contains("Download"), inside);

        var zip = site.get("/new/project.zip?" + choice).send().expect(200);
        assertEquals("application/zip", zip.header("Content-Type"));
        assertEquals("attachment; filename=\"beach-shop.zip\"", zip.header("Content-Disposition"));
        try (var in = new java.util.zip.ZipInputStream(new java.io.ByteArrayInputStream(zip.body()))) {
            assertEquals("beach-shop/src/main/java/org/beach/beachshop/BeachShopApp.java", in.getNextEntry().getName());
        }
    }

    @Test
    void aProjectWithAWrongNameIsNotMade(Container app) {
        TestClient site = TestClient.to(app, "summer");
        String bad = "artifact=%3Cscript%3Ealert(1)%3C/script%3E&title=%22%3E%3Cb%3E";
        String page = site.get("/new?" + bad).header("Accept", "text/html").send().expect(200).text();
        assertTrue(page.contains("The name of the project has small letters") && !page.contains("Look inside") && !page.contains("<script>alert") && !page.contains("\"><b>"), page);
        site.get("/new/project.zip?" + bad).header("Accept", "application/json").send().expect(400);
        site.get("/new/files?" + bad).header("Accept", "text/html").send().expect(400);
        site.get("/new/project.zip?artifact=../../x").send().expect(400);
        site.get("/new/project.zip?artifact=x%0d%0aSet-Cookie:a=b").send().expect(400);
    }

    @Test
    void anUnknownPageIsA404(Container app) {
        String html = TestClient.to(app, "summer").get("/nothing").header("Accept", "text/html").send().expect(404).text();
        assertTrue(html.contains("This page does not exist.") && html.contains("noindex"), html);
    }

    @Test
    void codeKeepsItsTextAndItsColours() {
        assertEquals("<span class=\"an\">@Get</span>(<span class=\"st\">&quot;/{id}&quot;</span>) <span class=\"kw\">public</span> List&lt;Note&gt; newest() { } <span class=\"cm\">// new &amp; &quot;old&quot;</span>",
                Highlight.html("@Get(\"/{id}\") public List<Note> newest() { } // new & \"old\""));
        String odd = "\"never closed\n</code><script>alert(1)</script> \"a \\\" b\" /* x <b> */ @ ''";
        String html = Highlight.html(odd);
        assertFalse(html.replaceAll("</?span[^>]*>", "").matches("(?s).*[<>].*"), html);
        assertEquals("<span class=\"an\">db.url</span>=jdbc:h2://x", Highlight.html("db.url=jdbc:h2://x", "properties"));
        assertEquals("&lt;b&gt;", Highlight.html("<b>", "text"));
        assertEquals(odd, html.replaceAll("</?span[^>]*>", "").replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&amp;", "&"));
    }
}
