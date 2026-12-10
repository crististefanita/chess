package ro.atf.chess.governance.documentation.diagram;

import atf.testkit.AtfComponentTest;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** Consumer-local negatives inspired by the J1 and Whist documentation contracts. */
@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class DiagramLegendContractTest {
    @Test void acceptsBothLanguagesAndWrappedResponsibilityBullets(Checks check) {
        for (String summary : List.of("Legend: scope", "Legendă — responsabilități")) {
            check.same("A collapsed localized legend explains ownership and limits", List.of(), inspect(summary,
                    "- The session owns the decision.", "  The adapter presents its result.", "  `View` renders the state.",
                    "  [Adapter](adapter.md) identifies the implementation.", "",
                    "- Structural acceptance does not prove rendered pixels."));
        }
    }

    @Test void rejectsProseTablesAndCodeAtTheirActualSourceLine(Checks check) {
        for (String body : List.of("A paragraph.", "| Owner | Scope |", "1. A procedure.",
                "* An alternate marker.", "```text", "<p>A paragraph.</p>", "  Detached prose.")) {
            check.same("Non-schematic content names its actual line: " + body, true,
                    inspect("Legend: scope", body).contains("9 legend explanation needs '- ' bullets"));
        }
    }

    @Test void rejectsEmptyOrStructurallyIncompleteLegends(Checks check) {
        check.same("An empty legend cannot explain a diagram", true,
                inspect("Legend: scope").contains("7 legend needs explanatory bullets"));
        for (String tail : List.of("<details>\n<summary><strong>Legend: scope</strong></summary>\n- Owner.",
                "<details>\n<summary><strong>Legend: scope</strong></summary>\n- Owner.\n## Next",
                "<details>\n<summary><strong>Legend: scope</strong></summary>\n<details>\n</details>\n</details>")) {
            check.same("A broken or nested legend is rejected", true,
                    MarkdownVisualContract.inspect((diagram() + tail).lines().toList()).stream()
                            .anyMatch(x -> x.contains("legend must close without nested sections")));
        }
    }

    @Test void rejectsExpandedMisidentifiedAndUnterminatedSummaries(Checks check) {
        for (String tail : List.of("<details open>\n<summary><strong>Legend: scope</strong></summary>\n- Owner.\n</details>",
                "<details>\n<summary><strong>Context</strong></summary>\n- Legend in body.\n</details>",
                "<details>\n<summary>Legend: scope</summary>\n- Owner.\n</details>",
                "<details>\n<summary><strong>Legend: scope</b></summary>\n- Owner.\n</details>",
                "<details>\n<summary><strong>Legend: scope\n- Owner.\n</details>")) {
            check.same("Only a closed, explicit collapsed legend identifies the diagram explanation", true,
                    MarkdownVisualContract.inspect((diagram() + tail).lines().toList()).stream()
                            .anyMatch(x -> x.contains("diagram needs an adjacent collapsed legend")));
        }
    }

    @Test void aBulletCannotAuthorizeDetachedProseOrATable(Checks check) {
        for (String body : List.of("Paragraph after a blank.", "  | Concealed | table |")) {
            check.same("A valid bullet does not authorize unrelated following content", true,
                    inspect("Legend: scope", "- Owner.", "", body).stream()
                            .anyMatch(x -> x.contains("legend explanation needs '- ' bullets")));
        }
        for (String block : List.of("  ```text", "  ~~~text", "  | Heading |", "  <p>Body</p>", "  # Heading")) {
            check.same("A wrapped bullet cannot absorb a structural block: " + block, true,
                    !inspect("Legend: scope", "- Owner.", block).isEmpty());
        }
        check.same("A blank line detaches even an inline code span", true,
                !inspect("Legend: scope", "- Owner.", "", "  `View` is detached.").isEmpty());
    }

    @Test void literalExamplesDoNotBecomeRealDiagrams(Checks check) {
        for (String fence : List.of("````markdown", "~~~~markdown")) {
            check.same("A fenced diagram example is not an authored diagram", List.of(),
                    MarkdownVisualContract.inspect((fence + "\n" + diagram()
                            + fence.substring(0, 4) + "\n").lines().toList()));
        }
    }

    @Test void tildeDiagramsNeedTheirOwnMatchingFenceAndLegend(Checks check) {
        String valid = diagram().replace("```", "~~~~")
                + "<details>\n<summary><strong>Legend: scope</strong></summary>\n- The session owns the decision.\n</details>\n";
        check.same("Tilde diagrams retain the same schematic legend contract", List.of(),
                MarkdownVisualContract.inspect(valid.lines().toList()));
        check.same("A shorter fence cannot close the diagram", true,
                MarkdownVisualContract.inspect(List.of("~~~~mermaid", "flowchart LR", "A -->|owns| B", "~~~"))
                        .contains("1 fence must close"));
    }

    @Test void checksEveryDiagramWithoutMutatingItsInput(Checks check) {
        var lines = new ArrayList<>((diagram() + "<details>\n<summary><strong>Legend: scope</strong></summary>\n"
                + "- Owner.\n</details>\n" + diagram()).lines().toList());
        var original = List.copyOf(lines);
        check.same("The second diagram still requires its own explanation", 1,
                MarkdownVisualContract.inspect(lines).size());
        check.same("Inspection does not rewrite the guide", original, lines);
    }

    private static List<String> inspect(String summary, String... body) {
        return MarkdownVisualContract.inspect((diagram() + "<details>\n<summary><strong>" + summary
                + "</strong></summary>\n\n" + String.join("\n", body) + "\n</details>\n").lines().toList());
    }

    private static String diagram() {
        return "```mermaid\nflowchart LR\n    A -->|owns| B\n```\n\n";
    }
}
