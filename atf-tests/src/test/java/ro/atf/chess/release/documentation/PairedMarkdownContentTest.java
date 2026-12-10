package ro.atf.chess.release.documentation;

import atf.testkit.AtfComponentTest;
import java.io.IOException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

import static org.junit.jupiter.api.Assertions.assertThrows;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class PairedMarkdownContentTest {
    private static final String PATH = "guide.md";
    private static final String EXAMPLE = """
            <!-- chess-pair: example -->
            ~~~powershell
            java -cp $releaseJar ReleaseRag --evidence $checkout
            ~~~

            """;
    private static final String EN = """
            <!-- chess-pair: translated -->
            Verify the exact plan before running `ReleaseRag` and keep its [receipt](./evidence.md).

            """;
    private static final String RO = """
            <!-- chess-pair: translated -->
            Verifică planul exact înainte de a rula `ReleaseRag`
            și păstrează [recepția](./evidence.md).

            """;

    @Test void localizedProseAndLiteralCommandsSurviveWrappingAndLineEndings(Checks check) throws IOException {
        verify(EXAMPLE + EN, (EXAMPLE + RO).replace("\n", "\r\n"));
        check.same("A translated paragraph retains the same executable command", 2,
                MarkdownOutline.read(PATH, EXAMPLE + RO).samples().size());
        var noMarkers = MarkdownOutline.read(PATH, """
                ~~~~markdown
                <!-- chess-pair: example -->
                ~~~bash
                exit 1
                ~~~
                ~~~~
                """);
        check.same("Marker text inside a literal example is inert", 0, noMarkers.samples().size());
        verify("# Historical guide\n\nArbitrary prose.\n", "# Ghid istoric\n\nArbitrary prose.\n");
    }

    @Test void rejectsIndependentExampleDriftWithBothSourceLines(Checks check) {
        rejects(check, EXAMPLE, EXAMPLE.replace("--evidence", "--verify"), "Shared executable example differs in guide.md at EN:3 / RO:3");
        rejects(check, EXAMPLE, EXAMPLE.replace("$checkout", "$candidate"), "Shared executable example differs");
        rejects(check, EXAMPLE, EXAMPLE.replace(PairedMarkdownContent.SHARED + "\n", ""), "Paired Markdown markers differ");
        rejects(check, EXAMPLE, EN, "Paired Markdown markers differ");
    }

    @Test void rejectsCopiedProseEvenWithMarkdownTokensEdits(Checks check) {
        String copied = EN.replace("Verify", "**VERIFY**").replace("before running", "before\nrunning")
                .replace("ReleaseRag", "ReleaseGate").replace("./evidence.md", "./preuves.md");
        rejects(check, EN, copied, "Translated paragraph repeats the same prose in guide.md at EN:2 / RO:2");
    }

    @Test void rejectsMarkersWithoutAnImmediateValidTarget(Checks check) {
        rejects(check, EXAMPLE, EXAMPLE.replace("~~~powershell", "~~~"), "empty or misplaced");
        rejects(check, EXAMPLE, EXAMPLE.replace("java -cp $releaseJar ReleaseRag --evidence $checkout\n", ""), "empty or misplaced");
        rejects(check, EXAMPLE, EXAMPLE.replace("java -cp $releaseJar ReleaseRag --evidence $checkout", "   "), "empty or misplaced");
        rejects(check, EN, PairedMarkdownContent.TRANSLATED + "\n\n# Section\n", "empty or misplaced");
        rejects(check, EN, PairedMarkdownContent.TRANSLATED + "\n`ReleaseRag` 123\n", "empty or misplaced");
        rejects(check, EN, PairedMarkdownContent.TRANSLATED + "\nOrdinary text\n## Section\n", "empty or misplaced");
    }

    private static void verify(String en, String ro) throws IOException {
        PairedMarkdownContent.verify(PATH, MarkdownOutline.read(PATH, en).samples(), MarkdownOutline.read(PATH, ro).samples());
    }

    private static void rejects(Checks check, String en, String ro, String diagnostic) {
        var failure = assertThrows(IOException.class, () -> verify(en, ro));
        check.evidence("Rejected Markdown pair", failure.getMessage());
        check.same(diagnostic, true, failure.getMessage().contains(diagnostic));
    }
}
