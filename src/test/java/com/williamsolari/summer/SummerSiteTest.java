package com.williamsolari.summer;

import com.williamsolari.Crawl;
import com.williamsolari.WilliamSolariApplication;
import com.williamsolari.summer.service.Examples;
import com.williamsolari.docs.Highlight;
import io.github.b077as.json.Json77;
import io.github.b077as.summer.core.Container;
import io.github.b077as.summer.test.SummerTest;
import io.github.b077as.summer.test.TestClient;
import org.junit.jupiter.api.Test;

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
    void theHomePageShowsEveryExampleAndModule(Container app) {
        String html = home(app);
        for (var e : app.get(Examples.class).all()) assertTrue(html.contains("id=\"tab-" + e.id() + "\"") && html.contains(e.code()), e.id());
        String icons = TestClient.to(app, "summer").get("/icons.svg").send().text();
        for (String m : "starter data security pages scheduler openapi mail client test http".split(" ")) {
            assertTrue(html.contains("https://github.com/B077AS/summer/tree/master/summer-" + m + "\""), m);
        }
        var used = java.util.regex.Pattern.compile("/icons\\.svg#([\\w-]+)").matcher(html).results().map(m -> m.group(1)).toList();
        assertEquals(10, used.size());        // the docs have one more, for the search
        used.forEach(icon -> assertTrue(icons.contains("id=\"" + icon + "\""), icon));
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
    void theDocsBeginWithTheirFirstPage(Container app) {
        TestClient site = TestClient.to(app, "summer");
        assertEquals("/docs/first-steps", site.get("/docs").header("Accept", "text/html").send().expect(303).header("Location"));
        String html = site.get("/docs/first-steps").header("Accept", "text/html").send().expect(200).text();
        assertTrue(html.contains("<h1>First steps</h1>") && html.contains("aria-current=\"true\">First steps</a>"), html);
        assertTrue(html.contains("<link rel=\"canonical\" href=\"https://summer.williamsolari.com/docs/first-steps\">"), html);
        site.get("/docs/nothing").header("Accept", "text/html").send().expect(404);
        assertTrue(site.get("/sitemap.xml").send().text().contains("<loc>https://summer.williamsolari.com/docs/settings</loc>"));
    }

    @Test
    void theSearchAnswersWithAPageOrOnlyTheList(Container app) {
        TestClient site = TestClient.to(app, "summer");
        String page = site.get("/docs/search?q=pool").header("Accept", "text/html").send().expect(200).text();
        assertTrue(page.contains("</html>") && page.contains("value=\"pool\"") && page.contains("/docs/settings#dbpoolsize"), page);
        String list = site.get("/docs/search?q=pool").header("Accept", "text/html").header("HX-Request", "true").header("HX-Target", "results").send().expect(200).text();
        assertTrue(list.strip().startsWith("<div id=\"results\"") && !list.contains("</html>") && list.contains("/docs/settings#dbpoolsize"), list);
        String nothing = site.get("/docs/search?q=%3Cscript%3E").header("Accept", "text/html").send().expect(200).text();
        assertTrue(nothing.contains("Nothing found for \"&lt;script&gt;\""), nothing);
    }

    @Test
    void aNewProjectIsShownAndDownloaded(Container app) throws Exception {
        TestClient site = TestClient.to(app, "summer");
        String page = site.get("/new").header("Accept", "text/html").send().expect(200).text();
        assertTrue(page.contains("my-app.zip") && page.contains("src/main/java/com/example/myapp/config/Modules.java"), page);
        assertTrue(page.contains("<link rel=\"canonical\" href=\"https://summer.williamsolari.com/new\">"), page);

        String choice = "artifact=beach-shop&group=org.beach&title=&packageName=&port=9000&with=login&with=data&database=postgresql";
        String files = site.get("/new?" + choice).header("Accept", "text/html").header("HX-Request", "true").header("HX-Target", "files").send().expect(200).text();
        assertTrue(files.strip().startsWith("<div id=\"files\"") && !files.contains("</html>") && files.contains("beach-shop.zip"), files);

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
        assertTrue(page.contains("Something is not right yet") && !page.contains("<script>alert") && !page.contains("\"><b>"), page);
        site.get("/new/project.zip?" + bad).header("Accept", "application/json").send().expect(400);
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
