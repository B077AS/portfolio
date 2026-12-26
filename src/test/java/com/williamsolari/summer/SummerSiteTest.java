package com.williamsolari.summer;

import com.williamsolari.Crawl;
import com.williamsolari.WilliamSolariApplication;
import com.williamsolari.summer.service.Examples;
import com.williamsolari.summer.service.Highlight;
import io.github.b077as.json.Json77;
import io.github.b077as.summer.core.Container;
import io.github.b077as.summer.test.SummerTest;
import io.github.b077as.summer.test.TestClient;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SummerTest(value = WilliamSolariApplication.class, properties = {"mail.capture=true", "scheduler.manual=true"})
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
        assertEquals(10, used.size());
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
        assertEquals(odd, html.replaceAll("</?span[^>]*>", "").replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&amp;", "&"));
    }
}
