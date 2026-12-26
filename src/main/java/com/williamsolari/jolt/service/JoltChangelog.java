package com.williamsolari.jolt.service;

import com.williamsolari.github.GitHub;
import io.github.b077as.summer.core.Component;
import io.github.b077as.summer.scheduler.Every;
import io.github.b077as.summer.scheduler.Retry;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The releases on the changelog page, from the CHANGELOG.md in the Jolt repository, so that a release only needs that file.
 * It is read once an hour; if GitHub does not answer, the last good copy stays.
 */
@Component
@RequiredArgsConstructor
public class JoltChangelog {
    private static final Pattern RELEASE = Pattern.compile("^##\\s+v?(\\d+\\.\\d+\\.\\d+)(?:\\s*[-–]\\s*(\\d{4}-\\d{2}-\\d{2}))?\\s*$");
    private static final Pattern LINK = Pattern.compile("\\[([^\\]]+)]\\((https://[^\\s)]+)\\)");
    private static final Pattern BOLD = Pattern.compile("\\*\\*(.+?)\\*\\*");

    /** One bullet: its text as safe HTML, and the indented bullets under it. */
    public record Item(String html, List<String> subs) {
    }

    /** A group of bullets under a heading such as "Added". The title is empty for plain paragraphs. */
    public record Section(String title, List<Item> items) {
        /** Lowercase title used as a CSS class. */
        public String kind() {
            return title.toLowerCase().replaceAll("[^a-z]", "");
        }
    }

    public record Release(String version, String date, List<Section> sections) {
        public String anchor() {
            return "v" + version;
        }
    }

    private final GitHub github;
    private volatile List<Release> releases = List.of();

    /** Newest first. Empty until GitHub has answered once. */
    public List<Release> releases() {
        return releases;
    }

    @Every("1h")
    @Retry(times = 4, after = "2m")
    public void read() {
        List<Release> parsed = parse(github.file("jolt", "CHANGELOG.md"));
        if (parsed.isEmpty()) throw new IllegalStateException("the changelog of Jolt has no release");
        releases = parsed;
    }

    /** Parses the Keep-a-Changelog style file. Sections that only list what has not been checked are left out. */
    static List<Release> parse(String markdown) {
        List<Release> out = new ArrayList<>();
        String version = null, date = null, title = "";
        List<Section> sections = new ArrayList<>();
        List<Item> items = new ArrayList<>();
        StringBuilder text = null;
        List<String> subs = new ArrayList<>();
        StringBuilder sub = null;
        boolean skip = false;

        for (String raw : (markdown + "\n## end 0.0.0\n").split("\\R")) {
            String line = raw.stripTrailing();
            boolean release = line.startsWith("## ");
            boolean heading = line.startsWith("### ");
            if (release || heading) {
                flush(items, text, subs, sub, skip);
                text = null; sub = null; subs = new ArrayList<>();
                if (version != null && !items.isEmpty() && !skip) sections.add(new Section(title, items));
                items = new ArrayList<>();
                if (release) {
                    if (version != null && !sections.isEmpty()) out.add(new Release(version, date, sections));
                    sections = new ArrayList<>();
                    Matcher m = RELEASE.matcher(line);
                    version = m.matches() ? m.group(1) : null;
                    date = m.matches() ? m.group(2) : null;
                    title = "";
                    skip = false;
                } else {
                    title = line.substring(4).trim();
                    skip = title.toLowerCase().startsWith("not verified");
                }
                continue;
            }
            if (version == null || line.isBlank()) {
                if (line.isBlank() && text != null && version != null) {
                    // a blank line ends a plain paragraph, but a bullet may continue after it only if indented
                    if (title.isEmpty()) {
                        flush(items, text, subs, sub, skip);
                        text = null; sub = null; subs = new ArrayList<>();
                    }
                }
                continue;
            }
            if (line.startsWith("- ")) {
                flush(items, text, subs, sub, skip);
                text = new StringBuilder(line.substring(2)); sub = null; subs = new ArrayList<>();
            } else if (line.matches("^\\s+[-*] .*")) {
                if (sub != null) subs.add(sub.toString());
                sub = new StringBuilder(line.trim().substring(2));
            } else if (line.startsWith(" ") && sub != null) {
                sub.append(' ').append(line.trim());
            } else if (line.startsWith(" ") && text != null) {
                text.append(' ').append(line.trim());
            } else if (text != null && title.isEmpty()) {
                text.append(' ').append(line.trim());
            } else if (text == null) {
                text = new StringBuilder(line.trim()); // plain paragraph under a release
            }
        }
        return out;
    }

    private static void flush(List<Item> items, StringBuilder text, List<String> subs, StringBuilder sub, boolean skip) {
        if (text == null || skip) return;
        List<String> all = new ArrayList<>(subs);
        if (sub != null) all.add(sub.toString());
        items.add(new Item(inline(cutUnverified(text.toString())), all.stream().map(s -> inline(cutUnverified(s))).toList()));
    }

    /** Drops a trailing "Not verified: ..." remark; the site only shows what is confirmed. */
    private static String cutUnverified(String s) {
        int i = s.indexOf("Not verified");
        return i < 0 ? s : s.substring(0, i).stripTrailing();
    }

    /** Escapes the text and turns `code`, **bold** and [links](https://...) into HTML. Nothing else is allowed through. */
    static String inline(String s) {
        // code spans first, so that **bold** around them still works; they are put back after the other rules ran
        List<String> codes = new ArrayList<>();
        StringBuilder text = new StringBuilder();
        String[] parts = s.split("`", -1);
        for (int i = 0; i < parts.length; i++) {
            if (i % 2 == 1 && i < parts.length - 1) {
                text.append('').append(codes.size()).append('');
                codes.add("<code>" + escape(parts[i]) + "</code>");
            } else {
                text.append(i % 2 == 1 ? "`" : "").append(parts[i]); // an unterminated backtick stays plain text
            }
        }
        String t = escape(text.toString());
        t = LINK.matcher(t).replaceAll(m -> "<a href=\"" + Matcher.quoteReplacement(m.group(2)) + "\" rel=\"noopener\">" + Matcher.quoteReplacement(m.group(1)) + "</a>");
        t = BOLD.matcher(t).replaceAll("<strong>$1</strong>");
        for (int i = 0; i < codes.size(); i++) {
            t = t.replace("" + i + "", codes.get(i));
        }
        return t;
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
