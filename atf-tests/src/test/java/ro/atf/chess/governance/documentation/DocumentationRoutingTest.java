package ro.atf.chess.governance.documentation;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.governance.markdown.MarkdownSource;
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
import ro.atf.chess.release.rag.ReleaseRag;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class DocumentationRoutingTest {
    private static final String OWNER = "docs/governance/README.md";

    private static final String STRATEGY_INDEX = "docs/testing/README.md";
    private static final String STRATEGY_LINK = "](ATF_TestingStrategy.md)";
    private static final String STRATEGY_OWNER = "docs/testing/ATF_TestingStrategy.md";
    private static final String STRATEGY_MARKER = "<!-- atf-testing-strategy-owner -->";

    @Test void testSelectionHasOneCanonicalOwner(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        var index = Files.readString(root.resolve(STRATEGY_INDEX));
        var owners = new ArrayList<String>();
        try (var guides = Files.walk(root.resolve("docs/testing"))) {
            for (var file : guides.filter(Files::isRegularFile).filter(path -> path.toString().endsWith(".md")).toList()) {
                if (Files.readString(file).contains(STRATEGY_MARKER)) {
                    owners.add(root.relativize(file).toString().replace('\\', '/'));
                }
            }
        }
        check.same("The testing index leads to the sole declared strategy owner", true, validStrategyRoute(index, owners));
    }

    @Test void missingDuplicateOrMisroutedStrategyIsRejected(Checks check) {
        String index = "[Strategy" + STRATEGY_LINK;
        check.same("The canonical route and unique owner are accepted", true, validStrategyRoute(index, List.of(STRATEGY_OWNER)));
        check.same("A link in a comment cannot admit the route", false,
                validStrategyRoute("<!-- " + index + " -->", List.of(STRATEGY_OWNER)));
        check.same("The owner is required", false, validStrategyRoute(index, List.of()));
        check.same("A second normative document is rejected", false,
                validStrategyRoute(index, List.of(STRATEGY_INDEX, STRATEGY_OWNER)));
        check.same("A route to an unrelated guide is rejected", false,
                validStrategyRoute("[Strategy](engine/search/hard-progress.md)", List.of(STRATEGY_OWNER)));
    }

    private static boolean validStrategyRoute(String index, List<String> owners) {
        return MarkdownSource.parse(index).visibleLines().stream().anyMatch(line -> line.contains(STRATEGY_LINK))
                && owners.equals(List.of(STRATEGY_OWNER));
    }

    @Test void documentEntryPointsLeadDirectlyToTheWritingOwner(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        for (String file : List.of("docs/README.md", "docs/testing/README.md", "docs/testing/documentation-lifecycle.md")) {
            var actual = root.resolve(file);
            var destination = actual.getParent().relativize(root.resolve(OWNER)).toString().replace('\\', '/');
            check.same("The entry links to the real writing owner: " + file, true,
                    Files.readString(actual).contains("](" + destination));
        }
        check.same("The writing owner leads back to the area index", true,
                Files.readString(root.resolve(OWNER)).contains("](../README.md)"));
    }

    @Test void diagramChangesSelectTheSameGuardAsTheProjectScan(Checks check) throws IOException {
        for (String path : List.of(OWNER, "atf-tests/src/test/java/ro/atf/chess/governance/documentation/diagram/DiagramLegendContract.java",
                "atf-tests/src/test/java/ro/atf/chess/governance/documentation/diagram/DiagramLegendContractTest.java",
                "atf-tests/src/test/java/ro/atf/chess/governance/documentation/diagram/MarkdownVisualContract.java")) {
            var inventory = ReleaseRag.inspect(ProjectRoot.locate(), List.of(path));
            check.same("The declared input has an advisory route: " + path, List.of(), inventory.needsReview());
            check.same("The exact owner names focused and project-wide legend checks", true,
                    inventory.citations().stream().anyMatch(c -> c.path().equals(OWNER)
                            && c.check().contains("DiagramLegendContractTest") && c.check().contains("DocumentationGovernanceTest")));
        }
    }

    @Test void aMissingWritingOwnerCannotBorrowAnUnrelatedIndex(@TempDir Path root, Checks check) throws IOException {
        Files.createDirectories(root.resolve("docs"));
        Files.writeString(root.resolve("docs/README.md"), "## Documentation Checks\n");
        check.rejects("The actual policy owner must exist before a citation is issued", IOException.class,
                () -> ReleaseRag.inspect(root, List.of(OWNER)));
    }
}
