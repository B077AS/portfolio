package com.williamsolari.summer.project;

import lombok.Getter;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * What somebody chose for a new project. It comes from the address of a request, so nothing here is trusted: names become folders in a
 * zip, and text in XML, YAML and Java. {@link #getProblems} says what is wrong, and only a project without any is made.
 */
@Getter
public final class NewProject {
    private static final Pattern PACKAGE = Pattern.compile("[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)*");
    private static final Pattern ARTIFACT = Pattern.compile("[a-z][a-z0-9]*(-[a-z0-9]+)*");
    private static final Pattern TITLE = Pattern.compile("[\\p{L}\\p{N}][\\p{L}\\p{N} ._'-]*");
    private static final Set<String> NOT_IN_A_PACKAGE = Set.of(
            // words of Java
            "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class", "const", "continue", "default", "do", "double",
            "else", "enum", "extends", "false", "final", "finally", "float", "for", "goto", "if", "implements", "import", "instanceof", "int",
            "interface", "long", "native", "new", "null", "package", "private", "protected", "public", "return", "short", "static", "strictfp",
            "super", "switch", "synchronized", "this", "throw", "throws", "transient", "true", "try", "void", "volatile", "while",
            // no folder on Windows can be called that
            "con", "prn", "aux", "nul", "com1", "com2", "com3", "com4", "com5", "com6", "com7", "com8", "com9",
            "lpt1", "lpt2", "lpt3", "lpt4", "lpt5", "lpt6", "lpt7", "lpt8", "lpt9");

    private final String group;
    private final String artifact;
    private final String title;
    /** What was typed. Empty: {@link #packageName} makes one. */
    private final String ownPackage;
    private final String port;
    private final Set<Part> parts = EnumSet.noneOf(Part.class);
    /** {@link Part#DATA} is there when this is not {@link DatabaseKind#NONE}. */
    private final DatabaseKind database;
    /** By field. */
    private final Map<String, String> problems = new LinkedHashMap<>();

    public NewProject(String group, String artifact, String title, String ownPackage, String port, Collection<String> parts, String database) {
        this.group = group.strip();
        this.artifact = artifact.strip();
        this.title = title.strip();
        this.ownPackage = ownPackage.strip();
        this.port = port.strip();
        for (Part part : Part.values()) {
            if (parts.contains(part.id())) this.parts.add(part);
        }
        DatabaseKind kind = this.parts.contains(Part.DATA) ? DatabaseKind.H2 : DatabaseKind.NONE;
        for (DatabaseKind k : DatabaseKind.values()) {
            if (k.id().equals(database)) kind = k;
        }
        this.database = kind;
        if (kind == DatabaseKind.NONE) this.parts.remove(Part.DATA);
        else this.parts.add(Part.DATA);
        check();
    }

    /** What the page begins with. */
    public static NewProject first() {
        return new NewProject("com.example", "my-app", "", "", "8080", List.of("pages", "data"), "h2");
    }

    private void check() {
        if (!isPackage(group)) {
            problems.put("group", "The group is written like a domain backwards: com.example");
        }
        if (artifact.length() > 50 || !ARTIFACT.matcher(artifact).matches() || NOT_IN_A_PACKAGE.contains(artifact)) {
            problems.put("artifact", "The name of the project has small letters, digits and single hyphens: my-app");
        }
        if (!title.isEmpty() && (title.length() > 60 || !TITLE.matcher(title).matches())) {
            problems.put("title", "The title has letters, digits, spaces and . _ ' -");
        }
        if (!ownPackage.isEmpty() && !isPackage(ownPackage)) {
            problems.put("package", "The package has small letters, digits and dots, and no words of Java: com.example.myapp");
        }
        else if (ownPackage.isEmpty() && problems.isEmpty() && !isPackage(packageName())) {
            problems.put("package", packageName() + " cannot be a package. Choose another one");
        }
        if (!port.matches("[1-9][0-9]{0,4}") || Integer.parseInt(port) > 65535) {
            problems.put("port", "The port is a number from 1 to 65535");
        }
    }

    private static boolean isPackage(String name) {
        if (name.length() > 100 || !PACKAGE.matcher(name).matches()) return false;
        for (String part : name.split("\\.")) {
            if (NOT_IN_A_PACKAGE.contains(part)) return false;
        }
        // Java does not load classes of these, and Summer's own would get mixed up with yours
        return !name.equals("java") && !name.startsWith("java.") && !(name + ".").startsWith("io.github.b077as.summer.");
    }

    /** Where this project can be downloaded. */
    public String zipPath() {
        return "/new/project.zip?" + choices();
    }

    /** Where one can look at its files. */
    public String filesPath() {
        return "/new/files?" + choices();
    }

    private String choices() {
        StringBuilder out = new StringBuilder("artifact=" + artifact + "&group=" + group + "&title=" + URLEncoder.encode(title, StandardCharsets.UTF_8)
                + "&packageName=" + ownPackage + "&port=" + port + "&database=" + database.id());
        for (Part part : parts) out.append("&with=").append(part.id());
        return out.toString();
    }

    public boolean has(Part part) {
        return parts.contains(part);
    }

    public String packageName() {
        return ownPackage.isEmpty() ? group + "." + artifact.replace("-", "") : ownPackage;
    }

    /** {@code my-app} is {@code My App}, unless there is a title. */
    public String shownTitle() {
        if (!title.isEmpty()) return title;
        StringBuilder out = new StringBuilder();
        for (String word : artifact.split("-")) out.append(out.isEmpty() ? "" : " ").append(capital(word));
        return out.toString();
    }

    /** {@code notes} is {@code NotesApp}, {@code my-app} is {@code MyApp}. Never only {@code App}: that is Summer's annotation. */
    public String className() {
        StringBuilder out = new StringBuilder();
        for (String word : artifact.split("-")) out.append(capital(word));
        if (out.toString().equals("App")) return "MyApp";
        return out.toString().endsWith("App") ? out.toString() : out + "App";
    }

    private static String capital(String word) {
        return word.isEmpty() ? "" : word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1);
    }
}
