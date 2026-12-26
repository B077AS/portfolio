package com.williamsolari.docs;

import com.williamsolari.summer.service.SummerLook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocsTest {
    private static final String HEAD = "---\ntitle: T\ngroup: G\nposition: 1\ndescription: D\n---\n";

    private static Docs docs() throws IOException {
        return new Docs(DocFiles.in(Path.of("src/test/docs")), new SummerLook());
    }

    private static String html(String markdown) {
        return Markdown.read("page", HEAD + markdown, new SummerLook()).html();
    }

    @Test
    void pagesAreInOrder() throws IOException {
        Docs docs = docs();
        assertEquals(List.of("Start", "Going live", "Reference"), docs.groups().stream().map(Docs.Group::name).toList());
        DocPage first = docs.all().getFirst(), middle = docs.all().get(1), last = docs.all().getLast();
        assertEquals("/docs/first-steps", first.path());
        assertEquals(middle, docs.next(first).orElseThrow());
        assertEquals(middle, docs.previous(last).orElseThrow());
        assertTrue(docs.previous(first).isEmpty() && docs.next(last).isEmpty());
        assertEquals(List.of("code--more", "a-table"), first.headings().stream().map(DocPage.Section::id).toList());
    }

    @Test
    void linksCodeAndNotes() throws IOException {
        String html = docs().find("first-steps").orElseThrow().html();
        assertTrue(html.contains("<a href=\"/docs/settings#dbpoolsize\">link</a>"), html);
        assertTrue(html.contains("<a href=\"#a-table\">this page</a>"), html);
        assertTrue(html.contains("<figcaption><span>Hello.java</span>") && html.contains("<span class=\"an\">@App</span>"), html);
        assertTrue(html.contains("<aside class=\"alert note\"><b>Note</b>\n<p>Good to know.</p>"), html);
        assertTrue(html.contains("<div class=\"table\" tabindex=\"0\"><table>") && html.contains("<code>a</code>"), html);
    }

    @Test
    void onlyLinksToOtherWebsitesOpenANewTab() {
        String html = html("[a](https://example.com) [b](settings.md) [c](#d) [e](/new)");
        assertTrue(html.contains("<a href=\"https://example.com\" target=\"_blank\" rel=\"noopener\">a</a>"), html);
        assertEquals(1, html.split("_blank", -1).length - 1, html);
    }

    @Test
    void nothingInAPageBecomesMarkup() {
        String html = html("<script>alert(1)</script>\n\n[x](<javascript:alert(1)>) [y](<\"onclick=\"a>) [w](JavaScript:a) [v](data:text/html,a) `<b>`\n\n```java \"><script>\n</code><script>\n```\n\n## <img src=x>\n\n<div onclick=a>\n\n![z](javascript:1)");
        assertFalse(html.contains("<script") || html.contains("<img src=x") || html.contains("<div onclick"), html);
        assertFalse(html.matches("(?is).*(?:href|src)=\"(?:javascript|data):.*") || html.contains("\"onclick"), html);
        assertEquals(4, html.split("<a href=\"\"", -1).length - 1, html);
    }

    @Test
    void aHeadingCanKeepItsAddress() {
        String html = html("<a id=\"add\"></a>\n\n## 1. Add it\n\n<a id=\"x\" onclick=\"a\"></a>\n\n## Two\n\n<a id=\"alone\"></a>\n\ntext <kbd>F5</kbd> <kbd onclick=\"a\">F6</kbd>");
        assertTrue(html.contains("<h2 id=\"add\">") && html.contains("<h2 id=\"two\">") && html.contains("<kbd>F5</kbd>"), html);
        assertFalse(html.contains("<kbd onclick") || html.contains("<a id="), html);
    }

    @Test
    void headingsOfOneNameHaveDifferentAddresses() {
        String html = html("## Same\n\n## Same\n");
        assertTrue(html.contains("id=\"same\"") && html.contains("id=\"same-1\""), html);
    }

    @Test
    void aPageWithoutItsTitleIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> Markdown.read("page", "## Only text", new SummerLook()));
        assertThrows(IllegalArgumentException.class, () -> Markdown.read("page", "---\ntitle: T\n---\ntext", new SummerLook()));
    }

    @Test
    void theSearchFindsWhatFitsBest() throws IOException {
        Docs docs = docs();
        List<Search.Hit> hits = docs.search("db.pool");
        assertEquals(List.of("/docs/settings#dbpoolsize", "/docs/settings#dbpoolwait"), hits.stream().limit(2).map(Search.Hit::path).toList());
        assertEquals("<mark>db.pool</mark>.size", hits.getFirst().title());
        assertEquals("Settings", hits.getFirst().page());
        assertEquals("/docs/settings", docs.search("SETTINGS").getFirst().path());
        assertEquals("/docs/settings#dbpoolwait", docs.search("long wait").getFirst().path());
        assertTrue(docs.search("").isEmpty() && docs.search("  ").isEmpty() && docs.search("nowhere pool").isEmpty());
        String html = docs.search("a").toString() + docs.search("&").toString() + docs.search("<").toString() + docs.search("\\E.*(").toString();
        assertFalse(html.replaceAll("</?mark>", "").contains("<"), html);
    }

    @Test
    void theZipOfGitHubHoldsTheSamePages() throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(bytes)) {
            for (var file : Map.of("summer-master/README.md", "no page", "summer-master/summer-docs/README.md", "no page",
                    "summer-master/summer-docs/pages/start/one.md", HEAD + "text", "summer-master/other/summer-docs/pages/two.md", "no page").entrySet()) {
                zip.putNextEntry(new ZipEntry(file.getKey()));
                zip.write(file.getValue().getBytes(StandardCharsets.UTF_8));
            }
        }
        assertEquals(List.of("one"), List.copyOf(DocFiles.in(bytes.toByteArray(), "summer").keySet()));
        assertTrue(DocFiles.in("not a zip file".getBytes(StandardCharsets.UTF_8), "summer").isEmpty());
    }
}
