package com.williamsolari.summer.project;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** The files of a project as the editor shows them: a tree, and the code of each file. */
@Getter
public class ProjectEditor {
    private static final Pattern VIEW = Pattern.compile("(@View</span>\\(<span class=\"st\">)(&quot;(\\w+)&quot;)");
    private static final String IMPORT = "<span class=\"kw\">import</span>";

    private final NewProject project;
    private final List<Row> tree = new ArrayList<>();
    private final List<Source> sources = new ArrayList<>();

    /** A line of the file tree. {@code path} is that of a folder and ends with a slash, or the id of a file. */
    public record Row(int depth, String folder, String path, String name, String icon, String kind, boolean open) {
        public boolean isFolder() {
            return icon.isEmpty();
        }
    }

    /** @param tab the place among the first tabs, or -1 */
    public record Source(String id, String path, int tab, List<Piece> pieces) {
    }

    /** Some lines of a file. Imports are folded. */
    public record Piece(boolean imports, String numbers, String code) {
        public String firstNumber() {
            return numbers.lines().findFirst().orElse("");
        }
    }

    /**
     * @param open   the names of the files with a tab at the beginning. The first one is shown
     * @param closed how the folders end that are closed at the beginning
     */
    protected ProjectEditor(ProjectMaker maker, NewProject project, List<String> open, List<String> closed) {
        this.project = project;
        Map<String, ProjectFile> files = maker.files(project).stream()
                .collect(Collectors.toMap(ProjectFile::path, Function.identity(), (a, b) -> a, TreeMap::new));
        addTree(files, closed, "", 0);

        Map<String, String> classes = files.keySet().stream().filter(path -> path.endsWith(".java"))
                .collect(Collectors.toMap(path -> name(path).replace(".java", ""), ProjectEditor::id));
        Pattern names = Pattern.compile("(?s)<span class=\"(?:cm|st)\">.*?</span>|<[^>]*>|\\b(" + String.join("|", classes.keySet()) + ")\\b");
        files.forEach((path, file) -> {
            String code = path.endsWith(".java") ? linked(file.code(), names, classes, id(path)) : file.code();
            sources.add(new Source(id(path), path, open.indexOf(name(path)), pieces(code)));
        });
    }

    /** @param project one without problems */
    public static ProjectEditor of(ProjectMaker maker, NewProject project) {
        String first = project.has(Part.EXAMPLES) ? "NotesController.java" : "HelloController.java";
        return new ProjectEditor(maker, project, List.of(first, "Modules.java", "README.md"), List.of());
    }

    /** Folders first. One that only has another folder in it shares its line, as in an IDE. */
    private void addTree(Map<String, ProjectFile> files, List<String> closed, String folder, int depth) {
        List<String> inside = files.keySet().stream().filter(path -> path.startsWith(folder)).toList();
        inside.stream().filter(path -> path.indexOf('/', folder.length()) > 0)
                .map(path -> path.substring(0, path.indexOf('/', folder.length()) + 1)).distinct().forEach(first -> {
                    String path = first;
                    for (String next = onlyFolder(files, path); next != null; next = onlyFolder(files, path)) path = next;
                    String name = path.substring(folder.length(), path.length() - 1).replace(project.packageName().replace('.', '/'), project.packageName());
                    tree.add(new Row(depth, folder, path, name, "", "", closed.stream().noneMatch(path::endsWith)));
                    addTree(files, closed, path, depth + 1);
                });
        inside.stream().filter(path -> path.indexOf('/', folder.length()) < 0)
                .forEach(path -> tree.add(new Row(depth, folder, id(path), name(path), icon(path), kind(files.get(path)), false)));
    }

    private static String onlyFolder(Map<String, ProjectFile> files, String folder) {
        List<String> next = files.keySet().stream().filter(path -> path.startsWith(folder))
                .map(path -> path.substring(0, path.indexOf('/', folder.length()) + 1)).distinct().toList();
        return next.size() == 1 && !next.getFirst().isEmpty() ? next.getFirst() : null;
    }

    private static String icon(String path) {
        return switch (path.substring(path.lastIndexOf('.') + 1)) {
            case "java" -> "language-java";
            case "html" -> "language-html5";
            case "css" -> "language-css3";
            case "xml" -> "xml";
            case "md" -> "language-markdown";
            case "gitignore" -> "git";
            default -> "cog";
        };
    }

    private static String kind(ProjectFile file) {
        if (!file.path().endsWith(".java")) return icon(file.path());
        if (file.path().startsWith("src/test/")) return "test";
        if (file.text().contains("\npublic record ")) return "record";
        return file.text().contains("\npublic interface ") ? "interface" : "class";
    }

    /** The names of the project's own classes lead to their files, and that of a view to its template. */
    private static String linked(String html, Pattern names, Map<String, String> classes, String self) {
        String out = names.matcher(html).replaceAll(found -> {
            String name = found.group(1), id = name == null ? self : classes.get(name);
            return Matcher.quoteReplacement(id.equals(self) ? found.group() : link(id, name));
        });
        return VIEW.matcher(out).replaceAll(found -> Matcher.quoteReplacement(
                found.group(1) + link(id("src/main/resources/templates/" + found.group(3) + ".html"), found.group(2))));
    }

    private static String link(String id, String html) {
        return "<a href=\"#" + id + "\">" + html + "</a>";
    }

    private static List<Piece> pieces(String html) {
        List<String> lines = html.lines().toList();
        int[] imports = IntStream.range(0, lines.size()).filter(i -> lines.get(i).startsWith(IMPORT)).toArray();
        if (imports.length < 2) return List.of(piece(false, lines, 0, lines.size()));
        int from = imports[0], to = imports[imports.length - 1] + 1;
        return List.of(piece(false, lines, 0, from), piece(true, lines, from, to), piece(false, lines, to, lines.size()));
    }

    private static Piece piece(boolean imports, List<String> lines, int from, int to) {
        return new Piece(imports, IntStream.rangeClosed(from + 1, to).mapToObj(String::valueOf).collect(Collectors.joining("\n")),
                String.join("\n", lines.subList(from, to)));
    }

    private static String name(String path) {
        return path.substring(path.lastIndexOf('/') + 1);
    }

    private static String id(String path) {
        return "file-" + path.replaceAll("\\W+", "-");
    }
}
