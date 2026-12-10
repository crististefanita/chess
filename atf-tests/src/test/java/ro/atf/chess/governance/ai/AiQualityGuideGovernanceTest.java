package ro.atf.chess.governance.ai;

import ro.atf.chess.testsupport.ProjectRoot;
import atf.governance.documentation.DocumentationGovernanceSupport.Violation;
import atf.governance.documentation.DocumentationProseRules;
import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class AiQualityGuideGovernanceTest {
    private static final String GUIDE = "docs/board/ai-quality.md";

    @Test
    void theAlgorithmGuideUsesTheSharedVisibleProseRules(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        check.same("The AI quality guide follows the shared rapid-scan prose rules", List.of(),
                violations(root, Files.readAllLines(root.resolve(GUIDE))));
    }

    @Test
    void theContractDetectsDenseVisibleText(@TempDir Path root, Checks check) {
        var lines = List.of("# Search", "", "Choose the horizon. Search the move. Check the bound. Read the result.",
                "", "<details>", "<summary>Secondary rationale</summary>", "",
                "Choose the horizon. Search the move. Check the bound. Read the result.", "", "</details>");
        check.same("The shared AI guide rule flags the visible paragraph and leaves the collapsed notes alone",
                List.of("DOC-PROSE-DENSE:3"), violations(root, lines));
    }

    private static List<String> violations(Path root, List<String> contents) {
        var findings = new ArrayList<Violation>();
        DocumentationProseRules.validate(root.resolve(GUIDE), root, contents, findings);
        return findings.stream().map(issue -> issue.code() + ":" + issue.line()).toList();
    }
}
