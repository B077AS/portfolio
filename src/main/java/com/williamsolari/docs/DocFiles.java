package com.williamsolari.docs;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.ZipInputStream;

/** The Markdown files below {@code <project>-docs/pages/} of a project, from a folder or from the zip file that GitHub makes of a repository. */
final class DocFiles {
    private static final int LARGEST = 1 << 20;

    private DocFiles() {
    }

    static Map<String, String> in(Path folder) throws IOException {
        Map<String, String> files = new TreeMap<>();
        try (var all = Files.walk(folder)) {
            for (Path file : all.filter(f -> f.toString().endsWith(".md")).sorted().toList()) add(files, file.getFileName().toString(), Files.readString(file));
        }
        return files;
    }

    static Map<String, String> in(byte[] zip, String project) throws IOException {
        Map<String, String> files = new TreeMap<>();
        try (var in = new ZipInputStream(new ByteArrayInputStream(zip))) {
            for (var entry = in.getNextEntry(); entry != null; entry = in.getNextEntry()) {
                String name = entry.getName();
                // everything is in one folder named after the project and the version
                if (entry.isDirectory() || !name.endsWith(".md") || !name.startsWith(project + "-docs/pages/", name.indexOf('/') + 1)) continue;
                byte[] text = in.readNBytes(LARGEST + 1);
                if (text.length > LARGEST) throw new IOException(name + " is larger than 1 MB");
                add(files, name.substring(name.lastIndexOf('/') + 1), new String(text, StandardCharsets.UTF_8));
            }
        }
        return files;
    }

    private static void add(Map<String, String> files, String name, String text) {
        String slug = name.substring(0, name.length() - 3);
        if (!slug.matches("[a-z0-9-]+")) throw new IllegalArgumentException("a page cannot be named " + name + ": use small letters, digits and -");
        if (files.put(slug, text) != null) throw new IllegalArgumentException("two pages are named " + name);
    }
}
