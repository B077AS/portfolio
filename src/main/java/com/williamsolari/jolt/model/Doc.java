package com.williamsolari.jolt.model;

import java.time.LocalDate;

/** One page of the Jolt documentation. Its text is {@code resources/jolt/docs/<slug>.html}. */
public record Doc(String slug, String title, String group, String description, LocalDate updated) {
    public String path() {
        return "/docs/" + slug;
    }
}
