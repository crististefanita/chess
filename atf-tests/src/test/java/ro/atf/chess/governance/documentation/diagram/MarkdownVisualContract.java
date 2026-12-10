package ro.atf.chess.governance.documentation.diagram;

import atf.governance.documentation.DocumentationGovernanceSupport.Violation;
import atf.governance.documentation.links.DocumentationLinkTargets;
import atf.governance.documentation.links.DocumentationLocalLinks;
import atf.governance.documentation.links.MarkdownLinkSyntax;
import atf.governance.documentation.profiled.DiagramSupportRules;
import atf.governance.markdown.MarkdownChecks;
import atf.governance.markdown.MarkdownSource;
import atf.governance.markdown.MermaidGraph;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Chess's presentation policy uses the shared Markdown and Mermaid projections. */
public final class MarkdownVisualContract {
    private static final Pattern PRESENTATION = Pattern.compile("(?i)<(?:font|h[1-6]|span|div)\\b|\\bstyle\\s*=");
    private static final Pattern REFERENCES = Pattern.compile(
            "<summary><strong>(?:References|Referințe)(?=[\\s·—:<])[^<]*</strong></summary>");
    private static final Set<String> DIAGRAMS = Set.of("flowchart", "sequenceDiagram", "stateDiagram-v2", "classDiagram");
    private static final DiagramSupportRules.FlowProfile FLOW = new DiagramSupportRules.FlowProfile(
            Set.of("flowchart"), Set.of("LR"), 0, 0, 0, true);

    private record Diagnostic(int position, String message) { }

    private record Guide(Path root, Path document) {
        int nodeLimit() {
            return document.equals(root.resolve("README.md")) ? 18 : 24;
        }
    }

    private MarkdownVisualContract() { }

    public static List<String> inspect(List<String> lines) {
        return inspect(lines, null);
    }

    public static List<String> inspect(Path root, Path document, List<String> lines) {
        return inspect(lines, new Guide(root.toAbsolutePath().normalize(), document.toAbsolutePath().normalize()));
    }

    private static List<String> inspect(List<String> lines, Guide guide) {
        var source = MarkdownSource.parse(String.join("\n", lines));
        var failures = new ArrayList<Diagnostic>();
        for (var check : MarkdownChecks.typedFences(source)) {
            String message = check.code().equals("DOC-FENCE-LANGUAGE") ? " fence needs a language" : " fence must close";
            add(failures, check.line(), message);
        }
        for (var check : MarkdownChecks.presentation(source, PRESENTATION)) {
            add(failures, check.line(), " use Markdown for presentation");
        }
        for (var block : source.blocks()) {
            if (!block.language().equals("mermaid") || !block.closed()) continue;
            var statements = MermaidGraph.statements(block.body());
            // The shared graph projection represents each bidirectional flow link once.
            var graph = MermaidGraph.parse(block.body().replace("<-->", "-->"));
            if (statements.size() < 2) {
                add(failures, block.start(), " diagram needs executable content");
            }
            if (!DIAGRAMS.contains(graph.type())) {
                add(failures, block.start(), " diagram needs a supported type");
            }
            if (graph.type().equals("flowchart")) {
                flow(block, graph, statements, guide == null ? 24 : guide.nodeLimit(), failures);
            }
            var legend = new ArrayList<String>();
            DiagramLegendContract.inspect(source, lines, block.end() - 1, legend);
            legend.forEach(message -> failures.add(new Diagnostic(block.end(), message)));
            if (guide != null && legend.isEmpty()) {
                references(source, block.end(), lines, guide, failures);
            }
        }
        return failures.stream().sorted(Comparator.comparingInt(Diagnostic::position)).map(Diagnostic::message).toList();
    }

    private static void flow(MarkdownSource.Block block, MermaidGraph graph, List<MermaidGraph.Statement> statements,
                             int nodeLimit, List<Diagnostic> failures) {
        var checks = DiagramSupportRules.flow(graph, block.start(), FLOW);
        if (!statements.getFirst().text().equals("flowchart LR")
                || checks.stream().anyMatch(check -> check.code().equals("DOC-DIRECTION"))) {
            add(failures, block.start(), " flowchart must use LR");
        }
        if (checks.stream().anyMatch(check -> check.code().equals("DOC-DIAGRAM-EDGE"))) {
            add(failures, block.start(), " diagram edge needs a label");
        }
        for (var edge : graph.edges()) {
            int length = characters(edge.label());
            if (!edge.label().isBlank() && (length < 2 || length > 16 || hasLineBreak(edge.label()))) {
                add(failures, block.start(), " DOC-DIAGRAM-EDGE " + edge.from() + " → " + edge.to()
                        + ": use a single-line relationship label of 2–16 characters");
            }
        }
        var labels = MermaidGraph.quotedNodeLabels(block.body());
        if (graph.shapes().size() != labels.size()) {
            add(failures, block.start(), " DOC-DIAGRAM-LABEL: quote each explicit node label in [] or {}");
        }
        for (var label : labels) {
            if (label.label().isBlank() || characters(label.label()) > nodeLimit || hasLineBreak(label.label())) {
                add(failures, block.start() + label.line(), nodeDiagnostic(label.id(), nodeLimit));
            }
        }
        var explicit = labels.stream().map(MermaidGraph.NodeLabel::id).collect(java.util.stream.Collectors.toSet());
        graph.nodes().stream().filter(node -> !explicit.contains(node) && characters(node) > nodeLimit).sorted()
                .forEach(node -> add(failures, block.start(), nodeDiagnostic(node, nodeLimit)));
    }

    private static void references(MarkdownSource source, int diagramEnd, List<String> lines, Guide guide,
                                   List<Diagnostic> failures) {
        var legend = source.disclosures().stream().filter(section -> section.start() > diagramEnd).findFirst().orElseThrow();
        int opening = legend.end();
        while (opening < lines.size() && lines.get(opening).isBlank()) opening++;
        int start = opening + 1;
        var section = source.disclosures().stream().filter(item -> item.start() == start && item.closed()
                && !item.open() && !item.nested()).findFirst();
        if (section.isEmpty() || opening + 1 >= lines.size()
                || !lines.get(opening).strip().equals("<details>")
                || !REFERENCES.matcher(lines.get(opening + 1).strip()).matches()) {
            add(failures, start, " DOC-DIAGRAM-REFERENCES: follow the legend with a closed References disclosure");
            return;
        }

        // Definitions and examples cannot stand in for clickable references in this disclosure.
        var body = section.get().body().stream().map(line -> MarkdownLinkSyntax.DEFINITION.matcher(line).matches() ? "" : line).toList();
        var links = MarkdownLinkSyntax.extract(body, MarkdownLinkSyntax.Mode.REFERENCES, false, true).targets();
        if (links.isEmpty()) {
            add(failures, start, " DOC-DIAGRAM-REFERENCES: link an existing project source or owner guide");
        }
        for (var link : links) {
            if (!validReference(guide, link.destination())) {
                add(failures, start, " DOC-DIAGRAM-REFERENCES: invalid local source link " + link.destination());
            }
        }
    }

    private static boolean validReference(Guide guide, String destination) {
        try {
            var target = DocumentationLinkTargets.resolve(guide.root(), guide.document(), destination);
            if (target.isEmpty() || target.get().file().equals(guide.document()) || !Files.isRegularFile(target.get().file())) {
                return false;
            }
            var violations = new ArrayList<Violation>();
            DocumentationLocalLinks.validateTarget(guide.document(), guide.root(), 1, destination,
                    DocumentationLocalLinks.Profile.references(), violations);
            return violations.isEmpty();
        } catch (IllegalArgumentException invalid) {
            return false;
        }
    }

    private static String nodeDiagnostic(String node, int limit) {
        return " DOC-DIAGRAM-LABEL " + node + ": use a nonempty single-line node label of at most " + limit + " characters";
    }

    private static int characters(String value) {
        return value.codePointCount(0, value.length());
    }

    private static boolean hasLineBreak(String label) {
        return label.toLowerCase(Locale.ROOT).contains("<br");
    }

    private static void add(List<Diagnostic> failures, int line, String message) {
        failures.add(new Diagnostic(line, line + message));
    }
}
