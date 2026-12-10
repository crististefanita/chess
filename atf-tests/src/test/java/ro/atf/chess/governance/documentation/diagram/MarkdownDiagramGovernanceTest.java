package ro.atf.chess.governance.documentation.diagram;

import atf.testkit.AtfComponentTest;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class MarkdownDiagramGovernanceTest {
    @TempDir Path temp;

    @Test void supportedDiagramsRetainTheirExplainedExecutableContent(Checks check) {
        for (var body : List.of(List.of("flowchart LR", "    A -->|validates| B"),
                List.of("sequenceDiagram", "    App->>Session: submit move"),
                List.of("stateDiagram-v2", "    Waiting --> Applied: current revision"),
                List.of("classDiagram", "    Session : +play(revision, move)"))) {
            check.same(body.getFirst() + " is an approved, explained diagram", List.of(), MarkdownVisualContract.inspect(diagram(body)));
        }
    }

    @Test void unknownAndMissingTypesCannotPassBecauseALegendExists(Checks check) {
        for (var body : List.of(List.of("notADiagram", "    A -->|validates| B"),
                List.of("sequenceDiagramTypo", "    App->>Session: submit move"),
                List.of("pie", "    \"Receipt\" : 1"), List.<String>of())) {
            var failures = MarkdownVisualContract.inspect(diagram(body));
            check.same("An unsupported or absent Mermaid kind is rejected: " + body, true,
                    failures.stream().anyMatch(message -> message.equals("1 diagram needs a supported type")));
        }
    }

    @Test void commentsAndInitializationDoNotReplaceDiagramContent(Checks check) {
        for (String type : List.of("flowchart LR", "sequenceDiagram", "stateDiagram-v2", "classDiagram")) {
            var body = List.of("%%{init: {\"theme\":\"neutral\"}}%%", type, "%% explanation without any node or relation");
            check.same(type + " needs content after its declaration", true,
                    MarkdownVisualContract.inspect(diagram(body)).contains("1 diagram needs executable content"));
        }
    }

    @Test void typeCheckingPreservesTheExistingEdgeAndLegendRequirements(Checks check) throws IOException {
        var unlabelled = diagram(List.of("flowchart LR", "    A --> B"));
        check.same("A supported type still needs semantic edge labels", true,
                MarkdownVisualContract.inspect(unlabelled).contains("1 diagram edge needs a label"));
        var withoutLegend = List.of("```mermaid", "sequenceDiagram", "    A->>B: validate", "```");
        check.same("A supported sequence still needs its adjacent legend", true,
                MarkdownVisualContract.inspect(withoutLegend).contains("4 diagram needs an adjacent collapsed legend"));
        checksLabelBudgets(check);
        checksLocalReferences(check);
    }


    private static void checksLabelBudgets(Checks check) {
        String base = "    A[\"Input\"] <-->|checks| B[\"Decision\"]";
        String longNode = base.replace("Decision", "A label longer than twenty-four");
        String unquoted = base.replace("[\"Decision\"]", "[Decision]");
        String wrapped = base.replace("Decision", "Decision<br/>detail");
        for (String invalid : List.of(longNode, unquoted, wrapped, base.replace("Decision", " "))) {
            check.same("A flow node needs an explicit compact label", true,
                    includes(MarkdownVisualContract.inspect(diagram(List.of("flowchart LR", invalid))), "DOC-DIAGRAM-LABEL"));
        }
        for (String invalid : List.of("x", "relationship exceeds budget", "checks<br/>scope")) {
            check.same("A relationship label has a bounded single-line width", true,
                    includes(MarkdownVisualContract.inspect(diagram(List.of("flowchart LR", base.replace("checks", invalid)))),
                            "DOC-DIAGRAM-EDGE"));
        }
        String exactNode = "ș".repeat(24);
        String exactEdge = "ț".repeat(16);
        check.same("The regular guide accepts its exact Unicode label limits", List.of(),
                MarkdownVisualContract.inspect(diagram(List.of("flowchart LR",
                        base.replace("Decision", exactNode).replace("checks", exactEdge)))));
        check.same("Exact label limits ignore comments and diagram accessibility descriptions", List.of(),
                MarkdownVisualContract.inspect(diagram(List.of("flowchart LR",
                        "    accDescr: the accessibility description gives the reader the full relationship",
                        base + " %% VeryLongComment[Ignored by the flow projection]"))));
    }

    private void checksLocalReferences(Checks check) throws IOException {
        Files.writeString(temp.resolve("owner.md"), "# Test owner\n\n## Contract\n");
        Files.createDirectory(temp.resolve("owners"));
        var rootReadme = temp.resolve("README.md");
        String diagram = "    A[\"Current review\"] -->|checks| B[\"Source owner\"]";
        String ownerLink = "- [Owner](owner.md#contract)";
        for (String summary : List.of("References — source", "Referințe — sursă")) {
            check.same("The closed localized disclosure resolves to its owner", List.of(),
                    MarkdownVisualContract.inspect(temp, rootReadme, contents(diagram, references(summary, ownerLink))));
        }
        String clean = references("References — source", ownerLink);
        String sequence = String.join("\n", diagram(List.of("sequenceDiagram", "    Reader->>Owner: verify")));
        check.same("Sequence diagrams use the same local references contract", List.of(),
                MarkdownVisualContract.inspect(temp, rootReadme, (sequence + "\n\n" + clean).lines().toList()));
        String tooLongForRoot = diagram.replace("Current review", "ș".repeat(19));
        check.same("The root README uses its own 18-character budget", true,
                includes(MarkdownVisualContract.inspect(temp, rootReadme, contents(tooLongForRoot, clean)), "DOC-DIAGRAM-LABEL"));
        check.same("Other guides accept the same 19-character name", List.of(),
                MarkdownVisualContract.inspect(temp, temp.resolve("guide.md"), contents(tooLongForRoot, clean)));
        for (String invalid : List.of("", clean.replace("<details>", "<details open>"), clean.replace("</details>", ""),
                "## Next topic\n\n" + clean, references("References — source", "`" + ownerLink + "`"),
                references("References — source", "```markdown\n" + ownerLink + "\n```"),
                references("References — source", "[owner]: owner.md"),
                clean.replace("owner.md#contract", "missing.md"), clean.replace("owner.md#contract", "owners/"),
                clean.replace("owner.md#contract", "https://example.invalid/owner.md"),
                clean.replace("owner.md#contract", "#elsewhere"), clean.replace("#contract", "#missing"))) {
            check.same("A malformed disclosure or link cannot supply source evidence", true,
                    includes(MarkdownVisualContract.inspect(temp, rootReadme, contents(diagram, invalid)),
                            "DOC-DIAGRAM-REFERENCES"));
        }
        String repeated = String.join("\n", contents(diagram, "")) + "\n\n" + String.join("\n", contents(diagram, clean));
        check.same("One diagram cannot borrow the next diagram's sources", 1L,
                MarkdownVisualContract.inspect(temp, rootReadme, repeated.lines().toList()).stream()
                        .filter(problem -> problem.contains("DOC-DIAGRAM-REFERENCES")).count());
    }

    private static List<String> contents(String graph, String reference) {
        return (String.join("\n", diagram(List.of("flowchart LR", graph))) + "\n\n" + reference).lines().toList();
    }

    private static String references(String summary, String body) {
        return "<details>\n<summary><strong>" + summary + "</strong></summary>\n\n" + body + "\n\n</details>";
    }

    private static boolean includes(List<String> problems, String code) {
        return problems.stream().anyMatch(problem -> problem.contains(code));
    }


    private static List<String> diagram(List<String> body) {
        var lines = new ArrayList<String>(); lines.add("```mermaid"); lines.addAll(body);
        lines.addAll(List.of("```", "", "<details>", "<summary><strong>Legend — ownership</strong></summary>", "", "- The session owns the decision.", "", "</details>"));
        return lines;
    }
}
