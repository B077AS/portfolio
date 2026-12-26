package com.williamsolari.summer.service;

import com.williamsolari.docs.Highlight;
import io.github.b077as.summer.core.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** The code on the home page, from {@code resources/summer/examples/}. */
@Component
public class Examples {
    private final List<Example> all;

    /** @param code as HTML */
    public record Example(String id, String name, String text, String code) {
        /** The arrow keys move between tabs, the tab key leaves them. */
        public int tabIndex() {
            return id.equals("json-api") ? 0 : -1;
        }
    }

    public Examples() throws IOException {
        all = List.of(
                example("json-api", "JSON API", "A record goes in, a record comes out. Input is checked first, and an error becomes a proper HTTP answer."),
                example("database", "Database", "The simple queries are already there. For the others you write SQL, and it is checked when the application starts."),
                example("login", "Login", "Routes are closed until you open them. Say who may enter, and ask who it is."),
                example("web-pages", "Web pages", "A class with what the page shows, and an HTML file. A mistake in the template does not compile."),
                example("jobs", "Jobs", "No cron to decode. Keep the jobs in the database, and only one of your servers runs each of them."));
    }

    public List<Example> all() {
        return all;
    }

    private static Example example(String id, String name, String text) throws IOException {
        try (var file = Examples.class.getResourceAsStream("/summer/examples/" + id + ".txt")) {
            if (file == null) throw new IllegalStateException("there is no example " + id);
            String code = new String(file.readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n").strip();
            return new Example(id, name, text, Highlight.html(code));
        }
    }
}
