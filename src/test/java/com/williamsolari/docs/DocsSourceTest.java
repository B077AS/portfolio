package com.williamsolari.docs;

import com.williamsolari.github.GitHub;
import com.williamsolari.jolt.service.JoltLook;
import io.github.b077as.summer.http.HttpServer;
import io.github.b077as.summer.http.ServerConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The pages as they come from GitHub, here one of its own that answers what a test tells it to. */
class DocsSourceTest {
    @TempDir
    private Path copies;
    private HttpServer server;
    private GitHub github;
    private volatile byte[] zip;
    private volatile int sent;

    @BeforeEach
    void start() throws Exception {
        server = HttpServer.start(ServerConfig.builder().port(0).host("127.0.0.1").build(), exchange -> {
            byte[] now = zip;
            if (now == null || !exchange.request().rawPath().equals("/B077AS/jolt/zip/refs/heads/master")) {
                exchange.response().status(500);
                return;
            }
            String mark = "\"" + Arrays.hashCode(now) + "\"";
            exchange.response().header("ETag", mark);
            if (mark.equals(exchange.request().headers().first("If-None-Match"))) {
                exchange.response().status(304);
            } else {
                sent++;
                exchange.response().body(now);
            }
        });
        String address = "http://127.0.0.1:" + server.port();
        github = new GitHub(address, address, address, List.of(), copies.resolve("versions.properties").toString(), "");
    }

    @AfterEach
    void stop() {
        server.close();
    }

    private DocsSource source() {
        return source("");
    }

    private DocsSource source(String folder) {
        return new DocsSource(github, "jolt", "refs/heads/master", folder, copies.toString(), new JoltLook());
    }

    private static byte[] zip(String file, String text) throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var out = new ZipOutputStream(bytes)) {
            out.putNextEntry(new ZipEntry("jolt-master/" + file));
            out.write(text.getBytes(StandardCharsets.UTF_8));
        }
        return bytes.toByteArray();
    }

    private static String page(String title) {
        return "---\ntitle: " + title + "\ngroup: G\nposition: 1\ndescription: D\n---\ntext";
    }

    private static String title(DocsSource source) {
        return source.now().find("one").orElseThrow().title();
    }

    @Test
    void newPagesReplaceTheOldOnes() throws IOException {
        DocsSource source = source();
        assertTrue(source.now().all().isEmpty());
        zip = zip("jolt-docs/pages/one.md", page("First"));
        source.read();
        source.read();
        assertEquals("First", title(source));
        assertEquals(1, sent, "nothing is sent again while nothing changed");
        zip = zip("jolt-docs/pages/one.md", page("Second"));
        source.read();
        assertEquals("Second", title(source));
    }

    @Test
    void aFolderCountsOnlyWhereItExists() throws IOException {
        zip = zip("jolt-docs/pages/one.md", page("From GitHub"));
        DocsSource missing = source(copies.resolve("nowhere").toString());
        missing.read();
        assertEquals("From GitHub", title(missing));
        DocsSource here = source("src/test/jolt-docs");
        here.read();
        assertTrue(here.now().find("one").isEmpty() && here.now().find("tray").isPresent());
    }

    @Test
    void whatCannotBeReadChangesNothing() throws IOException {
        DocsSource source = source();
        zip = zip("jolt-docs/pages/one.md", page("Good"));
        source.read();
        for (byte[] bad : new byte[][] {null, "no zip".getBytes(StandardCharsets.UTF_8), zip("README.md", "no docs"), zip("jolt-docs/pages/one.md", "no title")}) {
            zip = bad;
            assertThrows(RuntimeException.class, source::read);
            assertEquals("Good", title(source));
            assertEquals("Good", title(source()), "after a restart too");
        }
    }
}
