package com.williamsolari.docs;

import java.util.regex.Pattern;

/** Code as HTML with colours: comments, strings, annotations and keywords. */
public final class Highlight {
    private static final Pattern JAVA = Pattern.compile("""
            (?<cm>//[^\\n]*|<!--.*?-->|/\\*.*?\\*/)|(?<st>"(?:[^"\\\\\\n]|\\\\.)*")|(?<an>@\\w+)|\
            (?<kw>\\b(?:abstract|boolean|break|case|catch|class|continue|default|do|double|else|enum|extends|final|finally|for|if|implements|\
            import|instanceof|int|interface|long|new|package|private|protected|public|record|return|static|switch|this|throw|throws|try|var|void|while)\\b)""",
            Pattern.DOTALL);
    private static final Pattern MARKUP = Pattern.compile(
            "(?<cm><!--.*?-->)|(?<st>\"[^\"\\n]*\")|(?<an>\\{[^}\\n]*})|(?<kw></?[\\w-]+|/?>)", Pattern.DOTALL);
    private static final Pattern PROPERTIES = Pattern.compile("(?m)(?<cm>^\\s*#[^\\n]*)|(?<an>^[\\w.-]+(?=\\s*=))|(?<st>(?!))|(?<kw>(?!))");
    private static final Pattern SQL = Pattern.compile("""
            (?i)(?<cm>--[^\\n]*)|(?<st>'[^'\\n]*')|(?<an>:\\w+)|\
            (?<kw>\\b(?:add|alter|and|as|asc|by|create|delete|desc|from|group|having|in|index|insert|into|is|join|left|like|limit|not|null|on|or|order|\
            primary|key|references|select|set|table|unique|update|values|where)\\b)""");
    private static final Pattern SHELL = Pattern.compile("(?m)(?<cm>(?:^|(?<=\\s))#[^\\n]*)|(?<st>\"[^\"\\n]*\")|(?<an>(?!))|(?<kw>(?!))");
    private static final String[] KINDS = {"cm", "st", "an", "kw"};

    private Highlight() {
    }

    /** Java, or anything close to it. */
    public static String html(String code) {
        return html(code, JAVA);
    }

    /** @param language as after the three backticks of a Markdown file. An unknown one gets no colours */
    public static String html(String code, String language) {
        return switch (language) {
            case "java", "js", "ts", "json" -> html(code, JAVA);
            case "html", "xml" -> html(code, MARKUP);
            case "properties" -> html(code, PROPERTIES);
            case "sql" -> html(code, SQL);
            case "sh", "shell" -> html(code, SHELL);
            default -> escape(code);
        };
    }

    private static String html(String code, Pattern parts) {
        StringBuilder out = new StringBuilder(code.length() * 2);
        var part = parts.matcher(code);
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

    /** Plain text as HTML. */
    public static String escape(String text) {
        StringBuilder out = new StringBuilder(text.length() + 16);
        escape(text, out);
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
