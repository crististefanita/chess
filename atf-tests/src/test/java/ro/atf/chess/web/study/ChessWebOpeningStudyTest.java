package ro.atf.chess.web.study;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import ro.atf.chess.audit.node.NodeComponentRun;
import ro.atf.chess.audit.node.NodeTapReceipt;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class ChessWebOpeningStudyTest {
    @TempDir Path output;

    @Test void openingControllerPreservesLessonAndReplySemanticsWithoutABrowser(Checks check) throws IOException, InterruptedException {
        Path root = ProjectRoot.locate();
        String run = UUID.randomUUID().toString();
        var invocation = new NodeComponentRun.Invocation(List.of("web/tests/study/lessons/study-openings.test.mjs"),
                Map.of(), Duration.ofSeconds(30), System.getProperty("chess.web.node", "node"));
        String tap = NodeComponentRun.run(check, root, invocation, output.resolve("web-opening-study.tap"), run,
                "The opening controller checks complete", "The mocked transport and clock checks pass");
        var pattern = Pattern.compile("^ok [0-9]+ - (.+)$");
        var passed = tap.lines().map(pattern::matcher).filter(java.util.regex.Matcher::matches)
                .map(match -> match.group(1)).toList();
        check.same("Lesson, caption focus and board contracts have evidence", List.of(
                "A learner move schedules exactly one native book reply with its saved position",
                "History review and route changes cancel delayed replies without moving the visible board",
                "An invalid opening checkpoint returns to the catalog without replaying a move",
                "Only the taught move can be played by clicking a revealed destination directly",
                "Lesson controls follow native boundaries, pause, review and completion",
                "A decisive comparison reaches the exact verified branch and ply",
                "EN long caption opens in full and returns focus without duplicate announcements",
                "RO long caption opens in full and returns focus without duplicate announcements",
                "The board and leading evaluation meter share one row before and after enabling analysis",
                "EN score and first recommendation arrive together and the bulb only cycles the completed analysis",
                "RO score and first recommendation arrive together and the bulb only cycles the completed analysis",
                "Hiding and showing AI preserves the completed recommendation and does not search again",
                "A replaced frame and a closed lesson reject late analysis even after returning to the same position",
                "One in-flight analysis survives visibility toggles while lesson guidance retains its own cue",
                "An empty or failed analysis cannot keep a stale recommendation and a failed request can be retried",
                "EN reference score, white delta and source stay together while cycling cached continuations",
                "RO reference score, white delta and source stay together while cycling cached continuations",
                "EN replay separates the recorded White delta from a native Black estimate",
                "RO replay separates the recorded White delta from a native Black estimate",
                "EN cached replay exposes 1 selectable lines and preserves branch cursors",
                "EN cached replay exposes 2 selectable lines and preserves branch cursors",
                "EN cached replay exposes 3 selectable lines and preserves branch cursors",
                "RO cached replay exposes 1 selectable lines and preserves branch cursors",
                "RO cached replay exposes 2 selectable lines and preserves branch cursors",
                "RO cached replay exposes 3 selectable lines and preserves branch cursors",
                "EN replay mounts a named action only for a verified comparison jump",
                "RO replay mounts a named action only for a verified comparison jump",
                "A wide lesson fits its two control rows inside the reference board height budget",
                "Three cached hint selectors stay in one row inside the source-sized replay window",
                "EN replay captures the source width once and leaves ordinary dialogs at their original size",
                "RO replay captures the source width once and leaves ordinary dialogs at their original size"), passed);
        for (var row : NodeTapReceipt.read(tap, run, Set.copyOf(passed))) {
            check.observed(row.get("case").asText() + " · " + row.get("name").asText() + " · " + row.get("location").asText(),
                    row.get("expected").asText(), row.get("actual").asText(), row.get("passed").booleanValue());
        }
    }
}
