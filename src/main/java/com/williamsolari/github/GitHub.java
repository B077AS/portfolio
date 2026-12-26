package com.williamsolari.github;

import io.github.b077as.summer.client.Http;
import io.github.b077as.summer.client.Reply;
import io.github.b077as.summer.core.Component;
import io.github.b077as.summer.core.Config;
import io.github.b077as.summer.core.Default;
import io.github.b077as.summer.scheduler.Every;
import io.github.b077as.summer.scheduler.Retry;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * What the pages know from GitHub: the latest release of each project, asked for once an hour and never while somebody waits
 * for a page. If GitHub does not answer, the versions of before stay. They are also in a file: GitHub allows 60 questions an hour
 * without a token, and a restart should not need any.
 */
@Slf4j
@Component
public class GitHub {
    private static final Pattern VERSION = Pattern.compile("v?(\\d+\\.\\d+\\.\\d+)");

    private final Http api;
    private final Http files;
    private final Http zips;
    private final List<String> projects;
    private final Path copy;
    private final Map<String, String> versions = new ConcurrentHashMap<>();
    private boolean known;

    public GitHub(@Config("github.api") String api, @Config("github.files") String files, @Config("github.zips") String zips,
                  @Config("github.projects") List<String> projects, @Config("github.copy") String copy,
                  @Config("github.token") @Default("") String token) {
        this.api = token.isEmpty() ? open(api).build() : open(api).header("Authorization", "Bearer " + token).build();
        this.files = open(files).build();       // public, and without a limit that matters: the token does not go there
        this.zips = open(zips).build();
        this.projects = projects;
        this.copy = Path.of(copy);
        known = readCopy();
    }

    /** Whether it holds every project and is less than an hour old. */
    private boolean readCopy() {
        if (!Files.exists(copy)) return false;
        try (var in = Files.newBufferedReader(copy)) {
            Properties saved = new Properties();
            saved.load(in);
            for (String project : projects) {
                var version = VERSION.matcher(saved.getProperty(project, ""));
                if (version.matches()) versions.put(project, version.group(1));
            }
            return versions.size() == projects.size() && Files.getLastModifiedTime(copy).toInstant().isAfter(Instant.now().minus(Duration.ofHours(1)));
        } catch (IOException | IllegalArgumentException e) {
            return false;       // it is only a copy: GitHub is asked at the start
        }
    }

    private void writeCopy() {
        Properties all = new Properties();
        all.putAll(versions);
        try {
            Files.createDirectories(copy.toAbsolutePath().getParent());
            try (var out = Files.newBufferedWriter(copy)) {
                all.store(out, null);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Http.Builder open(String address) {
        return Http.to(address).header("User-Agent", "williamsolari.com").connectTimeout(Duration.ofSeconds(5)).timeout(Duration.ofSeconds(8));
    }

    /** The latest released version, such as {@code 0.5.0}. Empty until GitHub has answered once. */
    public Optional<String> version(String project) {
        return Optional.ofNullable(versions.get(project));
    }

    /** A text file of a project as it is now. */
    public String file(String project, String path) {
        return ok(files.get("/B077AS/" + project + "/HEAD/" + path).send()).text();
    }

    /** @param mark what changes together with the content */
    public record Zip(byte[] bytes, String mark) {
    }

    /**
     * All files of a project.
     *
     * @param version a branch or a tag
     * @param mark    that of the zip file one already has. The answer is empty if nothing changed since
     */
    public Optional<Zip> zip(String project, String version, String mark) {
        var ask = zips.get("/B077AS/" + project + "/zip/" + version);
        Reply reply = mark.isEmpty() ? ask.send() : ask.header("If-None-Match", mark).send();
        if (reply.status() == 304) return Optional.empty();
        return Optional.of(new Zip(ok(reply).body(), Optional.ofNullable(reply.headers().first("ETag")).orElse("")));
    }

    @Every("1h")
    @Retry(times = 4, after = "2m")
    public void readVersions() {
        if (known) {
            known = false;      // from just before the restart. The next hour asks again
            return;
        }
        List<String> failed = new ArrayList<>();
        for (String project : projects) {
            try {
                Reply reply = api.get("/repos/B077AS/" + project + "/releases/latest").send();
                if (reply.status() == 403 || reply.status() == 429) {
                    log.warn("GitHub answers no more questions for now (without a token, 60 an hour are allowed): the versions stay as they are until the next hour");
                    return;
                }
                String tag = ok(reply).json(Release.class).tag_name();
                var version = VERSION.matcher(tag);
                if (!version.matches()) throw new IllegalStateException("the tag \"" + tag + "\" is not a version");
                versions.put(project, version.group(1));
            } catch (RuntimeException e) {
                failed.add(project + ": " + e.getMessage());        // the others are still worth asking for
            }
        }
        if (!failed.isEmpty()) throw new IllegalStateException("no version from GitHub for " + String.join(", ", failed));
        writeCopy();
    }

    private static Reply ok(Reply reply) {
        if (!reply.ok()) throw new IllegalStateException("GitHub answered " + reply.status());
        return reply;
    }

    private record Release(String tag_name) {
    }
}
