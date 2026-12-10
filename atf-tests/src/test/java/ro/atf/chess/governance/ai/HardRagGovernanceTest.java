package ro.atf.chess.governance.ai;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import ro.atf.chess.release.ReleaseEvidence;
import ro.atf.chess.release.rag.ReleaseRag;

/** Hard planning must select strength evidence rather than generic board checks alone. */
@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class HardRagGovernanceTest {
    private static final String PRIORITIES = "docs/feedback/hard.md";
    private static final String PROTOCOL = "docs/testing/hard-ab-elo.md";
    private static final List<String> PATHS = List.of(
            "chess-core/src/main/java/ro/atf/chess/engine/hard/HardMaster.java",
            "chess-core/src/main/java/ro/atf/chess/engine/hard/HardMasterPolicy.java",
            "chess-core/src/main/java/ro/atf/chess/engine/hard/HardCandidateSearch.java",
            "chess-core/src/main/java/ro/atf/chess/engine/hard/HardMateCertificate.java",
            "chess-core/src/main/java/ro/atf/chess/engine/analysis/TacticalAnalysis.java",
            "chess-core/src/main/resources/hard-runtime.yaml",
            "chess-core/src/main/resources/hard-master.yaml",
            "chess-core/src/main/resources/hard-next.yaml",
            "chess-core/src/main/resources/match-ai.yaml");

    @Test void knownHardChangesSelectTheLivePriorityAndSeparateStrengthGates(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        for (String path : PATHS) {
            check.same("Known Hard input exists: " + path, true, Files.isRegularFile(root.resolve(path)));
            var inventory = ReleaseRag.inspect(root, List.of(path));
            check.same("Known Hard input has focused navigation: " + path, List.of(), inventory.needsReview());
            check.same("Current Hard priorities are explicitly cited: " + path, true,
                    inventory.citations().stream().anyMatch(c -> c.path().equals(PRIORITIES)));
            check.same("Tactical transfer and Advanced parity precede strength claims: " + path, true,
                    inventory.citations().stream().anyMatch(c -> c.path().equals(PROTOCOL)
                            && c.check().contains("HardQuestTransferBenchmarkTest") && c.check().contains("Advanced")));
            check.same("Paired games and uncertainty are a separate measurement: " + path, true,
                    inventory.citations().stream().anyMatch(c -> c.path().equals(PROTOCOL)
                            && c.check().contains("AiLeagueBenchmarkTest") && c.check().contains("95%")
                            && c.check().contains("NOT_MEASURED")));
        }
    }

    @Test void aiGuidanceCitesTheNestedVerificationSection(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        String owner = "docs/board/ai-quality.md";
        var changes = List.of("chess-core/src/main/java/ro/atf/chess/engine/analysis/TacticalAnalysis.java",
                "chess-core/src/main/resources/match-ai.yaml");
        var citations = ReleaseRag.inspect(root, changes).citations().stream()
                .filter(citation -> citation.path().equals(owner))
                .toList();

        check.same("The matched AI paths share one verification citation", 1, citations.size());
        var citation = citations.getFirst();
        check.same("The AI checks are cited at level three in the active edition", true,
                List.of("### Checks for every change", "### Control la fiecare schimbare").contains(citation.heading()));
        check.same("The citation points to the exact section line in the verification guide",
                citation.heading(), Files.readAllLines(root.resolve(owner)).get(citation.line() - 1));
    }

    @Test void puzzleAndLeagueChangesCiteNestedAiHeadings(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        var puzzle = "chess-core/src/main/java/ro/atf/chess/";
        var tests = "atf-tests/src/test/java/ro/atf/chess/";
        var resources = "atf-tests/src/test/resources/";
        checkAiCitation(check, root, List.of(puzzle + "engine/mate/ForcedMateSearch.java", puzzle + "puzzle/HardQuestSolver.java"),
                List.of("### Solving puzzles with a declared objective", "### Rezolvarea quest-urilor cu obiectiv declarat"));
        checkAiCitation(check, root, List.of(tests + "calibration/league/AiLeagueBenchmarkTest.java", resources + "ai-league.yaml"),
                List.of("### Offline league", "### Liga offline"));
        checkAiCitation(check, root, List.of(tests + "calibration/rating/PairedElo.java", resources + "ai-anchor.yaml",
                resources + "ai-anchor-observations.yaml"),
                List.of("#### External anchor results", "#### Rezultatele ancorei externe"));
    }

    private static void checkAiCitation(Checks check, Path root, List<String> inputs,
            List<String> localizedHeadings) throws IOException {
        var owner = "docs/board/ai-quality.md";
        var lines = Files.readAllLines(root.resolve(owner));
        var heading = localizedHeadings.stream().filter(lines::contains).findFirst().orElseThrow();
        for (String input : inputs) {
            var citations = ReleaseRag.inspect(root, List.of(input)).citations().stream()
                    .filter(citation -> citation.path().equals(owner))
                    .toList();
            check.same("The route cites one AI section for " + input, 1, citations.size());
            var citation = citations.getFirst();
            check.same("The route cites the exact nested heading for " + input, heading, citation.heading());
            check.same("The route resolves the owner line for " + input, lines.indexOf(heading) + 1, citation.line());
        }
    }

    @Test void mixedDiffDeduplicatesHardGuidanceWithoutInventingLibraryWork(Checks check) throws IOException {
        String path = PATHS.getFirst();
        var inventory = ReleaseRag.inspect(ProjectRoot.locate(), List.of(path, path.replace('/', '\\'), PATHS.get(6), "misc/new.bin"));
        check.same("Affected input order is preserved", List.of(path, PATHS.get(6)), inventory.covered());
        check.same("Unrelated unknown input stays visible", List.of("misc/new.bin"), inventory.needsReview());
        check.same("One priority and two distinct gates are cited once", 3L,
                inventory.citations().stream().filter(c -> c.path().equals(PRIORITIES) || c.path().equals(PROTOCOL)).count());
        check.same("Unchanged library provenance is not injected", false,
                inventory.citations().stream().anyMatch(c -> c.path().startsWith("lib/")));
    }

    @Test void aMissingHardOwnerCannotBorrowTheGenericEngineParagraph(@TempDir Path root, Checks check) throws IOException {
        Files.createDirectories(root.resolve("docs/testing"));
        Files.writeString(root.resolve("docs/testing/README.md"), "## Engine and projection\n");
        check.rejects("A missing Hard owner blocks the citation", IOException.class,
                () -> ReleaseRag.inspect(root, List.of(PATHS.getFirst())));
    }

    @Test void citationsBindTheActualHeadingLineAndUtf8Content(@TempDir Path folder, Checks check) throws IOException {
        var root = ProjectRoot.locate();
        for (var citation : ReleaseRag.inspect(root, List.of(PATHS.getFirst())).citations()) {
            Path file = root.resolve(citation.path());
            check.same("Cited line is the actual owner heading", citation.heading(), Files.readAllLines(file).get(citation.line() - 1));
            Path canonical = Files.writeString(folder.resolve("citation.md"), Files.readString(file).replace("\r\n", "\n"));
            check.same("Cited digest binds the exact canonical document", ReleaseEvidence.digest(canonical), citation.sha256());
        }
    }

    @Test void aSimilarFilenameCannotInheritHardSpecificEvidence(Checks check) throws IOException {
        for (String path : List.of(PATHS.getFirst() + ".backup", "chess-core/src/main/java/ro/atf/chess/HardUnreviewed.java",
                "chess-core/src/main/resources/hard-unreviewed.yaml")) {
            var inventory = ReleaseRag.inspect(ProjectRoot.locate(), List.of(path));
            check.same("Unreviewed Hard input stays visible: " + path, List.of(path), inventory.needsReview());
            check.same("Generic navigation cannot masquerade as Hard quality planning", List.of(), inventory.citations());
        }
    }
}
