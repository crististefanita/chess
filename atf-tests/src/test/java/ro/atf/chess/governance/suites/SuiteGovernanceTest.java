package ro.atf.chess.governance.suites;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.android.evidence.AndroidSanityPublication;
import ro.atf.chess.android.evidence.TalkBackPublication;
import ro.atf.chess.engine.coaching.evidence.HardHintStudyBenchmarkTest;
import ro.atf.chess.engine.coaching.evidence.HintAuditSessionTest;
import ro.atf.chess.engine.hard.league.HardLeagueAuditTest;
import ro.atf.chess.engine.hard.learning.LearningArchiveBenchmarkTest;
import ro.atf.chess.engine.hard.puzzle.HardPuzzleStudyBenchmarkTest;
import ro.atf.chess.release.changes.TestChangeReview;
import ro.atf.chess.release.rag.RagLangGraphPilotAudit;
import ro.atf.chess.review.learning.LearningPostgameBenchmarkTest;
import ro.atf.chess.web.evidence.ChessWebBotPublication;
import ro.atf.chess.web.evidence.ChessWebGamePublication;
import ro.atf.chess.web.evidence.ChessWebLedgerPublication;
import ro.atf.chess.web.evidence.match.ChessWebMatchAnalysisPublication;
import ro.atf.chess.web.evidence.match.ChessWebMatchListPlaywrightE2e;
import ro.atf.chess.web.evidence.parity.ChessWebParityPublication;
import ro.atf.chess.web.evidence.review.ChessWebArchiveContinuationPublication;
import ro.atf.chess.web.evidence.review.ChessWebArchiveReviewsPublication;
import ro.atf.chess.web.evidence.review.ChessWebReviewAccessibilityPublication;
import ro.atf.chess.web.evidence.review.ChessWebReviewFocusPublication;
import ro.atf.chess.web.evidence.review.ChessWebReviewGraphPublication;
import ro.atf.chess.web.evidence.review.ChessWebReviewPublication;
import ro.atf.chess.web.evidence.study.ChessWebOpeningLandscapePlaywrightE2e;
import ro.atf.chess.web.evidence.study.ChessWebStudyPublication;
import ro.atf.chess.web.stockfish.ChessWebStockfishPlaywrightE2e;
import atf.testkit.AtfComponentTest;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.platform.engine.discovery.ClassNameFilter;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.EngineFilter;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import ro.atf.chess.suites.ChessBenchmarkSuite;
import ro.atf.chess.suites.ChessComponentSuite;
import ro.atf.chess.suites.ChessGovernanceSuite;
import ro.atf.chess.suites.ChessJvmSuite;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectPackage;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
public class SuiteGovernanceTest {
    @Test void everyJvmTestHasExactlyOnePrimarySuiteAndAnExtentAudit(Checks check) {
        var launcher = LauncherFactory.create();
        var all = launcher.discover(LauncherDiscoveryRequestBuilder.request()
                .selectors(selectPackage("ro.atf.chess"))
                .filters(EngineFilter.includeEngines("junit-jupiter"), ClassNameFilter.includeClassNamePatterns("^[^$]+$"))
                .build());
        var expected = new TreeSet<String>();
        var unaudited = new TreeSet<String>();
        var wronglyTagged = new TreeSet<String>();
        var nativePublishers = new TreeSet<String>();
        var browserPublishers = new TreeSet<String>();
        var explicitReview = new TreeSet<String>();
        var advisoryAudits = new TreeSet<String>();
        var webPublishers = new TreeSet<String>();
        for (var method : methods(all)) {
            var source = (MethodSource) method.getSource().orElseThrow();
            var tags = method.getTags().stream().map(tag -> tag.getName()).collect(Collectors.toSet());
            if (tags.contains("test-change-review")) {
                explicitReview.add(source.getClassName());
                check.same("Explicit Git reviews carry the Extent audit", true, source.getJavaClass().isAnnotationPresent(ExtendWith.class));
                continue;
            }
            if (tags.contains("native-evidence")) {
                nativePublishers.add(source.getClassName());
                if (tags.stream().anyMatch(Set.of("component", "web-parity", "web-evidence")::contains)) wronglyTagged.add(name(source));
                continue;
            }
            if (tags.contains("web-evidence")) {
                browserPublishers.add(source.getClassName());
                if (tags.contains("component") || tags.contains("web-parity")) wronglyTagged.add(name(source));
                continue;
            }

            var extensions = source.getJavaClass().getAnnotationsByType(ExtendWith.class);
            if (Arrays.stream(extensions).flatMap(annotation -> Arrays.stream(annotation.value())).noneMatch(ro.atf.chess.audit.ExtentAudit.class::isAssignableFrom)) {
                unaudited.add(name(source));
            }
            if (tags.contains("advisory-evidence")) {
                advisoryAudits.add(source.getClassName());
                if (tags.stream().anyMatch(Set.of("component", "governance", "benchmark", "web-parity")::contains)) {
                    wronglyTagged.add(name(source));
                }
                continue;
            }
            if (tags.contains("web-parity")) {
                webPublishers.add(source.getClassName());
                if (tags.contains("component")) wronglyTagged.add(name(source));
                continue;
            }
            expected.add(name(source));
            if (!tags.contains("component") || tags.containsAll(Set.of("governance", "benchmark"))) wronglyTagged.add(name(source));
        }
        check.same("Native publishers keep a separate entry point", Set.of(AndroidSanityPublication.class.getName(), TalkBackPublication.class.getName()),
                nativePublishers);
        check.same("The Git review is selected only with an explicit base", Set.of(TestChangeReview.class.getName()), explicitReview);
        check.same("The advisory audit has exactly one separately selected owner",
                Set.of(RagLangGraphPilotAudit.class.getName()), advisoryAudits);
        var pilotGate = RagLangGraphPilotAudit.class.getAnnotation(EnabledIfSystemProperty.class);
        check.same("LangGraph audit requires the explicit external runtime property", "chess.langgraph.dir", gate(pilotGate));
        check.same("LangGraph audit requires a nonempty external runtime value", ".+", pilotGate.matches());
        check.same("Web artifact parity proofs have an explicit entry point",
                Set.of(ChessWebParityPublication.class.getName()), webPublishers);
        check.same("Browser publishers require explicit driver receipts",
                Set.of(ChessWebReviewPublication.class.getName(), ChessWebGamePublication.class.getName(),
                        ChessWebBotPublication.class.getName(), ChessWebLedgerPublication.class.getName(),
                        ChessWebMatchListPlaywrightE2e.class.getName(),
                        ChessWebStockfishPlaywrightE2e.class.getName(),
                        ChessWebOpeningLandscapePlaywrightE2e.class.getName(),
                        ChessWebArchiveReviewsPublication.class.getName(), ChessWebArchiveContinuationPublication.class.getName(),
                        ChessWebReviewGraphPublication.class.getName(), ChessWebReviewFocusPublication.class.getName(),
                        ChessWebReviewAccessibilityPublication.class.getName(), ChessWebStudyPublication.class.getName(),
                        ChessWebMatchAnalysisPublication.class.getName()), browserPublishers);
        check.same("The discovered component inventory is nonempty", true, !expected.isEmpty());
        check.same("All JVM methods have a valid test layer", Set.of(), wronglyTagged);
        check.same("All JVM methods attach the Extent audit", Set.of(), unaudited);

        var memberships = new TreeMap<String, Integer>();
        for (Class<?> suite : List.of(ChessComponentSuite.class, ChessGovernanceSuite.class, ChessBenchmarkSuite.class)) {
            var tests = selection(suite);
            check.same(suite.getSimpleName() + " discovers tests", true, !tests.isEmpty());
            tests.forEach(test -> memberships.merge(test, 1, Integer::sum));
        }
        check.same("The primary suites cover the independent discovery inventory", expected, memberships.keySet());
        check.same("Each method belongs to one primary suite", List.of(),
                memberships.entrySet().stream().filter(entry -> entry.getValue() != 1).toList());
        var defaultMethods = new TreeSet<String>(selection(ChessComponentSuite.class));
        defaultMethods.addAll(selection(ChessGovernanceSuite.class));
        check.same("The default Maven suite contains ordinary components and governance only",
                List.copyOf(defaultMethods), selection(ChessJvmSuite.class));
        var sharedGovernance = selection(ro.atf.chess.suites.rag.ChessGovernanceAfterRagSuite.class);
        var fullGovernance = selection(ChessGovernanceSuite.class);
        var sharedClass = "ro.atf.chess.governance.documentation.DocumentationGovernanceTest#";
        var standaloneMethods = fullGovernance.stream().filter(name -> name.startsWith(sharedClass)).toList();
        check.same("The reuse pilot has one nonempty native test class", true, !standaloneMethods.isEmpty());
        check.same("The pilot supplement excludes exactly the shared class from ordinary governance",
                fullGovernance.stream().filter(name -> !name.startsWith(sharedClass)).toList(), sharedGovernance);
        var focused = selection(ro.atf.chess.suites.ChessDiagramGovernanceSuite.class);
        check.same("The focused diagram suite is a subset of its sole primary governance suite", focused,
                selection(ChessGovernanceSuite.class).stream().filter(focused::contains).toList());
        check.same("The focused selection retains exactly the moved methods", 12, focused.size());
        var benchmarkMethods = new TreeSet<String>(selection(ChessBenchmarkSuite.class));
        check.same("Evidence-backed benchmarks stay out of the default Maven run", List.of(),
                selection(ChessJvmSuite.class).stream().filter(benchmarkMethods::contains).toList());
        check.same("Hard hint receipts gate on their external output directory", "chess.hardHintStudy.output",
                gate(HardHintStudyBenchmarkTest.class.getAnnotation(EnabledIfSystemProperty.class)));
        check.same("Hard puzzle receipts gate on their external output directory", "chess.puzzleStudy.output",
                gate(HardPuzzleStudyBenchmarkTest.class.getAnnotation(EnabledIfSystemProperty.class)));
        check.same("Learning archive receipts gate on their external output directory", "chess.learning.output",
                gate(LearningArchiveBenchmarkTest.class.getAnnotation(EnabledIfSystemProperty.class)));
        check.same("Postgame receipts gate on their external output directory", "chess.learning.output",
                gate(LearningPostgameBenchmarkTest.class.getAnnotation(EnabledIfSystemProperty.class)));
        check.same("Hard league publication is method-gated on its receipt directory", "chess.hardLeague.output",
                gate(method(HardLeagueAuditTest.class, "publishesEveryNativeMoveAndThePairedHardRating")
                        .getAnnotation(EnabledIfSystemProperty.class)));
        check.same("Hint-audit collection is method-gated on its output directory", "chess.hintAudit.output",
                gate(method(HintAuditSessionTest.class, "collectsShortRankedPathsAndAnIdenticalPositionBudgetGrid")
                        .getAnnotation(EnabledIfSystemProperty.class)));
    }

    private static List<String> selection(Class<?> suite) {
        var plan = LauncherFactory.create().discover(LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass(suite)).filters(EngineFilter.includeEngines("junit-platform-suite")).build());
        return methods(plan).stream().map(test -> name((MethodSource) test.getSource().orElseThrow())).sorted().toList();
    }

    private static String gate(EnabledIfSystemProperty condition) {
        return condition == null ? "" : condition.named();
    }

    private static java.lang.reflect.Method method(Class<?> type, String name) {
        return Arrays.stream(type.getDeclaredMethods()).filter(candidate -> candidate.getName().equals(name))
                .findFirst().orElseThrow();
    }

    private static List<TestIdentifier> methods(TestPlan plan) {
        return plan.getRoots().stream().flatMap(root -> plan.getDescendants(root).stream())
                .filter(node -> node.getSource().filter(MethodSource.class::isInstance).isPresent()).toList();
    }

    private static String name(MethodSource source) {
        return source.getClassName() + "#" + source.getMethodName() + "(" + source.getMethodParameterTypes() + ")";
    }
}
