package ro.atf.chess.governance.documentation;

import atf.governance.documentation.profiled.DiagramSupportRules;
import atf.governance.markdown.MarkdownChecks;
import atf.governance.markdown.MarkdownSource;
import atf.governance.markdown.MermaidGraph;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Chess keeps approved diagram kinds and native hints; shared rules own source interpretation. */
public final class MarkdownVisualContract {
    private static final Pattern PRESENTATION = Pattern.compile("(?i)<(?:font|h[1-6]|span|div)\\b|\\bstyle\\s*=");
    private static final Set<String> DIAGRAMS = Set.of("flowchart", "sequenceDiagram", "stateDiagram-v2", "classDiagram");
    private static final DiagramSupportRules.FlowProfile FLOW = new DiagramSupportRules.FlowProfile(
            Set.of("flowchart"), Set.of("LR"), 0, 0, 0, true);
    private record Diagnostic(int position, String message) { }

    private MarkdownVisualContract() { }

    public static List<String> inspect(List<String> lines) {
        var source = MarkdownSource.parse(String.join("\n", lines));
        var failures = new ArrayList<Diagnostic>();
        for (var check : MarkdownChecks.typedFences(source)) {
            String message = check.code().equals("DOC-FENCE-LANGUAGE") ? " fence needs a language" : " fence must close";
            failures.add(new Diagnostic(check.line(), check.line() + message));
        }
        for (var check : MarkdownChecks.presentation(source, PRESENTATION))
            failures.add(new Diagnostic(check.line(), check.line() + " use Markdown for presentation"));
        for (var block : source.blocks()) {
            if (!block.language().equals("mermaid") || !block.closed()) continue;
            var statements = MermaidGraph.statements(block.body());
            var graph = MermaidGraph.parse(block.body());
            if (statements.size() < 2)
                failures.add(new Diagnostic(block.start(), block.start() + " diagram needs executable content"));
            if (!DIAGRAMS.contains(graph.type()))
                failures.add(new Diagnostic(block.start(), block.start() + " diagram needs a supported type"));
            if (graph.type().equals("flowchart")) {
                var checks = DiagramSupportRules.flow(graph, block.start(), FLOW);
                if (statements.isEmpty() || !statements.getFirst().text().equals("flowchart LR")
                        || checks.stream().anyMatch(check -> check.code().equals("DOC-DIRECTION")))
                    failures.add(new Diagnostic(block.start(), block.start() + " flowchart must use LR"));
                if (checks.stream().anyMatch(check -> check.code().equals("DOC-DIAGRAM-EDGE")))
                    failures.add(new Diagnostic(block.start(), block.start() + " diagram edge needs a label"));
            }
            var legend = new ArrayList<String>();
            DiagramLegendContract.inspect(source, lines, block.end() - 1, legend);
            legend.forEach(message -> failures.add(new Diagnostic(block.end(), message)));
        }
        return failures.stream().sorted(Comparator.comparingInt(Diagnostic::position)).map(Diagnostic::message).toList();
    }
}
