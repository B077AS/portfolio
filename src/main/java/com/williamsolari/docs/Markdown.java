package com.williamsolari.docs;

import org.commonmark.ext.gfm.tables.TableBlock;
import org.commonmark.ext.gfm.tables.TableCell;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.AbstractVisitor;
import org.commonmark.node.BlockQuote;
import org.commonmark.node.Code;
import org.commonmark.node.CustomNode;
import org.commonmark.node.FencedCodeBlock;
import org.commonmark.node.HardLineBreak;
import org.commonmark.node.Heading;
import org.commonmark.node.HtmlInline;
import org.commonmark.node.Link;
import org.commonmark.node.Node;
import org.commonmark.node.Paragraph;
import org.commonmark.node.SoftLineBreak;
import org.commonmark.node.Text;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.NodeRenderer;
import org.commonmark.renderer.html.HtmlNodeRendererContext;
import org.commonmark.renderer.html.HtmlRenderer;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Reads one Markdown file of a documentation. It starts with {@code title}, {@code group}, {@code position} and
 * {@code description} between two lines of {@code ---}. The rest is what GitHub shows too: tables, {@code > [!NOTE]}, links to
 * other files, code whose first line may name its file, such as {@code ```java NotesController.java}, and
 * {@code <a id="name"></a>} on a line above a heading, for an address that stays when the heading changes.
 */
final class Markdown {
    private static final Parser PARSER = Parser.builder().extensions(List.of(TablesExtension.create())).build();
    private static final Pattern OTHER_PAGE = Pattern.compile("(?![a-z]+:)(?:[\\w./-]*/)?([\\w-]+)\\.md(#[\\w-]+)?");
    /** The only HTML that a page may have. */
    private static final Set<String> TAGS = Set.of("<kbd>", "</kbd>", "<br>");
    private static final Pattern ANCHOR = Pattern.compile("<a id=\"([\\w-]+)\">");
    private static final Map<String, String> ALERTS = Map.of("[!NOTE]", "Note", "[!TIP]", "Tip", "[!WARNING]", "Careful");

    private Markdown() {
    }

    static DocPage read(String slug, String file, Look look) {
        String text = file.replace("\r\n", "\n");
        int end = text.indexOf("\n---\n", 3);
        if (!text.startsWith("---\n") || end < 0) throw new IllegalArgumentException(slug + ".md does not start with its title between two lines of ---");
        Map<String, String> head = new HashMap<>();
        for (String line : text.substring(4, end).split("\n")) {
            int colon = line.indexOf(':');
            if (colon > 0) head.put(line.substring(0, colon).strip(), line.substring(colon + 1).strip());
        }
        Node document = PARSER.parse(text.substring(end + 5));
        Map<Heading, String> ids = new HashMap<>();
        List<DocPage.Section> sections = sections(document, ids);
        HtmlRenderer renderer = HtmlRenderer.builder().nodeRendererFactory(context -> new Blocks(context, ids, look))      // before the extension: the first one wins
                .extensions(List.of(TablesExtension.create())).escapeHtml(true).sanitizeUrls(true).build();
        return new DocPage(slug, needed(head, "title", slug), needed(head, "group", slug), needed(head, "description", slug),
                Integer.parseInt(needed(head, "position", slug)), Optional.ofNullable(head.get("updated")).map(LocalDate::parse), renderer.render(document), sections, look.base());
    }

    private static String needed(Map<String, String> head, String key, String slug) {
        String value = head.get(key);
        if (value == null || value.isEmpty()) throw new IllegalArgumentException(slug + ".md has no \"" + key + ":\"");
        return value;
    }

    private static List<DocPage.Section> sections(Node document, Map<Heading, String> ids) {
        List<DocPage.Section> out = new ArrayList<>();
        Map<String, Integer> used = new HashMap<>();
        int level = 0;
        String id = "", title = "";
        StringBuilder text = new StringBuilder();
        for (Node node = document.getFirstChild(), after; node != null; node = after) {
            after = node.getNext();
            if (after instanceof Heading heading && anchor(node) instanceof String chosen) {
                ids.put(heading, chosen);
                node.unlink();
            } else if (node instanceof Heading heading) {
                out.add(new DocPage.Section(level, id, title, text.toString().strip()));
                text.setLength(0);
                level = heading.getLevel();
                title = plain(heading).strip();
                id = ids.getOrDefault(heading, id(title));
                int before = used.merge(id, 1, Integer::sum) - 1;
                if (before > 0) id += "-" + before;
                ids.put(heading, id);
            } else {
                text.append(plain(node)).append(' ');
            }
        }
        out.add(new DocPage.Section(level, id, title, text.toString().strip()));
        return List.copyOf(out);
    }

    /** The name in {@code <a id="name"></a>}, or null if this is anything else. */
    private static String anchor(Node node) {
        if (!(node instanceof Paragraph && node.getFirstChild() instanceof HtmlInline start && start.getNext() instanceof HtmlInline end)) return null;
        var name = ANCHOR.matcher(start.getLiteral());
        return name.matches() && end.getLiteral().equals("</a>") && end.getNext() == null ? name.group(1) : null;
    }

    /** The same as on GitHub, so that a link works in both places. */
    static String id(String heading) {
        return heading.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N} _-]", "").replace(' ', '-');
    }

    private static String plain(Node node) {
        StringBuilder out = new StringBuilder();
        node.accept(new AbstractVisitor() {
            @Override
            public void visit(Text text) {
                out.append(text.getLiteral());
            }

            @Override
            public void visit(Code code) {
                out.append(code.getLiteral());
            }

            @Override
            public void visit(FencedCodeBlock code) {
                out.append(code.getLiteral()).append(' ');
            }

            @Override
            public void visit(SoftLineBreak line) {
                out.append(' ');
            }

            @Override
            public void visit(HardLineBreak line) {
                out.append(' ');
            }

            @Override
            public void visit(Paragraph paragraph) {
                visitChildren(paragraph);
                out.append(' ');
            }

            @Override
            public void visit(CustomNode node) {
                visitChildren(node);
                if (node instanceof TableCell) out.append(' ');
            }
        });
        return out.toString().replaceAll("\\s+", " ");
    }

    /** What differs from ordinary HTML of a Markdown file. */
    private static final class Blocks implements NodeRenderer {
        private final HtmlNodeRendererContext context;
        private final Map<Heading, String> ids;
        private final Look look;

        Blocks(HtmlNodeRendererContext context, Map<Heading, String> ids, Look look) {
            this.context = context;
            this.ids = ids;
            this.look = look;
        }

        @Override
        public Set<Class<? extends Node>> getNodeTypes() {
            return Set.of(FencedCodeBlock.class, Heading.class, BlockQuote.class, Link.class, TableBlock.class, HtmlInline.class);
        }

        @Override
        public void render(Node node) {
            var out = context.getWriter();
            switch (node) {
                case FencedCodeBlock code -> code(code);
                case Heading heading -> {
                    String id = ids.getOrDefault(heading, ""), tag = "h" + Math.max(2, heading.getLevel());
                    out.raw(look.heading(tag, id));
                    children(heading);
                    out.raw(look.headingEnd(tag));
                }
                case BlockQuote quote -> quote(quote);
                case Link link -> {
                    var page = OTHER_PAGE.matcher(link.getDestination());
                    String to = page.matches() ? look.base() + page.group(1) + (page.group(2) == null ? "" : page.group(2)) : link.getDestination();
                    if (!to.matches("(?:https?://|mailto:|/|#).*")) to = "";
                    out.raw("<a href=\"" + Highlight.escape(to) + "\"" + (to.matches("(?:https?:)?//.*") ? look.outside() : "") + ">");
                    children(link);
                    out.raw("</a>");
                }
                case TableBlock table -> {
                    out.raw(look.table());
                    children(table);
                    out.raw(look.tableEnd());
                }
                case HtmlInline html -> out.raw(TAGS.contains(html.getLiteral()) ? html.getLiteral() : Highlight.escape(html.getLiteral()));
                default -> throw new IllegalStateException(node.toString());
            }
        }

        private void code(FencedCodeBlock code) {
            String[] info = code.getInfo().strip().split("\\s+", 2);
            context.getWriter().raw(look.code(info[0], info.length > 1 ? info[1] : "", code.getLiteral().stripTrailing()));
        }

        private void quote(BlockQuote quote) {
            var out = context.getWriter();
            String title = quote.getFirstChild() instanceof Paragraph p && p.getFirstChild() instanceof Text first ? ALERTS.get(alert(first)) : null;
            if (title == null) {
                out.raw("<blockquote>");
                children(quote);
                out.raw("</blockquote>\n");
                return;
            }
            out.raw(look.note(title));
            children(quote);
            out.raw(look.noteEnd());
        }

        /** Takes {@code [!NOTE]} off the start of a quote. The parser makes several pieces of text of it. */
        private static String alert(Text first) {
            StringBuilder start = new StringBuilder();
            List<Node> pieces = new ArrayList<>();
            Node node = first;
            for (; node instanceof Text text; node = node.getNext()) {
                start.append(text.getLiteral());
                pieces.add(node);
            }
            if (!ALERTS.containsKey(start.toString())) return "";
            pieces.forEach(Node::unlink);
            if (node instanceof SoftLineBreak) node.unlink();
            return start.toString();
        }

        private void children(Node parent) {
            for (Node node = parent.getFirstChild(); node != null; node = node.getNext()) context.render(node);
        }
    }
}
