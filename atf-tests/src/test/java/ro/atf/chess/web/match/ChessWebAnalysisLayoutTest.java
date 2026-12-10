package ro.atf.chess.web.match;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import ro.atf.chess.audit.node.NodeComponentRun;
import ro.atf.chess.audit.node.NodeTapReceipt;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class ChessWebAnalysisLayoutTest {
    @TempDir Path output;
    @Test void analysisKeepsItsBoardAndControlsTogether(Checks c) throws Exception {
        String run = UUID.randomUUID().toString();
        Path log = output.resolve("analysis-layout.tap");
        String tap = NodeComponentRun.run(c, ProjectRoot.locate(), "web/tests/study/analysis/analysis-layout.test.mjs", log, run,
                "Layout components complete without a browser", "Native layout assertion process exit");
        for (var row : NodeTapReceipt.read(tap, run, Set.of(
                "The manual board stage has intrinsic height instead of pushing all feedback to the viewport bottom",
                "Feedback reserves the hint row while position and navigation remain adjacent to the board")))
            c.observed(row.get("name").asText() + " · " + row.get("location").asText(),
                    row.get("expected").asText(), row.get("actual").asText(), row.get("passed").booleanValue());
    }
}
