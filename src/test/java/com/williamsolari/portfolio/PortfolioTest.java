package com.williamsolari.portfolio;

import com.williamsolari.WilliamSolariApplication;
import com.williamsolari.portfolio.service.ProjectCatalog;
import io.github.b077as.summer.test.SummerTest;
import io.github.b077as.summer.test.TestClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SummerTest(value = WilliamSolariApplication.class, properties = {"mail.capture=true", "scheduler.manual=true"})
class PortfolioTest {
    @Test
    void theHomePageShowsEveryProject(TestClient client, ProjectCatalog catalog) {
        String html = client.get("/").send().expect(200).text();
        assertTrue(html.contains("<title>William Solari - Full-Stack Developer</title>"), html);
        assertFalse(catalog.projects().isEmpty());
        catalog.projects().forEach(p -> assertTrue(html.contains("<h3>" + p.name() + "</h3>") && html.contains(p.primaryLink().url()), p.name()));
    }

    @Test
    void thePrivacyPageLinksBackToTheHomePage(TestClient client) {
        String html = client.get("/privacy").send().expect(200).text();
        assertTrue(html.contains("href=\"/#about\"") && html.contains("https://williamsolari.com/privacy"), html);
    }

    @Test
    void noPageSetsACookie(TestClient client) {
        assertNull(client.get("/").send().header("Set-Cookie"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/css/base.css", "/css/icons.css", "/js/main.js", "/fonts/materialdesignicons-webfont.woff2", "/images/william.jpg",
            "/favicon.svg", "/robots.txt", "/sitemap.xml"})
    void filesAreServed(String file, TestClient client) {
        client.get(file).send().expect(200);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/nothing", "/application.properties", "/portfolio/projects.json", "/templates/portfolio/home.html"})
    void anythingElseGoesHome(String path, TestClient client) {
        assertEquals("/", client.get(path).send().expect(303).header("Location"));
    }
}
