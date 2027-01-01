package com.williamsolari.jolt.service;

import com.williamsolari.docs.Docs;
import com.williamsolari.docs.DocsSource;
import com.williamsolari.github.GitHub;
import io.github.b077as.summer.core.Component;
import io.github.b077as.summer.core.Config;
import io.github.b077as.summer.core.Default;
import io.github.b077as.summer.scheduler.Every;
import io.github.b077as.summer.scheduler.Retry;

/** The documentation of jpack, written in its repository. It is shown on the Jolt site, under {@code /jpack/docs}. */
@Component
public class JpackDocs {
    private final DocsSource source;
    private final DocBook book;

    public JpackDocs(GitHub github, @Config("docs.jpack.version") String version, @Config("docs.jpack.folder") @Default("") String folder,
                     @Config("docs.copies") String copies, @Config("links.jpack") String repository) {
        book = new DocBook("jpack", "jpack", "/jpack", "/jpack/docs", repository);
        source = new DocsSource(github, "jpack", version, folder, copies, new JoltLook(book.base() + "/"));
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
