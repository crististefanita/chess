package ro.atf.chess;

import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import ro.atf.chess.release.ReleaseRag;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class DocumentationRoutingTest {
    private static final String OWNER = "docs/governance/README.md";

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
        for (String path : List.of(OWNER, "atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContract.java",
                "atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContractTest.java",
                "atf-tests/src/test/java/ro/atf/chess/governance/documentation/MarkdownVisualContract.java")) {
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
