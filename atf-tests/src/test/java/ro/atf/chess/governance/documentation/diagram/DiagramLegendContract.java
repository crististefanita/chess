package ro.atf.chess.governance.documentation.diagram;

import atf.governance.documentation.diagram.LegendBodyRules;
import atf.governance.markdown.MarkdownSource;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Chess's strict localized legend grammar uses shared disclosure and physical body facts. */
final class DiagramLegendContract {
    private static final Pattern SUMMARY = Pattern.compile("<summary><strong>(?:Legendă|Legend)(?=[\\s·—:<])[^<]*</strong></summary>");
    private static final LegendBodyRules.Profile BODY = new LegendBodyRules.Profile(false, false, true, false);

    // The local grammar treats headings, HTML, tables and fences as blocks at any indentation.
    // Inline code at the beginning of an attached continuation remains part of its bullet.
    private static final Pattern BLOCK = Pattern.compile("^(?:[<#|>]|`{3}|~{3}).*");

    private DiagramLegendContract() { }

    static void inspect(List<String> lines, int diagramEnd, List<String> failures) {
        inspect(MarkdownSource.parse(String.join("\n", lines)), lines, diagramEnd, failures);
    }

    static void inspect(MarkdownSource source, List<String> lines, int diagramEnd, List<String> failures) {
        int opening = nextContent(lines, diagramEnd + 1);
        int summary = nextContent(lines, opening + 1);
        if (opening >= lines.size() || !lines.get(opening).strip().equals("<details>")
                || summary >= lines.size() || !SUMMARY.matcher(lines.get(summary).strip()).matches()) {
            failures.add((diagramEnd + 1) + " diagram needs an adjacent collapsed legend");
            return;
        }
        var disclosure = source.disclosures().stream().filter(item -> item.start() == opening + 1).findFirst().orElse(null);
        boolean closed = disclosure != null && disclosure.closed()
                && lines.get(disclosure.end() - 1).strip().equals("</details>");
        int end = closed ? disclosure.end() - 1 : lines.size();
        var reader = new MarkdownSource.Reader();
        String body = lines.subList(summary + 1, end).stream().map(reader::visible)
                .map(line -> BLOCK.matcher(line.stripLeading()).matches() ? line.stripLeading() : line)
                .collect(Collectors.joining("\n"));
        var analysis = LegendBodyRules.analyze(body, BODY, Set.of("-"));
        for (int relative : analysis.findings().stream().map(LegendBodyRules.BodyFinding::line).distinct().toList()) {
            int index = summary + relative;
            String content = lines.get(index).strip();
            if (content.equals("</details>")) continue;
            if (content.startsWith("<details") || content.startsWith("<summary") || content.startsWith("#")) {
                failures.add((index + 1) + " legend must close without nested sections");
                return;
            }
            failures.add((index + 1) + " legend explanation needs '- ' bullets");
        }
        if (!closed || disclosure.open() || disclosure.nested()) {
            failures.add((opening + 1) + " legend must close without nested sections");
            return;
        }
        if (analysis.projection().items().isEmpty()) failures.add((summary + 1) + " legend needs explanatory bullets");
    }

    private static int nextContent(List<String> lines, int start) {
        return IntStream.range(Math.min(start, lines.size()), lines.size()).filter(index -> !lines.get(index).isBlank())
                .findFirst().orElse(lines.size());
    }
}
