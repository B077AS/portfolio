package com.williamsolari.jolt.service;

import com.williamsolari.jolt.model.Doc;
import io.github.b077as.summer.core.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/** The documentation of Jolt, in reading order. The texts are HTML files of this application, with {@code {{version}}} for the released version. */
@Component
public class JoltDocs {

    private static final LocalDate UPDATED = LocalDate.of(2026, 12, 8);

    private final List<Doc> docs = List.of(
            page("getting-started", "Getting started", "Start",
                    "Add Jolt to a Maven or Gradle project and open your first native window with a web page, in plain Java."),
            page("concepts", "How Jolt works", "Start",
                    "The few ideas behind every Jolt app in plain terms: application, window, the UI thread, and the ways to show a page and talk to it."),
            page("messaging", "Messaging between Java and the page", "Start",
                    "Send messages both ways between Java and the page, step by step from one string to calling Java functions like async functions."),
            page("rpc", "Calling Java from the page (RPC)", "Start",
                    "Call Java functions with jolt.call and get promises back: JSON, errors, progress, cancellation, streaming results, interceptors and TypeScript types."),
            page("frontend", "Building the frontend", "Start",
                    "Put your page in HTML, CSS and JS files and show it: from a folder or a dev server with hot reload while you work, from the jar for release."),
            page("tutorial", "Tutorial: a notes app", "Start",
                    "Build a small notes app step by step: a Java data class, a page of separate files and the bridge between them."),
            page("router", "Serving files and requests", "Serving",
                    "Let the page talk to Java like a website talks to a server: fetch, forms and htmx answered by a handler or the Router, with no socket."),
            page("channels", "Binary channels", "Serving",
                    "Open named two-way channels to move video frames, images and files between Java and the page without base64 or JSON."),
            page("spring-boot", "Spring Boot", "Serving",
                    "Run a Spring Boot 4 application in a Jolt window: your beans answer the page over RPC or through a guarded local server, with no extra setup."),
            page("dialogs", "File dialogs", "Desktop",
                    "Open the native open, save and folder dialogs from Java or from the page, without the page ever seeing a file path."),
            page("downloads", "Downloads", "Desktop",
                    "Decide what happens when a page saves a file: refuse it, save it to a folder or ask the user where, all from Java."),
            page("notifications", "System notifications", "Desktop",
                    "Show native toast notifications with click actions, buttons and reply fields on Windows and Linux."),
            page("clipboard", "Clipboard", "Desktop",
                    "Copy and paste from Java: text first, then HTML, images and files, secrets that vanish after 30 seconds, and change events."),
            page("file-drag-drop", "Dragging files in and out", "Desktop",
                    "Receive files dropped onto a window as real paths, with several drop areas, and let users drag files out to the desktop."),
            page("popout-windows", "Pop-out windows", "Desktop",
                    "Let a page ask for another window while your Java code decides, with keys to avoid duplicates and broadcasts between windows."),
            page("window-options", "Window look and placement", "Desktop",
                    "Set size, icon, theme and start position of a window, then draw your own title bar, go full screen and get Windows 11 snap layouts."),
            page("menus", "Menus, hotkeys and PDF", "Desktop",
                    "Add a native menu bar with shortcuts, your own right-click menu, a global hotkey and print the page to a PDF, all from Java."),
            page("tray", "Tray icon, close to tray and autostart", "Desktop",
                    "Add a tray icon and menu, hide the window on close, start with the computer and allow only one copy per user."),
            page("lifecycle", "Loading, closing and crashes", "Desktop",
                    "Know when a page fails to load or crashes, ask before closing a window, and save work when the computer shuts down."),
            page("taskbar", "Taskbar progress, buttons and jump list", "Desktop",
                    "Show progress on the taskbar icon, add buttons under its Windows preview and offer actions on the icon's right-click menu."),
            page("url-schemes", "Custom links (myapp://)", "Desktop",
                    "Let links like myapp://invite/ABC open your app, read them at start-up and in a running copy, and treat them as untrusted input."),
            page("security", "Security", "Reference",
                    "How the SecurityPolicy keeps untrusted pages away from your Java code: navigation lock, message check, Content-Security-Policy, permissions and more."),
            page("credentials", "Saving passwords and tokens", "Reference",
                    "Store secrets in the Windows Credential Manager or the Linux Secret Service with the optional jolt-credentials module."),
            page("javafx", "A web page inside JavaFX", "Reference",
                    "Show a web page as an ordinary JavaFX node with the optional jolt-javafx module, with JavaFX menus and modals over it."),
            page("packaging", "Packaging your app", "Reference",
                    "Turn your jars into a double-clickable app that bundles its own Java runtime with jpackage, about 32 MB in size, and keep installs up to date with jpack."),
            page("api-overview", "API at a glance", "Reference",
                    "A quick lookup of the main Jolt types and calls for Java and for the page, with links to the page that explains each."),
            page("troubleshooting", "Troubleshooting", "Reference",
                    "Common symptoms when running Jolt apps, such as a blank window or a missing web view, and what fixes them."));

    private final JoltSite site;
    private final List<Group> groups;
    private final Map<String, String> texts = new HashMap<>();

    /** The pages under one heading of the sidebar. */
    public record Group(String name, List<Doc> docs) {
    }

    public JoltDocs(JoltSite site) throws IOException {
        this.site = site;
        Map<String, List<Doc>> byName = new LinkedHashMap<>();
        for (Doc d : docs) {
            byName.computeIfAbsent(d.group(), g -> new ArrayList<>()).add(d);
            texts.put(d.slug(), read(d));
        }
        groups = byName.entrySet().stream().map(g -> new Group(g.getKey(), List.copyOf(g.getValue()))).toList();
    }

    private static String read(Doc d) throws IOException {
        try (var file = JoltDocs.class.getResourceAsStream("/jolt/docs/" + d.slug() + ".html")) {
            if (file == null) throw new IllegalStateException("there is no text for " + d.path());
            return new String(file.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    public List<Doc> all() {
        return docs;
    }

    public List<Group> groups() {
        return groups;
    }

    public Optional<Doc> find(String slug) {
        return docs.stream().filter(d -> d.slug().equals(slug)).findFirst();
    }

    public List<Doc> some(String... slugs) {
        return Stream.of(slugs).map(s -> find(s).orElseThrow()).toList();
    }

    /** The text as HTML. */
    public String text(Doc d) {
        return texts.get(d.slug()).replace("{{version}}", site.version().orElse("latest"));
    }

    public Optional<Doc> previous(Doc d) {
        int i = docs.indexOf(d);
        return i > 0 ? Optional.of(docs.get(i - 1)) : Optional.empty();
    }

    public Optional<Doc> next(Doc d) {
        int i = docs.indexOf(d);
        return i >= 0 && i < docs.size() - 1 ? Optional.of(docs.get(i + 1)) : Optional.empty();
    }

    private static Doc page(String slug, String title, String group, String description) {
        return new Doc(slug, title, group, description, UPDATED);
    }
}
