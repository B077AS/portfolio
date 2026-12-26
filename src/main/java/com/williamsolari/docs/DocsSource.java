package com.williamsolari.docs;

import com.williamsolari.github.GitHub;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;

/**
 * Where the documentation of one project comes from: its repository on GitHub, or a folder while somebody is writing. If GitHub
 * does not answer, or a new version cannot be read, the pages of before stay. A copy on disk survives a restart.
 */
@Slf4j
public final class DocsSource {
    private final GitHub github;
    private final String project;
    private final String version;
    private final Look look;
    private final Path folder;
    private final Path copy;
    private volatile Docs docs = Docs.NONE;
    private volatile String mark = "";
    private FileTime changed;

    /**
     * @param version a branch or a tag
     * @param folder  the folder with the Markdown files, read again when one of them is saved. If it is empty or does not exist,
     *                GitHub is asked
     * @param copies  the folder for the copy
     * @param look    how the site shows them
     */
    public DocsSource(GitHub github, String project, String version, String folder, String copies, Look look) {
        this.github = github;
        this.project = project;
        this.version = version;
        this.look = look;
        this.folder = !folder.isEmpty() && Files.isDirectory(Path.of(folder)) ? Path.of(folder) : null;
        if (this.folder == null && !folder.isEmpty()) log.warn("there is no folder {}: the docs of {} come from GitHub", folder, project);
        this.copy = Path.of(copies, project + ".zip");
        if (this.folder == null && Files.exists(copy)) docs = readCopy();
    }

    public Docs now() {
        return folder == null ? docs : fromFolder();
    }

    /** Asks GitHub for the pages, and takes them if something changed. */
    public void read() {
        if (folder != null) return;
        var answer = github.zip(project, version, mark);
        if (answer.isEmpty()) return;
        try {
            byte[] zip = answer.get().bytes();
            Docs read = new Docs(DocFiles.in(zip, project), look);
            if (read.all().isEmpty()) throw new IllegalStateException(project + " has no pages in " + version);     // keep those of before
            docs = read;
            Files.createDirectories(copy.toAbsolutePath().getParent());
            Path part = copy.resolveSibling(copy.getFileName() + ".part");
            Files.write(part, zip);
            Files.move(part, copy, StandardCopyOption.REPLACE_EXISTING);
            mark = answer.get().mark();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Docs readCopy() {
        try {
            return new Docs(DocFiles.in(Files.readAllBytes(copy), project), look);
        } catch (IOException | RuntimeException e) {
            return Docs.NONE;       // it is only a copy: GitHub is asked at the start
        }
    }

    private synchronized Docs fromFolder() {
        try (var files = Files.walk(folder)) {
            FileTime last = files.map(DocsSource::time).max(FileTime::compareTo).orElseThrow();
            if (!last.equals(changed)) {
                docs = new Docs(DocFiles.in(folder), look);
                changed = last;
            }
            return docs;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static FileTime time(Path file) {
        try {
            return Files.getLastModifiedTime(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
