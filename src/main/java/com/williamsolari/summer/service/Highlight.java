package com.williamsolari.summer.service;

import java.util.regex.Pattern;

/** Java, or anything close to it, as HTML with colours: comments, strings, annotations and keywords. */
public final class Highlight {
    private static final Pattern PART = Pattern.compile("""
            (?<cm>//[^\\n]*|<!--.*?-->|/\\*.*?\\*/)|(?<st>"(?:[^"\\\\\\n]|\\\\.)*")|(?<an>@\\w+)|\
            (?<kw>\\b(?:abstract|boolean|break|case|catch|class|continue|default|do|double|else|enum|extends|final|finally|for|if|implements|\
            import|instanceof|int|interface|long|new|package|private|protected|public|record|return|static|switch|this|throw|throws|try|var|void|while)\\b)""",
            Pattern.DOTALL);
    private static final String[] KINDS = {"cm", "st", "an", "kw"};

    private Highlight() {
    }

    public static String html(String code) {
        StringBuilder out = new StringBuilder(code.length() * 2);
        var part = PART.matcher(code);
        int done = 0;
        while (part.find()) {
            escape(code.substring(done, part.start()), out);
            for (String kind : KINDS) {
                if (part.group(kind) == null) continue;
                out.append("<span class=\"").append(kind).append("\">");
                escape(part.group(), out);
                out.append("</span>");
            }
            done = part.end();
        }
        escape(code.substring(done), out);
        return out.toString();
    }

    private static void escape(String text, StringBuilder out) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '&' -> out.append("&amp;");
                case '<' -> out.append("&lt;");
                case '>' -> out.append("&gt;");
                case '"' -> out.append("&quot;");
                default -> out.append(c);
            }
        }
    }
}
