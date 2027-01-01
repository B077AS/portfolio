package com.williamsolari.jolt.service;

import com.williamsolari.docs.Docs;
import com.williamsolari.docs.DocsSource;
import com.williamsolari.github.GitHub;
import io.github.b077as.summer.core.Component;
import io.github.b077as.summer.core.Config;
import io.github.b077as.summer.core.Default;
import io.github.b077as.summer.scheduler.Every;
import io.github.b077as.summer.scheduler.Retry;

/** The documentation of Jolt. It is written in the repository of Jolt, so that it changes together with the code. */
@Component
public class JoltDocs {
    private final DocsSource source;
    private final DocBook book;

    public JoltDocs(GitHub github, @Config("docs.jolt.version") String version, @Config("docs.jolt.folder") @Default("") String folder,
                    @Config("docs.copies") String copies, @Config("links.jolt") String repository) {
        book = new DocBook("Jolt", "docs", "/", "/docs", repository);
        source = new DocsSource(github, "jolt", version, folder, copies, new JoltLook());
    }

    public DocBook book() {
        return book;
    }

    public Docs now() {
        return source.now();
    }

    @Every("15m")
    @Retry(times = 3, after = "1m")
    public void read() {
        source.read();
    }
}
