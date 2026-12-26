package com.williamsolari.summer.service;

import com.williamsolari.docs.Docs;
import com.williamsolari.docs.DocsSource;
import com.williamsolari.github.GitHub;
import io.github.b077as.summer.core.Component;
import io.github.b077as.summer.core.Config;
import io.github.b077as.summer.core.Default;
import io.github.b077as.summer.scheduler.Every;
import io.github.b077as.summer.scheduler.Retry;

/** The documentation of Summer. It is written in the repository of Summer, so that it changes together with the code. */
@Component
public class SummerDocs {
    private final DocsSource source;

    public SummerDocs(GitHub github, @Config("docs.summer.version") String version, @Config("docs.summer.folder") @Default("") String folder,
                      @Config("docs.copies") String copies) {
        source = new DocsSource(github, "summer", version, folder, copies, new SummerLook());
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
