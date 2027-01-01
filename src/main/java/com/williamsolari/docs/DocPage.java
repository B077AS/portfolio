package com.williamsolari.docs;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * One page of a documentation, ready to be shown.
 *
 * @param slug     the name of its file without {@code .md}, and the end of its address
 * @param position where it stands among all pages. A group stands where its first page does
 * @param updated  the day of the last change, if the page says it
 * @param html     the text
 * @param sections the parts of the text, each under its heading. The first has none
 * @param base     the address in front of the slug, such as {@code /docs/}
 */
public record DocPage(String slug, String title, String group, String description, int position, Optional<LocalDate> updated, String html, List<Section> sections, String base) {
    /**
     * @param level 2 for a heading, 3 for one below it, 0 for the text before the first
     * @param text  without any markup, for the search
     */
    public record Section(int level, String id, String title, String text) {
    }

    public String path() {
        return base + slug;
    }

    /** What "On this page" lists. */
    public List<Section> headings() {
        return sections.stream().filter(s -> s.level() == 2).toList();
    }
}
