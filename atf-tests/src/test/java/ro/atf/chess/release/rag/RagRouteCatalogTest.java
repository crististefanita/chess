package ro.atf.chess.release.rag;

import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class RagRouteCatalogTest {
    @Test void forcingRoutesCiteTheExactHistoricalReplay(Checks check, @TempDir Path fixture) throws IOException {
        var root = ProjectRoot.locate();
        String matrix = "docs/board/ai-quality.md";
        String heading = "### Regula forcing comună pentru Hint și Game Review";
        String probe = "atf-tests/src/test/java/ro/atf/chess/engine/tactics/frontier/HistoricalForcingTailReplayTest.java";
        String proof = "HistoricalForcingTailReplayTest#replaysTheOpenExchangeAtElevenHistoricalPlies (" + probe + "#L59)";
        var paths = List.of("chess-core/src/main/java/ro/atf/chess/engine/analysis/TacticalAnalysis.java", probe);
        for (String path : paths) {
            var selection = ReleaseRag.select(root, List.of(path));
            check.same("Exact forcing matrix citation for " + path, List.of(List.of(matrix, proof)),
                    selection.inventory().citations().stream().filter(citation -> citation.heading().equals(heading))
                            .map(citation -> List.of(citation.path(), citation.check())).toList());
            check.same("The planner can select the complete historical replay class for " + path, true,
                    selection.checks().contains("HistoricalForcingTailReplayTest"));
        }
        var forward = ReleaseRag.select(root, paths);
        var reverse = ReleaseRag.select(root, paths.reversed());
        check.same("The common matrix appears once in a combined change", 1L, forward.inventory().citations().stream()
                .filter(citation -> citation.heading().equals(heading)).count());
        check.same("Reversing the diff yields the same citations", forward.inventory().citations(), reverse.inventory().citations());
        check.same("Reversing the diff yields the same planned checks", forward.checks(), reverse.checks());
        check.same("The forward diff reports both inputs in order", paths, forward.inventory().covered());
        check.same("The reverse diff reports both inputs in order", paths.reversed(), reverse.inventory().covered());

        var documents = ReleaseRag.retrieve(root, List.of(probe)).stream().map(ReleaseRag.Citation::path).distinct().toList();
        for (String document : documents) {
            Path location = fixture.resolve(document);
            Files.createDirectories(location.getParent());
            Files.copy(root.resolve(document), location);
        }
        Path source = fixture.resolve(probe);
        Files.createDirectories(source.getParent());
        Files.copy(root.resolve(probe), source);
        Path guide = fixture.resolve(matrix);
        String original = Files.readString(guide);
        String namedLink = "[HistoricalForcingTailReplayTest#replaysTheOpenExchangeAtElevenHistoricalPlies](../../" + probe + "#L59)";
        String marker = RagEditionText.PRIMARY_MATRIX_PROBE;
        String alternate = "HistoricalForcingTailReplayTest#replaysTheClosedExchangeAtTheHistoricalTwelvePlyBoundary";
        String alternateLink = "[" + alternate + "](../../" + probe + "#L50)";
        var accepted = ReleaseRag.retrieve(fixture, List.of(probe)).stream()
                .filter(citation -> citation.heading().equals(heading)).findFirst().orElseThrow();
        check.same("The replay keeps its declaration in the moved guide", proof, accepted.check());
        check.same("The accepted citation starts at the matrix heading", original.lines().toList().indexOf(heading) + 1, accepted.line());
        Files.writeString(guide, original.replace(marker + namedLink, namedLink).replace(alternateLink, marker + alternateLink));
        check.same("Moving the mark selects the other valid declaration", List.of(alternate + " (" + probe + "#L50)"),
                ReleaseRag.retrieve(fixture, List.of(probe)).stream().filter(citation -> citation.heading().equals(heading))
                        .map(ReleaseRag.Citation::check).toList());
        Files.writeString(guide, original.replace(marker + namedLink, namedLink));
        check.same("Two named links require a primary mark", true, org.junit.jupiter.api.Assertions.assertThrows(IOException.class,
                () -> ReleaseRag.retrieve(fixture, List.of(probe))).getMessage().startsWith(RagEditionText.MISSING_MATRIX_PROBE));
        long rowLine = original.lines().takeWhile(line -> !line.contains(namedLink)).count() + 1;
        long alternateLine = original.lines().takeWhile(line -> !line.contains(alternateLink)).count() + 1;
        String duplicate = original.replace(alternateLink, marker + alternateLink);
        Files.writeString(guide, duplicate);
        check.same("Two primary marks name both conflicting rows",
                RagEditionText.MULTIPLE_MATRIX_PROBES + matrix + ":" + rowLine + ", " + matrix + ":" + alternateLine,
                org.junit.jupiter.api.Assertions.assertThrows(IOException.class,
                        () -> ReleaseRag.retrieve(fixture, List.of(probe))).getMessage());
        Files.writeString(guide, "\n" + duplicate);
        check.same("Both reported rows follow a shift in the matrix",
                RagEditionText.MULTIPLE_MATRIX_PROBES + matrix + ":" + (rowLine + 1) + ", " + matrix + ":" + (alternateLine + 1),
                org.junit.jupiter.api.Assertions.assertThrows(IOException.class,
                        () -> ReleaseRag.retrieve(fixture, List.of(probe))).getMessage());
        Files.writeString(guide, original.replace(namedLink, namedLink.replace("#L59", "#L50")));
        String rejection = org.junit.jupiter.api.Assertions.assertThrows(IOException.class,
                () -> ReleaseRag.retrieve(fixture, List.of(probe))).getMessage();
        check.same("The refusal points to the exact Markdown row", true,
                rejection.startsWith(RagEditionText.INVALID_DECLARATION_PROBE + matrix + ":" + rowLine + " "));
        check.same("RAG rejects another declaration in the same source", true,
                rejection.contains("expected Java declaration HistoricalForcingTailReplayTest#replaysTheOpenExchangeAtElevenHistoricalPlies at L50")
                        && rejection.contains("found HistoricalForcingTailReplayTest#replaysTheClosedExchangeAtTheHistoricalTwelvePlyBoundary")
                        && rejection.contains(probe + "#L50"));
    }

    @Test void allTopicsRenderTheirEditionText(Checks check) {
        for (var topic : RagRouteCatalog.Topic.values()) {
            var wording = RagEditionText.wording(topic);
            String guidance = topic.render(wording.template());
            check.same(topic.name() + " names a heading", true, wording.heading().matches("#{1,6} .+"));
            check.same(topic.name() + " has rendered verification guidance", true,
                    !guidance.isBlank() && !guidance.contains("{}"));
        }
    }

    @Test void aMissingOrExtraPlaceholderCannotChangeVerification(Checks check) {
        var topic = RagRouteCatalog.Topic.TEST_CHANGE_REVIEW;
        check.rejects("Missing verification identifiers fail closed", IllegalArgumentException.class,
                () -> topic.render("{}"));
        check.rejects("Extra verification placeholders fail closed", IllegalArgumentException.class,
                () -> topic.render("{} {} {}"));
        check.same("The review keeps both commands in catalog order",
                "TestChangeReview / ReleaseGate preflight", topic.render("{} / {}"));
    }

    @Test void matchArchiveGuidanceIncludesRecoveryLintAndSeparateDeviceChecks(Checks check) {
        var topic = RagRouteCatalog.Topic.MATCH_ARCHIVE;
        var path = "chess-core/src/main/java/ro/atf/chess/match/storage/MatchStore.java";
        check.same("A MatchStore change reaches the archive route", true,
                RagRouteCatalog.ROUTES.stream().anyMatch(route -> route.topic() == topic && route.matches(path)));
        check.same("Archive recovery selects the existing JVM component and keeps lint and device checks explicit",
                List.of("MatchListEntryTest", "MatchStoreTest", "MatchStoreRecoveryTest",
                        "MatchArchiveTest", "MatchSlotsTest", "MainMenuLayoutTest",
                        ":app:lintRelease", "BoardSanity -MatchMenusOnly"),
                topic.checks());
    }

    @Test void puzzleAndHintGuidesSelectTheirEvidenceOwners(Checks check) {
        var pawn = RagRouteCatalog.Topic.PAWN_RACE_EVIDENCE;
        for (String path : List.of("docs/testing/engine/puzzles/pawn-race.md", "artifacts/puzzles/pawn-race-verification.md")) {
            check.same(path + " reaches the lesson evidence", true, RagRouteCatalog.ROUTES.stream()
                    .anyMatch(route -> route.topic() == pawn && route.matches(path)));
        }
        check.same("The lesson selects the payoff and exact final-position checks",
                List.of("Training060PayoffTest", "Training060TablebaseTest"), pawn.checks());

        var hint = RagRouteCatalog.Topic.HINT_AUDIT;
        check.same("The hint audit guide reaches its regression and collection route", true, RagRouteCatalog.ROUTES.stream()
                .anyMatch(route -> route.topic() == hint && route.matches("docs/testing/engine/hint-audit.md")));
        check.same("The regression is directly selectable and the opt-in collection is a separate method",
                List.of("HintCreditRegressionTest",
                        "HintAuditSessionTest#collectsShortRankedPathsAndAnIdenticalPositionBudgetGrid"), hint.checks());

        for (String path : List.of("docs/testing/android/progress-upgrade.md", "artifacts/puzzles/progress-verification.md")) {
            check.same(path + " reaches progress verification", true, RagRouteCatalog.ROUTES.stream()
                    .anyMatch(route -> route.topic() == RagRouteCatalog.Topic.PUZZLE_PROGRESS && route.matches(path)));
        }
    }

    @Test void executionAndWebGuidesReachThePairedDocumentationChecks(Checks check) {
        var route = RagRouteCatalog.Topic.PAIRED_CONTENT;
        for (String guide : List.of("docs/testing/execution/README.md", "web/verification.md")) {
            check.same(guide + " reaches the paired documentation route", true, RagRouteCatalog.ROUTES.stream()
                    .anyMatch(binding -> binding.topic() == route && binding.matches(guide)));
        }
        check.same("The guides select the paired content and edition checks",
                List.of("PairedMarkdownContentTest", "DocumentationPairGovernanceTest"), route.checks());
    }

    @Test void webAnalysisUsesTheStudyJvmProofAndKeepsTheWorkerSeparate(Checks check) {
        var path = "web/src/main/web/analysis-study.mjs";
        var route = RagRouteCatalog.Topic.WEB_ANALYSIS;
        check.same("The analysis adapter has a study-specific route", true, RagRouteCatalog.ROUTES.stream()
                .anyMatch(binding -> binding.topic() == route && binding.matches(path)));
        check.same("The route points to the Web verification guide", "web/verification.md", route.document());
        check.same("The original worker command remains separate from the direct JVM selector",
                List.of("ChessWebAnalysisStudyTest",
                        "node web/tests/study/analysis/study-analysis-worker.mjs <built-site>"), route.checks());
    }

    @Test void ownersAndExecutableArgumentsComeFromTheSharedCatalog(Checks check) {
        var review = RagRouteCatalog.Topic.GAME_REVIEW;
        check.same("Game analysis keeps its testing guide owner", "docs/testing/README.md", review.document());
        check.same("The review preserves test order and native flags",
                "GameReviewTest|GameReviewTimelineTest|GameReviewLayoutTest|GameReviewGraphLayoutTest|GameReviewGovernanceTest|MatchStoreTest|BoardSanity -Distribution -GameReviewOnly",
                review.render("{}|{}|{}|{}|{}|{}|{}"));
        check.same("The Stockfish verification keeps the pinned invocation",
                "ChessWebStockfishTransportTest|node --test web/tests/stockfish/stockfish*.test.mjs",
                RagRouteCatalog.Topic.WEB_STOCKFISH.render("{}|{}"));
        var nativeStockfish = RagRouteCatalog.Topic.NATIVE_STOCKFISH;
        var transport = "chess-core/src/main/java/ro/atf/chess/engine/stockfish/StockfishTransport.java";
        check.same("A native transport change selects the mate burst proof", true, RagRouteCatalog.ROUTES.stream()
                .anyMatch(route -> route.topic() == nativeStockfish && route.matches(transport)));
        check.same("Native transport keeps the executable regression and the separate device check",
                List.of("StockfishProcessBurstTest", "StockfishCoachingComponentTest", "StockfishReviewPersistenceComponentTest",
                        "BoardSanity -Distribution -GameReviewOnly"), nativeStockfish.checks());
        check.same("The promotion hint keeps the complete qualification command",
                "UiPromotionGateTest|ReleaseGate qualification",
                RagRouteCatalog.Topic.PROMOTION_QUALIFICATION.render("{}|{}"));
    }
}
