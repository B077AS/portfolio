package com.williamsolari.docs;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Finds the headings of a documentation that all the words fit, in the heading itself, in the name of its page or in the text below. */
public final class Search {
    private static final int MOST = 20, WORDS = 8, AROUND = 70;

    private final List<Entry> entries = new ArrayList<>();

    /** What can be found, with everything in lower case to compare. */
    private record Entry(String title, String page, String path, String text, String lowTitle, String lowPage, String lowText) {
    }

    /**
     * @param title the heading as HTML, with the words marked
     * @param text  a piece of the text as HTML, with the words marked
     * @param page  the title of the page it is on. Empty if it is the page itself
     */
    public record Hit(String path, String title, String text, String page) {
    }

    Search(List<DocPage> pages) {
        for (DocPage page : pages) {
            for (DocPage.Section section : page.sections()) {
                if (section.level() == 0) add(page.title(), "", page.path(), page.description() + " " + section.text());
                else add(section.title(), page.title(), page.path() + "#" + section.id(), section.text());
            }
        }
    }

    private void add(String title, String page, String path, String text) {
        entries.add(new Entry(title, page, path, text, low(title), low(page), low(text)));
    }

    List<Hit> find(String query) {
        List<String> words = Stream.of(low(query.length() > 100 ? query.substring(0, 100) : query).split("[\\s,;]+")).filter(w -> !w.isEmpty()).distinct().limit(WORDS).toList();
        if (words.isEmpty()) return List.of();
        record Scored(Entry entry, int score) {
        }
        Pattern mark = Pattern.compile(words.stream().sorted(Comparator.comparingInt(String::length).reversed()).map(Pattern::quote)
                .collect(Collectors.joining("|")), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        return entries.stream().map(e -> new Scored(e, score(e, words))).filter(s -> s.score() > 0)
                .sorted(Comparator.comparingInt(Scored::score).reversed()).limit(MOST)
                .map(s -> new Hit(s.entry().path(), marked(s.entry().title(), mark), marked(around(s.entry().text(), mark), mark), s.entry().page())).toList();
    }

    /** 0 if one of the words is nowhere. */
    private static int score(Entry e, List<String> words) {
        int score = e.lowTitle().equals(String.join(" ", words)) ? 200 : 0;
        for (String word : words) {
            int at = e.lowTitle().indexOf(word), here;
            if (at == 0) here = 60;
            else if (at > 0) here = Character.isLetterOrDigit(e.lowTitle().charAt(at - 1)) ? 20 : 45;
            else if (e.lowPage().contains(word)) here = 10;
            else if (e.lowText().contains(word)) here = 3;
            else return 0;
            score += here;
        }
        return score * 2 + (e.page().isEmpty() ? 1 : 0);
    }

    private static String around(String text, Pattern mark) {
        var m = mark.matcher(text);
        int at = m.find() ? m.start() : 0;
        int from = at <= AROUND ? 0 : text.indexOf(' ', at - AROUND) + 1;
        if (from > at) from = at;
        int to = Math.min(text.length(), from + 2 * AROUND);
        if (to < text.length()) {
            int space = text.lastIndexOf(' ', to);
            if (space > at) to = space;
        }
        return (from > 0 ? "… " : "") + text.substring(from, to) + (to < text.length() ? " …" : "");
    }

    private static String marked(String text, Pattern mark) {
        StringBuilder out = new StringBuilder();
        var m = mark.matcher(text);
        int done = 0;
        while (m.find()) {
            out.append(Highlight.escape(text.substring(done, m.start()))).append("<mark>").append(Highlight.escape(m.group())).append("</mark>");
            done = m.end();
        }
        return out.append(Highlight.escape(text.substring(done))).toString();
    }

    private static String low(String text) {
        return text.toLowerCase(Locale.ROOT);
    }
}
