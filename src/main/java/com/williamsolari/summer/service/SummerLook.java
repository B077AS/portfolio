package com.williamsolari.summer.service;

import com.williamsolari.docs.Highlight;
import com.williamsolari.docs.Look;

import java.util.Locale;
import java.util.Map;

/** The docs on the Summer site: the code has its colors already, and each heading is a link to itself. */
public final class SummerLook implements Look {
    private static final Map<String, String> LANGUAGES = Map.of("java", "Java", "properties", "application.properties", "sh", "Terminal",
            "html", "HTML", "xml", "XML", "js", "JavaScript", "json", "JSON", "sql", "SQL", "shell", "Terminal", "ts", "TypeScript");

    @Override
    public String heading(String tag, String id) {
        return "<" + tag + " id=\"" + id + "\"><a href=\"#" + id + "\">";
    }

    @Override
    public String headingEnd(String tag) {
        return "</a></" + tag + ">\n";
    }

    @Override
    public String code(String language, String file, String code) {
        String name = file.isEmpty() ? LANGUAGES.getOrDefault(language, "") : file;
        return "<figure class=\"snippet\"><figcaption><span>" + Highlight.escape(name)
                + "</span><button type=\"button\" class=\"copy\">Copy</button></figcaption><pre class=\"code" + (language.equals("sh") || language.equals("shell") ? " wrap" : "")
                + "\" tabindex=\"0\"><code>" + Highlight.html(code, language) + "</code></pre></figure>\n";
    }

    @Override
    public String outside() {
        return " target=\"_blank\" rel=\"noopener\"";
    }

    @Override
    public String table() {
        return "<div class=\"table\" tabindex=\"0\"><table>";
    }

    @Override
    public String tableEnd() {
        return "</table></div>\n";
    }

    @Override
    public String note(String title) {
        return "<aside class=\"alert " + title.toLowerCase(Locale.ROOT) + "\"><b>" + title + "</b>";
    }

    @Override
    public String noteEnd() {
        return "</aside>\n";
    }
}
