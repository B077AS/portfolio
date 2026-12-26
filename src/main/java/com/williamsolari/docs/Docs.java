package com.williamsolari.docs;

import io.github.b077as.summer.http.Status;
import io.github.b077as.summer.web.HttpError;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** All pages of one documentation, in reading order. It never changes: a new version replaces it as a whole. */
public final class Docs {
    public static final Docs NONE = new Docs(Map.of(), null);

    private final List<DocPage> pages;
    private final List<Group> groups;
    private final Map<String, DocPage> bySlug = new LinkedHashMap<>();
    private final Search search;

    /** The pages under one heading of the sidebar. */
    public record Group(String name, List<DocPage> pages) {
    }

    /** @param files the text of each file by its name without {@code .md} */
    public Docs(Map<String, String> files, Look look) {
        List<DocPage> read = new ArrayList<>();
        files.forEach((slug, text) -> read.add(Markdown.read(slug, text, look)));
        read.sort(Comparator.comparingInt(DocPage::position).thenComparing(DocPage::slug));
        Map<String, List<DocPage>> byGroup = new LinkedHashMap<>();
        for (DocPage page : read) byGroup.computeIfAbsent(page.group(), g -> new ArrayList<>()).add(page);
        groups = byGroup.entrySet().stream().map(g -> new Group(g.getKey(), List.copyOf(g.getValue()))).toList();
        pages = groups.stream().flatMap(g -> g.pages().stream()).toList();
        for (DocPage page : pages) bySlug.put(page.slug(), page);
        search = new Search(pages);
    }

    /** These pages, or a 503 if none have been read yet: a 404 would tell search engines that they are gone. */
    public Docs ready() {
        if (pages.isEmpty()) throw new HttpError(Status.SERVICE_UNAVAILABLE, "the docs have not been read yet");
        return this;
    }

    public List<DocPage> all() {
        return pages;
    }

    public List<Group> groups() {
        return groups;
    }

    public Optional<DocPage> find(String slug) {
        return Optional.ofNullable(bySlug.get(slug));
    }

    public Optional<DocPage> previous(DocPage page) {
        int i = pages.indexOf(page);
        return i > 0 ? Optional.of(pages.get(i - 1)) : Optional.empty();
    }

    public Optional<DocPage> next(DocPage page) {
        int i = pages.indexOf(page);
        return i >= 0 && i < pages.size() - 1 ? Optional.of(pages.get(i + 1)) : Optional.empty();
    }

    /** What fits all words best comes first. */
    public List<Search.Hit> search(String words) {
        return search.find(words);
    }
}
