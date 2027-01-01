package com.williamsolari.jolt.service;

import com.williamsolari.docs.Highlight;
import com.williamsolari.docs.Look;

/** The docs on the Jolt site: {@code jolt.js} colors the code and adds the name of the file and the button to copy it. */
public final class JoltLook implements Look {
    private final String base;

    public JoltLook() {
        this("/docs/");
    }

    /** @param base where the pages of this documentation are, such as {@code /jpack/docs/} */
    public JoltLook(String base) {
        this.base = base;
    }

    @Override
    public String base() {
        return base;
    }

    @Override
    public String heading(String tag, String id) {
        return "<" + tag + " id=\"" + id + "\">";
    }

    @Override
    public String headingEnd(String tag) {
        return "</" + tag + ">\n";
    }

    @Override
    public String code(String language, String file, String code) {
        String name = file.isEmpty() ? "" : " data-file=\"" + Highlight.escape(file) + "\"";
        return "<div class=\"code\" data-lang=\"" + Highlight.escape(language.isEmpty() ? "text" : language) + "\"" + name + "><pre><code>"
                + Highlight.escape(code) + "</code></pre></div>\n";
    }

    @Override
    public String table() {
        return "<table>";
    }

    @Override
    public String tableEnd() {
        return "</table>\n";
    }

    @Override
    public String note(String title) {
        return "<div class=\"callout\">";
    }

    @Override
    public String noteEnd() {
        return "</div>\n";
    }
}
