package ro.atf.chess.release;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;

/** Small local retriever. It cites tracked guidance and leaves execution to the evidence gates. */
public final class ReleaseRag {
    private record Route(String path, String document, String heading, String check, String alternateHeading) {
        Route(String path, String document, String heading, String check) {
            this(path, document, heading, check, null);
        }

        boolean matches(String changedPath) {
            return path.endsWith("/") ? changedPath.startsWith(path) : changedPath.equals(path);
        }

        String resolveHeading(List<String> lines) {
            return lines.contains(heading) || alternateHeading == null ? heading : alternateHeading;
        }
    }

    public record Citation(String path, int line, String heading, String sha256, String check) { }
    public record Inventory(List<Citation> citations, List<String> covered, List<String> needsReview) {
        public Inventory {
            citations = List.copyOf(citations);
            covered = List.copyOf(covered);
            needsReview = List.copyOf(needsReview);
        }

        public boolean documentationPairRequired() {
            return Stream.concat(covered.stream(), needsReview.stream()).anyMatch(DocumentationPair::requiresLocalizedPair);
        }
    }

    private static final Route RELEASE = new Route("release-tools/", "docs/release/README.md", "## Calificare și publicare",
            "DocumentationGovernanceTest, ReleaseGovernanceTest și ExtentGovernanceTest");
    private static final Route CORE = new Route("chess-core/", "docs/testing/README.md", "## Motor și proiecție", "ChessComponentTest și QuestCatalogTest");
    private static final List<String> HARD_PATHS = Stream.concat(
            Stream.of("TacticalAnalysis.java", "HardMaster.java", "HardMasterPolicy.java", "HardCandidateSearch.java",
                    "HardCandidateEvaluation.java", "HardCollections.java", "HardMateCertificate.java", "HardQuestSolver.java",
                    "HardAdaptivePolicy.java", "HardSearchExperiment.java")
                    .map(name -> "chess-core/src/main/java/ro/atf/chess/" + name),
            Stream.of("hard-runtime.yaml", "hard-master.yaml", "hard-next.yaml", "hard-adaptive.yaml", "match-ai.yaml", "ai-repertoire.yaml")
                    .map(name -> "chess-core/src/main/resources/" + name)).toList();
    private static final List<Route> HARD_ROUTES = HARD_PATHS.stream().flatMap(path -> Stream.of(
            new Route(path, "docs/feedback/hard.md", "## Current priorities",
                    "HardDocumentationTest: selectorul runtime, prioritatea curentă pentru forța de joc și responsabilul pentru analiza independentă", "## Priorități curente"),
            new Route(path, "docs/testing/hard-ab-elo.md", "## Components before large campaigns",
                    "HardCandidateSearchTest, NativeHorizonGuardTest, HardQuestTransferBenchmarkTest. Paritate Basic/Advanced la mutare, adâncime și noduri. Transfer pe familii excluse din reglaj",
                    "## Componente înaintea campaniilor mari"),
            new Route(path, "docs/testing/hard-ab-elo.md", "## Paired games and Elo",
                    "AiLeagueBenchmarkTest, AiAnchorBenchmarkTest, HardLeagueAuditTest. Jocuri pereche, interval de 95%, sensibilitate la partidele neterminate și p95. Delta Elo rămâne NOT_MEASURED până la partide jucate",
                    "## Partide pereche și Elo"))).toList();
    private static final List<Route> ROUTES = List.of(
            new Route("release-tools/src/main/java/ro/atf/chess/release/ReleaseRag.java", "release-tools/README.md", "## Build și comenzi",
                    "RagCliEncodingTest: ieșire Unicode verificată separat în JVM și PowerShell, stderr și cazuri negative cu intrări invalide"),
            new Route("atf-tests/src/test/java/ro/atf/chess/RagCliEncodingTest.java", "release-tools/README.md", "## Build și comenzi",
                    "RagCliEncodingTest: ieșire Unicode verificată separat în JVM și PowerShell, stderr și cazuri negative cu intrări invalide"),
            new Route("chess-core/src/main/java/ro/atf/chess/UiChrome.java", "docs/testing/README.md", "## Antet și navigare comune", "UiChromeParityTest, NavigationGovernanceTest și BoardSanity -Distribution -PuzzleUxOnly"),
            new Route("web/src/main/web/chess-controls.css", "docs/testing/README.md", "## Antet și navigare comune", "UiChromeParityTest, NavigationGovernanceTest și BoardSanity -Distribution -PuzzleUxOnly"),
            new Route("web/src/main/web/chrome-contract.mjs", "docs/testing/README.md", "## Antet și navigare comune", "UiChromeParityTest, NavigationGovernanceTest și BoardSanity -Distribution -PuzzleUxOnly"),
            new Route("web/src/main/web/screen-chrome.mjs", "docs/testing/README.md", "## Antet și navigare comune", "UiChromeParityTest, NavigationGovernanceTest și BoardSanity -Distribution -PuzzleUxOnly"),
            new Route("web/tools/GenerateUiChrome.java", "docs/testing/README.md", "## Antet și navigare comune", "UiChromeParityTest, NavigationGovernanceTest și BoardSanity -Distribution -PuzzleUxOnly"),
            new Route("atf-tests/src/test/resources/ui-chrome-cases.json", "docs/testing/README.md", "## Antet și navigare comune", "UiChromeParityTest, NavigationGovernanceTest și BoardSanity -Distribution -PuzzleUxOnly"),
            geometry("android/app/src/main/java/ro/atf/chess/android/BoardPanel.java"),
            geometry("chess-core/src/main/java/ro/atf/chess/HintArrow.java"),
            geometry("web/src/main/web/hint-arrow.mjs"),
            geometry("web/src/main/web/study-board.mjs"),
            geometry("web/src/main/web/review-workspace.mjs"),
            geometry("web/src/main/web/match-inline-analysis.mjs"),
            uiMenus("web/src/main/web/index.html"),
            uiMenus("web/src/main/web/home-menu.mjs"),
            uiMenus("web/src/main/web/game-review.mjs"),
            uiMenus("web/src/main/web/game-review.css"),
            uiMenus("web/src/main/web/review-import.mjs"),
            uiMenus("web/src/main/web/options-menu.mjs"),
            uiMenus("web/src/main/web/study-analysis.mjs"),
            uiMenus("web/src/main/web/study-analysis.css"),
            webStockfish("web/src/main/web/stockfish-analysis.mjs"),
            webStockfish("web/tests/analysis-study.test.mjs"),
            webStockfish("web/tests/stockfish-analysis.test.mjs"),
            webStockfish("web/tests/stockfish-integration.test.mjs"),
            webStockfish("web/tests/stockfish-presentation.test.mjs"),
            webStockfish("web/stockfish.md"),
            hintPresentation("android/app/src/main/java/ro/atf/chess/android/HintPreviewDialog.java"),
            hintPresentation("android/app/src/main/java/ro/atf/chess/android/AnalysisReplayDialog.java"),
            CORE,
            ai("chess-core/src/main/resources/ai-repertoire.yaml"),
            ai("chess-core/src/main/resources/match-ai.yaml"),
            ai("chess-core/src/main/resources/hard-adaptive.yaml"),
            adaptive("chess-core/src/main/resources/hard-adaptive.yaml"),
            ai("chess-core/src/main/java/ro/atf/chess/HardAdaptivePolicy.java"),
            adaptive("chess-core/src/main/java/ro/atf/chess/HardAdaptivePolicy.java"),
            ai("chess-core/src/main/java/ro/atf/chess/TacticalAnalysis.java"),
            matchHints("chess-core/src/main/java/ro/atf/chess/TacticalAnalysis.java"),
            new Route("chess-core/src/main/java/ro/atf/chess/ForcedMateSearch.java", "docs/board/ai-quality.md", "## Rezolvarea quest-urilor cu obiectiv declarat",
                    "TacticalAnalysisTest și HardQuestTransferBenchmarkTest"),
            new Route("chess-core/src/main/java/ro/atf/chess/HardQuestSolver.java", "docs/board/ai-quality.md", "## Rezolvarea quest-urilor cu obiectiv declarat",
                    "TacticalAnalysisTest și HardQuestTransferBenchmarkTest"),
            tacticalHoldout("atf-tests/src/test/resources/tactical-transfer-holdout.yaml"),
            tacticalHoldout("atf-tests/src/test/resources/tactical-transfer-holdout.sha256"),
            ai("chess-core/src/main/java/ro/atf/chess/ChessMatch.java"),
            new Route("chess-core/src/main/java/ro/atf/chess/ChessMatch.java", "docs/testing/README.md", "## Partidă și istoric", "ChessMatchTest și BoardSanity"),
            new Route("chess-core/src/main/resources/mate-in-three.yaml", "docs/board/quest-curation.md", "## Mat în trei mutări", "MateInThreeCatalogTest și verify-mate-in-three.cjs"),
            new Route("chess-core/src/main/resources/mate-in-two.yaml", "docs/board/quest-curation.md", "## Mat în două mutări", "MateInTwoCatalogTest și verify-mate-in-two.cjs"),
            new Route("chess-core/src/main/resources/quests.yaml", "docs/board/quest-curation.md", "## Configurarea capitolelor",
                    "QuestCatalogTest și update-mate-one-order.ps1"),
            new Route("chess-core/src/main/resources/training.yaml", "docs/board/quest-curation.md", "## Antrenament tactic și lot de verificare",
                    "QuestCatalogTest și verify-tactics.cjs"),
            new Route("chess-core/src/main/resources/training.sha256", "docs/board/quest-curation.md", "## Antrenament tactic și lot de verificare",
                    "QuestCatalogTest și verify-tactics.cjs"),
            new Route("chess-core/src/main/resources/intermezzo.yaml", "docs/board/quest-curation.md", "## Mutarea intermediară",
                    "QuestCatalogTest și verify-tactics.cjs"),
            new Route("chess-core/src/main/resources/intermezzo.sha256", "docs/board/quest-curation.md", "## Mutarea intermediară",
                    "QuestCatalogTest și verify-tactics.cjs"),
            new Route("chess-core/src/main/java/ro/atf/chess/QuestCatalog.java", "docs/board/quest-curation.md", "## Antrenament tactic și lot de verificare",
                    "QuestCatalogTest"),
            new Route("chess-core/src/main/resources/tactics.yaml", "docs/testing/README.md", "## Tactică și punctaj", "TacticsCatalogTest și verify-tactics.cjs"),
            new Route("chess-core/src/main/java/ro/atf/chess/QuestRewards.java", "docs/testing/README.md", "## Tactică și punctaj", "QuestRewardsTest și MainMenuLayoutTest"),
            questProgress("chess-core/src/main/java/ro/atf/chess/QuestProgress.java"),
            questProgress("chess-core/src/main/java/ro/atf/chess/QuestStore.java"),
            questProgress("android/app/src/main/java/ro/atf/chess/android/ChessProgressStore.java"),
            questProgress("android/app/src/main/java/ro/atf/chess/android/AndroidGamePreferences.java"),
            questProgress("atf-tests/src/test/java/ro/atf/chess/QuestStoreTest.java"),
            questProgress("atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java"),
            new Route("android/", "docs/testing/README.md", "## Sanity Android", "BoardSanity"),
            new Route("android/app/src/main/java/ro/atf/chess/android/MatchHistoryView.java", "docs/testing/README.md", "## Partidă și istoric", "ChessMatchTest și BoardSanity"),
            review("chess-core/src/main/java/ro/atf/chess/GameReview.java"),
            review("chess-core/src/main/java/ro/atf/chess/GameReviewTimeline.java"),
            review("chess-core/src/main/java/ro/atf/chess/GameReviewExplanation.java"),
            review("chess-core/src/main/java/ro/atf/chess/GameReviewCodec.java"),
            review("docs/board/game-review.md"),
            review("chess-core/src/main/java/ro/atf/chess/GameReviewLayout.java"),
            review("chess-core/src/main/java/ro/atf/chess/GameReviewGraphLayout.java"),
            review("atf-tests/src/test/java/ro/atf/chess/GameReviewTest.java"),
            review("atf-tests/src/test/java/ro/atf/chess/GameReviewTimelineTest.java"),
            review("atf-tests/src/test/java/ro/atf/chess/GameReviewLayoutTest.java"),
            review("atf-tests/src/test/java/ro/atf/chess/GameReviewGraphLayoutTest.java"),
            review("atf-tests/src/test/java/ro/atf/chess/GameReviewGovernanceTest.java"),
            review("chess-core/src/main/java/ro/atf/chess/GameReviewPolicy.java"),
            review("chess-core/src/main/java/ro/atf/chess/OpeningIndex.java"),
            review("chess-core/src/main/resources/game-review.yaml"),
            review("chess-core/src/main/resources/opening-book.tsv"),
            review("android/app/src/main/java/ro/atf/chess/android/GameReviewDialog.java"),
            review("android/app/src/main/java/ro/atf/chess/android/GameReviewWorkspace.java"),
            review("android/app/src/main/java/ro/atf/chess/android/AnalysisReplayDialog.java"),
            new Route("android/app/src/main/java/ro/atf/chess/android/AnalysisReplayDialog.java",
                    "docs/testing/README.md", "## Tablă de analiză",
                    "OpeningTheoryTest, GameReviewLayoutTest și BoardSanity -Distribution -AnalysisOnly -IncludeManualAnalysis"),
            new Route("android/app/src/main/java/ro/atf/chess/android/AnalysisReplayDialog.java",
                    "docs/testing/README.md", "## Redare comună pe ecran compact",
                    "GameReviewLayoutTest și BoardSanity -Distribution -ReplayCompactOnly"),
            review("android/app/src/androidTest/java/ro/atf/chess/android/BoardSanity.java"),
            games("chess-core/src/main/java/ro/atf/chess/MatchArchive.java"),
            games("chess-core/src/main/java/ro/atf/chess/GameReviewCodec.java"),
            games("chess-core/src/main/java/ro/atf/chess/MatchSlots.java"),
            games("chess-core/src/main/java/ro/atf/chess/MatchListEntry.java"),
            games("chess-core/src/main/java/ro/atf/chess/MatchStore.java"),
            games("android/app/src/main/java/ro/atf/chess/android/AndroidMatchPreferences.java"),
            games("android/app/src/main/java/ro/atf/chess/android/ChessProgressStore.java"),
            games("android/app/src/main/java/ro/atf/chess/android/MatchListActivity.java"),
            games("android/app/src/main/java/ro/atf/chess/android/MatchLabels.java"),
            games("android/app/src/main/res/layout/main_menu.xml"),
            games("android/app/src/main/res/layout/match_list.xml"),
            games("android/app/src/main/res/layout/match_list_row.xml"),
            games("android/app/src/main/res/layout/match_setup.xml"),
            games("android/app/src/main/res/drawable/match_date_badge.xml"),
            games("android/app/src/main/res/drawable/match_list_divider.xml"),
            manualAnalysis("chess-core/src/main/java/ro/atf/chess/AnalysisLine.java"),
            manualAnalysis("android/app/src/main/java/ro/atf/chess/android/AnalysisActivity.java"),
            manualAnalysis("android/app/src/main/java/ro/atf/chess/android/ChessActivity.java"),
            manualAnalysis("android/app/src/main/java/ro/atf/chess/android/MatchHistoryView.java"),
            matchHints("chess-core/src/main/java/ro/atf/chess/MatchHint.java"),
            matchHints("chess-core/src/main/java/ro/atf/chess/HintPreview.java"),
            matchHints("chess-core/src/main/java/ro/atf/chess/HintComparison.java"),
            matchHints("atf-tests/src/test/java/ro/atf/chess/HintPreviewTest.java"),
            matchHints("atf-tests/src/test/java/ro/atf/chess/HintComparisonTest.java"),
            matchHints("atf-tests/src/test/java/ro/atf/chess/AndroidReceiptTest.java"),
            ai("atf-tests/src/test/java/ro/atf/chess/MatchAiBenchmarkTest.java"),
            matchHints("android/app/src/main/java/ro/atf/chess/android/MatchAnalysisView.java"),
            matchHints("android/app/src/main/java/ro/atf/chess/android/HintPreviewDialog.java"),
            matchHints("android/app/src/main/res/values/hint_preview.xml"),
            matchHints("android/app/src/main/res/values-ro/hint_preview.xml"),
            matchHints("android/app/src/main/res/values/hint_preview_ids.xml"),
            anchor("atf-tests/src/test/resources/ai-anchor.yaml"),
            anchor("atf-tests/src/test/resources/ai-anchor-observations.yaml"),
            anchor("atf-tests/src/test/java/ro/atf/chess/PairedElo.java"),
            new Route("android/app/src/main/java/ro/atf/chess/android/BoardView.java", "docs/testing/README.md", "## Proba TalkBack", "QuestHintTest, BoardSanity și proba TalkBack"),
            openings("chess-core/src/main/java/ro/atf/chess/OpeningLesson.java"),
            openings("android/app/src/main/java/ro/atf/chess/android/OpeningActivity.java"),
            openings("docs/board/openings.md"),
            testChanges("docs/testing/test-changes.yaml"),
            testChanges("atf-tests/src/test/java/ro/atf/chess/TestChangeReview.java"),
            testChanges("atf-tests/src/test/java/ro/atf/chess/TestChangePolicy.java"),
            testChanges("atf-tests/src/test/java/ro/atf/chess/TestChangeProof.java"),
            testChanges("atf-tests/src/test/java/ro/atf/chess/SuiteGovernanceTest.java"),
            testChanges("release-tools/src/main/java/ro/atf/chess/release/GitTestChanges.java"),
            testChanges("release-tools/src/main/java/ro/atf/chess/release/TestChangeReceipt.java"),
            testChanges("release-tools/src/main/java/ro/atf/chess/release/ReleaseGate.java"),
            new Route("release-tools/src/main/java/ro/atf/chess/release/PromotionQualification.java", "docs/testing/ui-promotion.md", "## Politica domeniilor", "UiPromotionGateTest: diferențe revizuite, domenii lipsă, faze din alte execuții și control fără UI"),
            new Route("release-tools/src/main/java/ro/atf/chess/release/PromotionDocument.java", "docs/testing/ui-promotion.md", "## Contractul recepțiilor", "UiPromotionGateTest: schema strictă a cererii și recepțiile originale"),
            new Route("release-tools/src/main/java/ro/atf/chess/release/UiPromotionEvidence.java", "docs/testing/ui-promotion.md", "## Contractul recepțiilor", "UiPromotionGateTest: aserțiuni brute, capturi originale și raportul Extent randat"),
            new Route("release-tools/src/main/java/ro/atf/chess/release/ReleaseGate.java", "docs/testing/ui-promotion.md", "## Comenzi", "UiPromotionGateTest și calificarea cu ReleaseGate pe sursa revizuită"),
            new Route("release-tools/scripts/verify-authenticated-download.ps1", "docs/testing/ui-promotion.md", "## Comenzi", "UiPromotionGateTest: admiterea promovării înainte de descărcarea autentificată"),
            new Route("atf-tests/", "docs/testing/README.md", "## Suite JVM", "ChessJvmSuite și ChessGovernanceSuite"),
            new Route("atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java", "docs/release/README.md",
                    "## Excepție strictă pentru instalarea APK-ului exact", "DocumentationGovernanceTest și ReleaseGovernanceTest"),
            new Route("atf-tests/src/test/java/ro/atf/chess/ReleaseGovernanceTest.java", "docs/release/README.md",
                    "## Excepție strictă pentru instalarea APK-ului exact", "ReleaseGovernanceTest cu cazuri negative pentru commit, hash, autorizare și Extent"),
            new Route("release-tools/src/main/java/ro/atf/chess/release/ReleaseEvidence.java", "docs/release/README.md",
                    "## Excepție strictă pentru instalarea APK-ului exact", "ReleaseGovernanceTest și DocumentationGovernanceTest"),
            new Route("docs/release/README.md", "docs/release/README.md",
                    "## Excepție strictă pentru instalarea APK-ului exact", "DocumentationGovernanceTest și ReleaseGovernanceTest"),
            audit("atf-tests/src/test/java/ro/atf/chess/ExtentAudit.java"),
            new Route("atf-tests/src/test/java/ro/atf/chess/audit/", "atf-tests/README.md", "## Public audit API",
                    "AuditApiComponentTest, AuditBoundaryGovernanceTest și ExtentGovernanceTest", "## API-ul public de audit"),
            audit("atf-tests/src/test/java/ro/atf/chess/ExtentGovernanceTest.java"),
            audit("atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java"),
            matchHints("atf-tests/src/test/java/ro/atf/chess/AndroidSanityPublication.java"),
            matchHints("atf-tests/src/test/java/ro/atf/chess/ArchivedReleaseEvidence.java"),
            audit("scripts/run-android-sanity.ps1"),
            audit("docs/testing/README.md"),
            new Route("atf-tests/src/test/java/ro/atf/chess/DocumentationGovernanceTest.java", RELEASE.document(), RELEASE.heading(), RELEASE.check()),
            new Route("docs/testing/README.md", "docs/testing/README.md", "## Suite JVM", "ChessJvmSuite și ChessGovernanceSuite"),
            new Route("docs/README.md", "docs/README.md", "## Verificarea documentației", "DocumentationGovernanceTest și ReleaseGovernanceTest"),
            documentationRules("docs/governance/"),
            documentationRules("atf-tests/src/test/java/ro/atf/chess/suites/ChessDiagramGovernanceSuite.java"),
            documentationRules("atf-tests/README.md"),
            documentationRules("atf-tests/src/test/java/ro/atf/chess/governance/documentation/MarkdownVisualContract.java"),
            documentationRules("atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContract.java"),
            documentationRules("atf-tests/src/test/java/ro/atf/chess/governance/documentation/DiagramLegendContractTest.java"),
            documentationRules("atf-tests/src/test/java/ro/atf/chess/governance/documentation/MarkdownDiagramGovernanceTest.java"),
            documentationRules("atf-tests/src/test/java/ro/atf/chess/DocumentationRoutingTest.java"),
            new Route("docs/code-quality.md", "docs/code-quality.md", "## Guvernanță executabilă",
                    "SourceBoundaryGovernanceTest și DocumentationGovernanceTest", "## Guvernanță executabilă"),
            new Route("docs/testing/documentation-lifecycle.md", "docs/testing/documentation-lifecycle.md", "## Feedback lifecycle",
                    "FeedbackLifecycleTest, DocumentationGovernanceTest și DocumentationPairGovernanceTest", "## Ciclul feedbackului"),
            new Route("atf-tests/src/test/java/ro/atf/chess/FeedbackLifecycle.java", "docs/testing/documentation-lifecycle.md", "## Feedback lifecycle",
                    "FeedbackLifecycleTest: marcaje de închidere EN/RO, linii sursă, erori deschise și blocuri literale", "## Ciclul feedbackului"),
            new Route("atf-tests/src/test/java/ro/atf/chess/FeedbackLifecycleTest.java", "docs/testing/documentation-lifecycle.md", "## Feedback lifecycle",
                    "FeedbackLifecycleTest: marcaje de închidere EN/RO, linii sursă, erori deschise și blocuri literale", "## Ciclul feedbackului"),
            new Route("docs/architecture.md", "docs/architecture.md", "## Pe scurt", "DocumentationGovernanceTest, MarkdownDiagramGovernanceTest și DocumentationPairGovernanceTest"),
            new Route("docs/board/", "docs/testing/README.md", "## Motor și proiecție", "BoardPanelLayoutTest și QuestHintTest"),
            new Route("docs/feedback/", "docs/feedback/README.md", "# Feedback · Chess Lab",
                    "DocumentationGovernanceTest și revizuirea criteriilor deschise"),
            new Route("lib/", "lib/README.md", "## Proveniență", "ReleaseGovernanceTest"),
            new Route(".gitattributes", "lib/README.md", "## Proveniență", "PlatformLibraryProvenanceTest"),
            new Route("lib/library-provenance.json", "lib/README.md", "## Proveniență", "PlatformLibraryProvenanceTest"),
            new Route("release/", "docs/release/README.md", "## Ediția publicată în checkout-ul local", "PublishedReleaseArchiveTest și PublishedReleaseArchive verify"),
            new Route("release-tools/scripts/sync-published-release.ps1", "docs/release/README.md", "## Ediția publicată în checkout-ul local", "PublishedReleaseArchiveTest și PublishedReleaseArchive verify"),
            new Route("release-tools/src/main/java/ro/atf/chess/release/PublishedReleaseArchive.java", "docs/release/README.md",
                    "## Ediția publicată în checkout-ul local", "PublishedReleaseArchiveTest și PublishedReleaseArchive verify"),
            new Route("release-tools/pom.xml", "release-tools/README.md", "## Responsabilități", "ReleaseModuleLayoutTest și împachetarea JAR-ului de modul"),
            new Route("release-tools/scripts/", "release-tools/README.md", "## Responsabilități", "ReleaseModuleLayoutTest, SignedSourceReplayReceiptTest și ReleaseGovernanceTest"),
            new Route("release-tools/.atf-signing/", "docs/release/README.md", "## Identitatea de semnare și instalare curată", "ReleaseModuleLayoutTest și continuitatea identității de semnare"),
            new Route("docs/release/", RELEASE.document(), RELEASE.heading(), RELEASE.check()),
            new Route("release/", RELEASE.document(), RELEASE.heading(), RELEASE.check()),
            new Route("scripts/", RELEASE.document(), RELEASE.heading(), RELEASE.check()),
            new Route("release-tools/scripts/Initialize-J7Signing.ps1", "docs/release/README.md", "## Identitatea de semnare și instalare curată",
                    "ReleaseGovernanceTest și ReleaseGate signing-continuity"),
            new Route("release-tools/scripts/verify-signing-continuity.ps1", "docs/release/README.md", "## Identitatea de semnare și instalare curată",
                    "ReleaseGovernanceTest și ReleaseGate signing-continuity"),
            new Route("scripts/verify-tactics.cjs", "docs/board/quest-curation.md", "## Antrenament tactic și lot de verificare",
                    "verify-tactics.cjs și chess.js 1.4.0"),
            new Route("pom.xml", RELEASE.document(), RELEASE.heading(), RELEASE.check()),
            new Route("README.md", RELEASE.document(), RELEASE.heading(), RELEASE.check()), RELEASE);

    private ReleaseRag() { }

    private static boolean hardFamily(String path) {
        return HARD_PATHS.contains(path) || path.startsWith("chess-core/src/main/java/ro/atf/chess/Hard")
                || path.startsWith("chess-core/src/main/resources/hard-");
    }

    private static Route geometry(String path) {
        return new Route(path, "docs/testing/README.md", "### Geometria comună a tablei",
                "HintArrowTest, BoardPanelLayoutTest, MatchAnalysisParityTest, ChessWebBoardSizingTest. Profil compact RO/EN la 130% pe Android și în MCP");
    }

    private static Route uiMenus(String path) {
        return new Route(path, "docs/testing/README.md", "### Paritatea meniurilor și indiciilor",
                "ChessWebShellTest, ChessWebOptionsMenuTest și verificare în MCP pe profil compact RO/EN la 130%");
    }

    private static Route hintPresentation(String path) {
        return new Route(path, "docs/testing/README.md", "### Paritatea meniurilor și indiciilor",
                "HintReplayPresentationTest, HintPreviewTest, GameReviewLayoutTest și verificare Android pe profil compact RO/EN la 130%");
    }

    private static Route webStockfish(String path) {
        return new Route(path, "web/stockfish.md", "## Verificare",
                "ChessWebStockfishTransportTest, node --test web/tests/stockfish*.test.mjs cu WASM-ul fixat și verificare separată a randării în Browser MCP");
    }

    private static Route testChanges(String path) {
        return new Route(path, "docs/testing/README.md", "## Schimbarea testelor față de o bază Git",
                "TestChangeReview cu baza Git explicită și ReleaseGate preflight");
    }

    private static Route questProgress(String path) {
        return new Route(path, "docs/testing/README.md", "## Progresul problemelor",
                "QuestStoreTest, AndroidReceiptTest și BoardSanity după repornire");
    }

    private static Route documentationRules(String path) {
        return new Route(path, "docs/governance/README.md", "## Documentation Checks",
                "DiagramLegendContractTest, MarkdownDiagramGovernanceTest, DocumentationRoutingTest și DocumentationGovernanceTest",
                "## Verificarea documentației");
    }

    private static Route audit(String path) {
        return new Route(path, "docs/testing/README.md", "## Raportare Extent", "ExtentGovernanceTest");
    }

    private static Route ai(String path) {
        return new Route(path, "docs/board/ai-quality.md", "## Control la fiecare schimbare",
                "HardQuestTransferBenchmarkTest, RookEndgameHistoryTest și ChessBenchmarkSuite: Stockfish și liga offline");
    }

    private static Route adaptive(String path) {
        return new Route(path, "docs/testing/README.md", "### Buget adaptiv Hard",
                "HardAdaptivePolicyTest, AiOpeningRegressionTest, MatchSetupTest și RookEndgameHistoryTest");
    }

    private static Route openings(String path) {
        return new Route(path, "docs/testing/README.md", "## Deschideri", "OpeningLessonTest și BoardSanity -IncludeOpenings");
    }

    private static Route tacticalHoldout(String path) {
        return new Route(path, "docs/board/quest-curation.md", "## Antrenament tactic și lot de verificare",
                "QuestCatalogTest, TacticsCatalogTest și HardQuestTransferBenchmarkTest");
    }

    private static Route review(String path) {
        return new Route(path, "docs/testing/README.md", "## Partidă și istoric",
                "GameReviewTest, GameReviewTimelineTest, GameReviewLayoutTest, GameReviewGraphLayoutTest, GameReviewGovernanceTest, MatchStoreTest și BoardSanity -Distribution -GameReviewOnly");
    }

    private static Route manualAnalysis(String path) {
        return new Route(path, "docs/testing/README.md", "## Tablă de analiză",
                "AnalysisLineTest, MainMenuLayoutTest și BoardSanity -ManualAnalysisOnly");
    }

    private static Route matchHints(String path) {
        return new Route(path, "docs/testing/README.md", "## Partidă și istoric",
                "MatchHintTest, HintPreviewTest, HintComparisonTest, AndroidReceiptTest și BoardSanity -AnalysisOnly -IncludeManualAnalysis");
    }

    private static Route anchor(String path) {
        return new Route(path, "docs/board/ai-quality.md", "### Rezultatele ancorei externe",
                "AiAnchorBenchmarkTest și GameReviewGovernanceTest");
    }

    private static Route games(String path) {
        return new Route(path, "docs/testing/README.md", "## Partidă și istoric",
                "MatchListEntryTest, MatchStoreTest, MatchArchiveTest, MatchSlotsTest, MainMenuLayoutTest și BoardSanity -MatchMenusOnly");
    }

    public static List<Citation> retrieve(Path root, List<String> changedPaths) throws IOException {
        return inspect(root, changedPaths).citations();
    }

    public static Inventory inspect(Path root, List<String> changedPaths) throws IOException {
        var paths = changedPaths.stream().map(path -> path.replace('\\', '/')).distinct().toList();
        var covered = new java.util.HashSet<String>();
        var result = new ArrayList<Citation>();
        var documents = new HashMap<String, Guidance>();
        for (var route : Stream.concat(HARD_ROUTES.stream(), ROUTES.stream()).toList()) {
            var matches = paths.stream().filter(route::matches).toList();
            if (route == CORE) matches = matches.stream().filter(path -> !hardFamily(path)).toList();
            if (matches.isEmpty()) continue;
            covered.addAll(matches);
            var document = documents.get(route.document());
            if (document == null) {
                document = Guidance.read(root.resolve(route.document()));
                documents.put(route.document(), document);
            }
            String heading = route.resolveHeading(document.lines());
            int line = document.lines().indexOf(heading) + 1;
            if (line == 0) throw new IOException("Lipsește ancora citării: " + route.document() + " " + heading);
            var citation = new Citation(route.document(), line, heading, document.sha256(), route.check());
            if (!result.contains(citation)) result.add(citation);
        }
        return new Inventory(result, paths.stream().filter(covered::contains).toList(),
                paths.stream().filter(path -> !covered.contains(path)).toList());
    }

    private record Guidance(List<String> lines, String sha256) {
        static Guidance read(Path path) throws IOException {
            String source = Files.readString(path, StandardCharsets.UTF_8).replace("\r\n", "\n");
            try {
                byte[] bytes = source.getBytes(StandardCharsets.UTF_8);
                String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
                return new Guidance(source.lines().toList(), hash);
            } catch (NoSuchAlgorithmException impossible) {
                throw new IllegalStateException(impossible);
            }
        }
    }

    /** CLI bytes are UTF-8 even when the host JVM console defaults to a legacy Windows codepage. */
    public static void main(String[] args) throws IOException {
        var output = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        var errors = new PrintWriter(System.err, true, StandardCharsets.UTF_8);
        try {
            print(args, output);
            if (output.checkError()) throw new IOException("Ieșirea RAG nu a putut fi scrisă în UTF-8");
        } catch (IOException | RuntimeException failure) {
            failure.printStackTrace(errors);
            errors.flush();
            System.exit(2);
        }
    }

    private static void print(String[] args, PrintWriter output) throws IOException {
        if (args.length < 2) throw new IllegalArgumentException("Utilizare: ReleaseRag <source-root> <changed-path>...");
        Path sourceRoot = ReleaseWorkspace.locate(Path.of(args[0])).root();
        var inventory = inspect(sourceRoot, List.of(args).subList(1, args.length));
        var citations = inventory.citations();
        output.println("ADVISORY_ONLY | Calificarea și publicarea au starea NOT_RUN.");
        if (inventory.documentationPairRequired()) {
            output.println("DOC_PAIR | main EN / main_RO RO. Vezi docs/release/README.md (Documentație bilingvă).");
            output.println("  Rulează ReleaseGate documentation-pair <Git root> <EN ref> <RO ref> pentru cele două revizii candidate, apoi verifică fidelitatea traducerii.");
        }
        if (citations.isEmpty()) output.println("NO_MATCH | Revizuiește căile modificate împreună cu responsabilul release-ului.");
        inventory.covered().forEach(path -> output.println("COVERED | " + path));
        inventory.needsReview().forEach(path -> output.println("NEEDS_REVIEW | " + path));
        for (var item : citations) {
            output.printf("%s:%d %s%n  SHA-256 %s%n  Verifică %s%n", item.path(), item.line(), item.heading(), item.sha256(), item.check());
            if (item.path().equals(RELEASE.document()) && item.heading().equals(RELEASE.heading())) {
                for (String step : workflow(sourceRoot)) output.println(step);
            }
        }
    }

    public static List<String> workflow(Path root) throws IOException {
        var lines = Files.readAllLines(root.resolve(RELEASE.document()), StandardCharsets.UTF_8);
        int start = lines.indexOf(RELEASE.heading());
        if (start < 0) throw new IOException("Lipsește ancora fluxului de release");
        var steps = new ArrayList<String>();
        for (int index = start + 1; index < lines.size() && !lines.get(index).startsWith("## "); index++) {
            String line = lines.get(index);
            if (line.matches("[0-9]+\\. .+")) steps.add(line);
        }
        return List.copyOf(steps);
    }
}
