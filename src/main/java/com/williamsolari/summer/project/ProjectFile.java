package com.williamsolari.summer.project;

import com.williamsolari.docs.Highlight;

/** A file of a new project. */
public record ProjectFile(String path, String text) {

    /** The text as HTML, in colours. */
    public String code() {
        String language = switch (path.substring(path.lastIndexOf('.') + 1)) {
            case "java" -> "java";
            case "xml", "html" -> "html";
            case "properties", "config" -> "properties";
            case "yaml", "gitignore", "Dockerfile" -> "sh";
            default -> "text";
        };
        return Highlight.html(text.stripTrailing(), language);
    }
}
