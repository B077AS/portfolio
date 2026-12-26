package com.williamsolari;

import io.github.b077as.summer.test.TestClient;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Follows every link of a site from its home page, and fails when a link, a file or an anchor is not there. */
public final class Crawl {
    private static final Pattern LINK = Pattern.compile("(?:href|src)=\"(/[^\"]*|#[^\"]*)\"");

    private Crawl() {
    }

    /** @return the pages found, by path */
    public static Map<String, String> of(TestClient site) {
        Map<String, String> pages = new HashMap<>();
        Map<String, String> files = new HashMap<>();
        var open = new ArrayDeque<String>();
        open.add("/");
        while (!open.isEmpty()) {
            String path = open.remove();
            if (pages.containsKey(path) || files.containsKey(path)) continue;
            var answer = site.get(path).header("Accept", "text/html").send();
            if (answer.status() == 303) {
                files.put(path, "");
                open.add(answer.header("Location"));
                continue;
            }
            assertEquals(200, answer.status(), path);
            String type = answer.header("Content-Type");
            if (type == null || !type.startsWith("text/html")) {
                files.put(path, answer.text());
                continue;
            }
            pages.put(path, answer.text());
            LINK.matcher(answer.text()).results().map(m -> m.group(1).replaceFirst("[#?].*", "")).filter(p -> !p.isEmpty()).forEach(open::add);
        }
        pages.forEach((path, html) -> LINK.matcher(html).results().map(m -> m.group(1)).filter(l -> l.contains("#")).forEach(link -> {
            String to = link.substring(0, link.indexOf('#')), anchor = link.substring(link.indexOf('#') + 1);
            String there = to.isEmpty() ? html : pages.getOrDefault(to, files.get(to));
            assertTrue(there.contains("id=\"" + anchor + "\""), path + " links to " + link);
        }));
        return pages;
    }
}
