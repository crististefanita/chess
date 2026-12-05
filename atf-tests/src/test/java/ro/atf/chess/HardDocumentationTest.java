package ro.atf.chess;

import atf.testkit.AtfComponentTest;
import java.nio.file.Files;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** Language-neutral routes and identifiers; prose is reviewed separately in the EN/RO pair. */
@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class HardDocumentationTest {
    @Test void currentFeedbackRoutesToTheOrderedProcessAndSeparateCoachingOwner(Checks check)throws Exception {
        var root=ProjectRoot.locate();String feedback=Files.readString(root.resolve("docs/feedback/hard.md"));
        String process=Files.readString(root.resolve("docs/testing/hard-progress.md"));
        check.same("Open priorities link to the ordered improvement process",true,feedback.contains("](../testing/hard-progress.md)"));
        check.same("The process keeps common A/B rules in their owner",true,process.contains("](hard-ab-elo.md)"));
        check.same("Calculated coaching routes to its independent owner",true,process.contains("](../feedback/stockfish-web.md)"));
    }
    @Test void bothOwnerIndexesExposeTheirExperimentalHardGuide(Checks check) throws Exception {
        var root = ProjectRoot.locate();
        check.same("The board index links directly to its experimental search contract", true,
                Files.readString(root.resolve("docs/board/README.md")).contains("](hard-candidates.md)"));
        check.same("The feedback index links directly to the separate experimental backlog", true,
                Files.readString(root.resolve("docs/feedback/README.md")).contains("](hard.md)"));
        check.same("The experimental contract exists at the shared EN/RO path", true,
                Files.isRegularFile(root.resolve("docs/board/hard-candidates.md")));
        check.same("The experimental feedback exists at the shared EN/RO path", true,
                Files.isRegularFile(root.resolve("docs/feedback/hard.md")));
    }

    @Test void bothGuidesNameTheActualTechnicalRuntimeSelector(Checks check) throws Exception {
        var root = ProjectRoot.locate();
        String technicalSelector = "`" + HardMasterPolicy.RUNTIME.name() + "`";
        for (String path : new String[]{"docs/board/hard-candidates.md", "docs/feedback/hard.md"}) {
            check.same("The documented selector follows its executable policy in " + path, true,
                    Files.readString(root.resolve(path)).contains(technicalSelector));
        }
    }
    @Test void hardProceduresReferToReproducibleTestsInsteadOfStudyRuns(Checks check) throws Exception {
        var root = ProjectRoot.locate();
        var runDetail = Pattern.compile("\\btraining-\\d+\\b|\\.studii/|publication-named-gate|publication-continuations");
        for (String document : List.of("docs/board/hard-candidates.md", "docs/testing/native-diagnostics.md")) {
            var prose = Files.readString(root.resolve(document));
            check.same(document + " leaves per-run records with executable evidence", List.of(),
                    runDetail.matcher(prose).results().map(java.util.regex.MatchResult::group).toList());
            check.same(document + " locates executable evidence", true, prose.contains("](../../atf-tests/src/test/"));
        }
    }
}
