package ro.atf.chess;

import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import ro.atf.chess.governance.documentation.MarkdownVisualContract;
import ro.atf.chess.release.ReleaseRag;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class WebTestPackagesGovernanceTest {
    private static final Set<String> PACKAGES = Set.of(
            "board", "match", "navigation", "publication", "review", "stockfish", "study", "support");
    private static final Pattern ENTRY_POINT = Pattern.compile(
            "web/tests/[a-z0-9*/-]+(?:[.][a-z0-9*-]+)*[.](?:mjs|json)");
    private static final int MAX_PACKAGE_ENTRIES = 8;

    @TempDir Path temp;

    @Test void packagesKeepOneOwnerAndIndexedDocumentation(Checks check) throws IOException {
        var root = ProjectRoot.locate().resolve("web/tests");
        var guide = Files.readAllLines(root.resolve("README.md"));
        check.same("Every test belongs to a unique, bounded functional package", List.of(), layoutIssues(root));
        check.same("The Web test guide explains its diagrams", List.of(), MarkdownVisualContract.inspect(guide));

        var reference = guide.contains("### Functional packages") ? "### Functional packages" : "### Pachete funcționale";
        var route = ReleaseRag.inspect(ProjectRoot.locate(), List.of("web/tests/study/lessons/study-openings.test.mjs"));
        var headings = route.citations().stream().filter(citation -> citation.path().equals("web/tests/README.md"))
                .map(ReleaseRag.Citation::heading).toList();
        check.same("A changed opening component cites the exact localized level-three package heading",
                List.of(reference), headings);
        var source = "web/src/main/web/study-openings.mjs";
        var sourceRoute = ReleaseRag.inspect(ProjectRoot.locate(), List.of(source));
        check.same("A changed opening controller uses the opening component owner", List.of(source), sourceRoute.covered());
        check.same("The opening controller citation selects the original audited assertions", true, sourceRoute.citations().stream()
                .anyMatch(citation -> citation.check().contains("ChessWebOpeningStudyTest")));
        for (String name : PACKAGES.stream().sorted().toList()) {
            check.same("The guide indexes " + name, true, guide.stream().anyMatch(line -> line.contains("](" + name + "/)")));
            check.same("The documented package exists " + name, true, Files.isDirectory(root.resolve(name)));
        }
    }

    @Test void detectsFlatDuplicateAndOversizedPackages(Checks check) throws IOException {
        Files.createDirectories(temp.resolve("board"));
        Files.createDirectories(temp.resolve("navigation"));
        Files.writeString(temp.resolve("loose.test.mjs"), "");
        for (int i = 0; i < MAX_PACKAGE_ENTRIES + 1; i++) {
            Files.writeString(temp.resolve("board/spec-" + i + ".test.mjs"), "");
        }
        Files.writeString(temp.resolve("navigation/spec-0.test.mjs"), "");
        var issues = layoutIssues(temp);
        check.same("A loose root test is rejected", true, issues.contains("Unowned: loose.test.mjs"));
        check.same("Duplicate entry-point names are rejected", true, issues.contains("Duplicate filename: spec-0.test.mjs"));
        check.same("An oversized package is rejected", true, issues.contains("Package exceeds eight entries: board"));
    }

    @Test void executableReferencesResolveToOwnedNodeFiles(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        var missing = new ArrayList<String>();
        var inspected = new HashSet<String>();
        for (String source : List.of("atf-tests/src/test/java", "release-tools/src/main/java")) {
            try (var files = Files.walk(root.resolve(source))) {
                for (Path file : files.filter(p -> p.toString().endsWith(".java"))
                        .filter(p -> !p.getFileName().toString().equals(getClass().getSimpleName() + ".java"))
                        // This runner test creates synthetic scripts inside its own fixture repository.
                        .filter(p -> !p.getFileName().toString().equals("NodeComponentRunTest.java")).toList()) {
                    var matcher = ENTRY_POINT.matcher(Files.readString(file));
                    while (matcher.find()) {
                        String selector = matcher.group();
                        if (!inspected.add(selector)) continue;
                        if (!resolves(root, selector)) missing.add(selector);
                    }
                }
            }
        }
        check.same("Maven and RAG selectors resolve to real packaged Node files and fixtures", List.of(), missing);
        check.same("The scan reaches board, match, study, Stockfish and Pages harnesses", true,
                List.of("board/", "match/", "study/", "stockfish/", "publication/").stream().allMatch(group ->
                        inspected.stream().anyMatch(path -> path.startsWith("web/tests/" + group))));
    }

    private static boolean resolves(Path root, String selector) throws IOException {
        if (!selector.contains("*")) return Files.isRegularFile(root.resolve(selector));
        int slash = selector.lastIndexOf('/');
        var directory = root.resolve(selector.substring(0, slash));
        if (!Files.isDirectory(directory)) return false;
        try (var files = Files.newDirectoryStream(directory, selector.substring(slash + 1))) {
            return files.iterator().hasNext();
        }
    }

    private static List<String> layoutIssues(Path root) throws IOException {
        var problems = new ArrayList<String>();
        var names = new HashSet<String>();
        try (var tree = Files.walk(root)) {
            for (Path path : tree.sorted().toList()) {
                if (path.equals(root)) continue;
                var relative = root.relativize(path);
                String file = relative.getFileName().toString();
                if (relative.getNameCount() == 1
                        && (!Files.isDirectory(path) || !PACKAGES.contains(file)) && !file.equals("README.md")) {
                    problems.add("Unowned: " + file);
                }
                if (Files.isSymbolicLink(path)) problems.add("Symbolic link: " + relative);
                if (Files.isDirectory(path)) {
                    try (var children = Files.list(path)) {
                        if (children.count() > MAX_PACKAGE_ENTRIES) problems.add("Package exceeds eight entries: " + relative);
                    }
                } else if (file.endsWith(".mjs") && !names.add(file)) {
                    problems.add("Duplicate filename: " + file);
                }
            }
        }
        return problems;
    }
}
