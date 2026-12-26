package com.williamsolari.github;

import io.github.b077as.summer.client.Http;
import io.github.b077as.summer.client.Reply;
import io.github.b077as.summer.core.Component;
import io.github.b077as.summer.core.Config;
import io.github.b077as.summer.scheduler.Every;
import io.github.b077as.summer.scheduler.Retry;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * What the pages know from GitHub: the latest release of each project, asked for once an hour and never while somebody waits
 * for a page. If GitHub does not answer, the versions of before stay.
 */
@Component
public class GitHub {
    private static final Pattern VERSION = Pattern.compile("v?(\\d+\\.\\d+\\.\\d+)");

    private final Http api;
    private final Http files;
    private final List<String> projects;
    private final Map<String, String> versions = new ConcurrentHashMap<>();

    public GitHub(@Config("github.api") String api, @Config("github.files") String files, @Config("github.projects") List<String> projects) {
        this.api = open(api);
        this.files = open(files);
        this.projects = projects;
    }

    private static Http open(String address) {
        return Http.to(address).header("User-Agent", "williamsolari.com").connectTimeout(Duration.ofSeconds(5)).timeout(Duration.ofSeconds(8)).build();
    }

    /** The latest released version, such as {@code 0.5.0}. Empty until GitHub has answered once. */
    public Optional<String> version(String project) {
        return Optional.ofNullable(versions.get(project));
    }

    /** A text file of a project as it is now. */
    public String file(String project, String path) {
        return ok(files.get("/B077AS/" + project + "/HEAD/" + path).send()).text();
    }

    @Every("1h")
    @Retry(times = 4, after = "2m")
    public void readVersions() {
        List<String> failed = new ArrayList<>();
        for (String project : projects) {
            try {
                String tag = ok(api.get("/repos/B077AS/" + project + "/releases/latest").send()).json(Release.class).tag_name();
                var version = VERSION.matcher(tag);
                if (!version.matches()) throw new IllegalStateException("the tag \"" + tag + "\" is not a version");
                versions.put(project, version.group(1));
            } catch (RuntimeException e) {
                failed.add(project + ": " + e.getMessage());        // the others are still worth asking for
            }
        }
        if (!failed.isEmpty()) throw new IllegalStateException("no version from GitHub for " + String.join(", ", failed));
    }

    private static Reply ok(Reply reply) {
        if (!reply.ok()) throw new IllegalStateException("GitHub answered " + reply.status());
        return reply;
    }

    private record Release(String tag_name) {
    }
}
