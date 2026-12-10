package ro.atf.chess.release.rag;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** Localized non-Markdown metadata has the same paired-edition obligation as Markdown. */
@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class RagLocaleGovernanceTest {
    @Test void localizedGuidanceSourceRequiresBothEditionsWithoutAMarkdownDiff(Checks check) throws IOException {
        String owner = "release-tools/src/main/java/" + ReleaseRag.class.getPackageName().replace('.', '/') + "/";
        var root = ProjectRoot.locate();
        for (String file : List.of("ReleaseRag.java", "RagRouteCatalog.java", "RagEditionText.java")) {
            String path = owner + file;
            check.same(file + " is present in the RAG source package", true, Files.isRegularFile(root.resolve(path)));
            var result = ReleaseRag.inspect(root, List.of(path.replace('/', '\\')));
            check.same(file + " has a defined advisory owner", List.of(path), result.covered());
            check.same(file + " requires verification in both editions", true, result.documentationPairRequired());
        }
    }

    @Test void aMissingAdvisoryRouteCannotHideTheLocalizedMetadataObligation(Checks check) {
        for (String path : List.of("release-tools/src/main/java/ro/atf/chess/release/ReleaseEvidence.java",
                "atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationGovernanceTest.java", "docs/testing/test-changes.yaml")) {
            var result = new ReleaseRag.Inventory(List.of(), List.of(), List.of(path));
            check.same("Localized metadata remains paired even before its route is reviewed: " + path, true,
                    result.documentationPairRequired());
        }
    }

    @Test void ordinarySharedCodeDoesNotAcquireATranslationRequirement(Checks check) {
        var shared = new ReleaseRag.Inventory(List.of(), List.of("chess-core/src/main/java/ro/atf/chess/engine/hard/HardMaster.java"), List.of("misc/new.bin"));
        check.same("Shared engine code remains shared", false, shared.documentationPairRequired());
        var markdown = new ReleaseRag.Inventory(List.of(), List.of(), List.of("docs/new-guide.md"));
        check.same("New unmatched Markdown still requires the pair", true, markdown.documentationPairRequired());
    }
}
