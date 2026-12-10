package ro.atf.chess.governance.source;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.sources.SourceInventory;
import atf.governance.sources.SourceRoot;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import ro.atf.chess.release.rag.ReleaseRag;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class SourceBoundaryGovernanceTest {
    private static final Map<String, List<String>> FORBIDDEN = Map.of(
            "chess-core", List.of("android.", "ro.atf.chess.android.", "ro.atf.chess.web.", "org.junit.", "atf."),
            "web", List.of("android.", "ro.atf.chess.android.", "org.junit.", "atf."),
            "android/app", List.of("ro.atf.chess.web.", "org.junit.", "atf."),
            "release-tools", List.of("android.", "ro.atf.chess.android.", "ro.atf.chess.web.", "org.junit.", "atf."));
    private static final Map<String, List<String>> ALLOWED = Map.of("release-tools", List.of("atf.governance."));

    @TempDir Path folder;

    @Test void liveProductionSourcesRespectTheDocumentedPlatformBoundary(Checks check) throws IOException {
        Path root = ProjectRoot.locate();
        check.same("Every governed production source root exists and stays within its boundary", List.of(), violations(root));
        check.same("The code-quality guide and index route to the executable owner", List.of(), missingGuideRoutes(root));
        String expectedHeading = Files.readString(root.resolve("docs/code-quality.md")).startsWith("# Contractul de calitate a codului")
                ? "## Guvernanță executabilă" : "## Executable governance";
        var citations = ReleaseRag.retrieve(root, List.of("docs/code-quality.md"));
        check.same("RAG resolves the quality guide in the current documentation language", List.of(expectedHeading),
                citations.stream().map(ReleaseRag.Citation::heading).toList());
    }

    @Test void forbiddenImportsFailInNegativeFixturesAndDomainImportsRemainAllowed(Checks check) throws IOException {
        Path root = folder;
        fixture(root, "chess-core", "ro/atf/chess/LeakyCore.java", "package ro.atf.chess;\nimport android.view.View;\n");
        fixture(root, "web", "ro/atf/chess/LeakyWeb.java", "package ro.atf.chess;\nimport ro.atf.chess.android.board.BoardView;\n");
        fixture(root, "android/app", "ro/atf/chess/android/LeakyAndroid.java", "package ro.atf.chess.android;\nimport ro.atf.chess.web.WebChessGame;\n");
        fixture(root, "release-tools", "ro/atf/chess/release/LeakyRelease.java", "package ro.atf.chess.release;\nimport atf.reporting.contract.AtfAssertion;\n");
        fixture(root, "release-tools", "ro/atf/chess/release/LeakyTest.java", "package ro.atf.chess.release;\nimport org.junit.jupiter.api.Test;\n");
        fixture(root, "chess-core", "ro/atf/chess/AllowedCore.java",
                "package ro.atf.chess;\nimport java.util.List;\nimport ro.atf.chess.position.ChessPosition;\n");

        var actual = violations(root);
        check.same("Each platform and test-only dependency is rejected with its source location", List.of(
                "android/app/src/main/java/ro/atf/chess/android/LeakyAndroid.java:2 forbidden import ro.atf.chess.web.WebChessGame",
                "chess-core/src/main/java/ro/atf/chess/LeakyCore.java:2 forbidden import android.view.View",
                "release-tools/src/main/java/ro/atf/chess/release/LeakyRelease.java:2 forbidden import atf.reporting.contract.AtfAssertion",
                "release-tools/src/main/java/ro/atf/chess/release/LeakyTest.java:2 forbidden import org.junit.jupiter.api.Test",
                "web/src/main/java/ro/atf/chess/LeakyWeb.java:2 forbidden import ro.atf.chess.android.board.BoardView"), actual);

        fixture(root, "chess-core", "ro/atf/chess/AllowedText.java", """
                package ro.atf.chess;
                /*
                import android.view.View;
                */
                class AllowedText { String example = "import android.view.View;"; }
                """);
        check.same("Comments and quoted examples cannot create a production dependency", actual, violations(root));
        fixture(root, "chess-core", "ro/atf/chess/UnicodeImport.java",
                "package ro.atf.chess;\n\\u0069mport android.view.View;\nclass UnicodeImport {}");
        check.same("Java Unicode escapes cannot hide an actual forbidden import", true, violations(root)
                .contains("chess-core/src/main/java/ro/atf/chess/UnicodeImport.java:2 forbidden import android.view.View"));
        Files.delete(root.resolve("chess-core/src/main/java/ro/atf/chess/UnicodeImport.java"));
        check.same("Removing the actual dependency restores the original verdict", actual, violations(root));

        fixture(root, "release-tools", "ro/atf/chess/release/SharedValidator.java",
                "package ro.atf.chess.release;\nimport atf.governance.xml.XmlDocuments;\nclass SharedValidator {}");
        check.same("Independent validation tooling can consume only its neutral governance namespace", actual, violations(root));
        fixture(root, "chess-core", "ro/atf/chess/LeakyGovernance.java",
                "package ro.atf.chess;\nimport atf.governance.xml.XmlDocuments;\nclass LeakyGovernance {}");
        check.same("Tooling permission cannot leak into the delivered game", true, violations(root)
                .contains("chess-core/src/main/java/ro/atf/chess/LeakyGovernance.java:2 forbidden import atf.governance.xml.XmlDocuments"));
        Files.delete(root.resolve("chess-core/src/main/java/ro/atf/chess/LeakyGovernance.java"));
        check.same("Moving the shared validator back to tooling restores the boundary", actual, violations(root));

        Path empty = folder.resolve("empty-inventory");
        for (String module : FORBIDDEN.keySet()) Files.createDirectories(empty.resolve(module).resolve("src/main/java"));
        check.same("Required empty source roots cannot become a successful scan", FORBIDDEN.size(), violations(empty).size());
    }

    @Test void ragRejectsAQualityGuideWithoutItsExecutableGovernanceAnchor(Checks check) throws IOException {
        Path root = folder.resolve("missing-rag-anchor");
        Path guide = root.resolve("docs/code-quality.md");
        Files.createDirectories(guide.getParent());
        Files.writeString(guide, "# Code quality\n\n## Unrelated section\n");
        check.rejects("The quality-guide route cannot borrow another heading", IOException.class,
                () -> ReleaseRag.retrieve(root, List.of("docs/code-quality.md")));
    }

    private static List<String> missingGuideRoutes(Path root) throws IOException {
        String guide = Files.readString(root.resolve("docs/code-quality.md"));
        String index = Files.readString(root.resolve("docs/README.md"));
        boolean romanian = guide.startsWith("# Contractul de calitate a codului");
        var required = romanian
                ? List.of("chess-core", "Android", "Web", "release-tools", "SourceBoundaryGovernanceTest",
                        "DocumentationGovernanceTest", "ChessGovernanceSuite", "## Proprietatea și direcția dependențelor",
                        "## Guvernanță executabilă", "## Responsabilitatea feedback-ului")
                : List.of("chess-core", "Android", "Web", "release-tools", "SourceBoundaryGovernanceTest",
                        "DocumentationGovernanceTest", "ChessGovernanceSuite", "## Ownership and dependency direction",
                        "## Executable governance", "## Feedback ownership");
        var missing = new ArrayList<String>();
        if (!index.contains("](code-quality.md)")) missing.add("docs/README.md does not route to code-quality.md");
        for (String text : required) if (!guide.contains(text)) missing.add("docs/code-quality.md missing: " + text);
        return List.copyOf(missing);
    }

    private static List<String> violations(Path root) throws IOException {
        var found = new TreeSet<String>();
        var files = new ArrayList<Path>();
        for (var entry : FORBIDDEN.entrySet()) {
            Path source = root.resolve(entry.getKey()).resolve("src/main/java");
            if (!Files.isDirectory(source)) {
                found.add(entry.getKey() + "/src/main/java missing");
                continue;
            }
            try {
                var admitted = SourceRoot.admit(root, root.resolve(entry.getKey()), "src/main/java", false);
                files.addAll(SourceInventory.requireFiles(root, List.of(admitted)));
            } catch (IOException invalid) {
                found.add(entry.getKey() + "/src/main/java cannot be admitted: " + invalid.getMessage());
            }
        }
        if (!files.isEmpty()) {
            try (var context = JavaSourceContext.analyze(root, files)) {
                for (var source : context.sources()) {
                    String relative = source.relativePath().toString().replace('\\', '/');
                    var owner = FORBIDDEN.entrySet().stream()
                            .filter(entry -> relative.startsWith(entry.getKey() + "/src/main/java/")).findFirst().orElseThrow();
                    for (var imported : source.facts().importFacts()) {
                        boolean sharedTooling = ALLOWED.getOrDefault(owner.getKey(), List.of()).stream()
                                .anyMatch(imported.qualifiedName()::startsWith);
                        if (!sharedTooling && owner.getValue().stream().anyMatch(imported.qualifiedName()::startsWith)) {
                            found.add(relative + ":" + imported.line() + " forbidden import " + imported.qualifiedName());
                        }
                    }
                }
            }
        }
        return List.copyOf(found);
    }

    private static void fixture(Path root, String module, String file, String source) throws IOException {
        Path target = root.resolve(module).resolve("src/main/java").resolve(file);
        Files.createDirectories(target.getParent());
        Files.writeString(target, source);
    }
}
