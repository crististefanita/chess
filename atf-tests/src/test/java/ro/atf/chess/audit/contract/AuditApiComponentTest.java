package ro.atf.chess.audit.contract;

import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.suites.ChessDiagramGovernanceSuite;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

/** A foreign-package consumer: no root-package helper or game type is accessible here. */
@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class AuditApiComponentTest {
    @Test void recordsComparisonsRejectionsAndOriginalVerdicts(Checks check) {
        var actual = new Checks();
        check.same("Compatibility names cannot replace the recording operations", List.of(),
                java.util.Arrays.stream(Checks.class.getDeclaredMethods())
                        .filter(m -> java.lang.reflect.Modifier.isPublic(m.getModifiers()) && !java.lang.reflect.Modifier.isFinal(m.getModifiers()))
                        .map(java.lang.reflect.Method::getName).toList());
        actual.same("Value", 7, 7);
        actual.rejects("Expected rejection", IllegalStateException.class, () -> { throw new IllegalStateException("original"); });
        actual.observed("Native observation", "expected", "actual", true);
        check.rejects("A failed observed verdict still fails the test", AssertionError.class,
                () -> actual.observed("Failed observation", "one", "two", false));
        check.same("Every verdict remains recorded", List.of(true, true, true, false),
                actual.rows().stream().map(row -> row.passed()).toList());
        check.same("Recorded observed values are not reinterpreted", "two", actual.rows().getLast().actual());
        check.same("Earlier successful rows do not hide the failure", true, actual.failedSince(0));
    }

    @Test void snapshotsAreReadOnlyAndOriginalEvidenceRetainsItsBound(Checks check) {
        var actual = new Checks();
        actual.same("First", 1, 1);
        var rows = actual.rows();
        actual.same("Second", 2, 2);
        check.same("The earlier snapshot does not grow", 1, rows.size());
        check.rejects("A caller cannot clear the assertion record", UnsupportedOperationException.class, rows::clear);
        String original = "BEGIN_" + "x".repeat(40000) + "_END";
        actual.evidence("Raw evidence", original);
        check.same("Original evidence is not an assertion preview", original, actual.evidence().getFirst().content());
        check.rejects("Evidence remains immutable", UnsupportedOperationException.class, () -> actual.evidence().clear());
        check.rejects("The original size limit is retained", IllegalArgumentException.class,
                () -> actual.evidence("Oversized", "x".repeat(8 * 1_048_576 + 1)));
        check.same("Rejected evidence was not appended", 1, actual.evidence().size());
    }

    @Test void publicExtensionRetainsRealPhasesAndRejectsFalsePass(@TempDir Path folder, Checks check) throws IOException {
        Path report = folder.resolve("public-api.html");
        var listener = new SummaryGeneratingListener();
        LauncherFactory.create().execute(LauncherDiscoveryRequestBuilder.request().selectors(selectClass(ApiProbe.class))
                .configurationParameter("chess.extent", report.toString()).build(), listener);
        var summary = listener.getSummary();
        check.same("Every selected probe executes", 4L, summary.getTestsStartedCount());
        check.same("Only the actual successful comparison passes", 1L, summary.getTestsSucceededCount());
        check.same("Missing, failed and caught comparisons fail", 3L, summary.getTestsFailedCount());
        var html = Jsoup.parse(report.toFile(), "UTF-8");
        for (String name : List.of("onlyEvidence", "fails", "swallowed")) {
            var scenario = html.select("a.node").stream().filter(n -> n.text().startsWith(name + "("))
                    .findFirst().orElseThrow().closest(".card");
            check.same("False PASS is rejected: " + name, "Fail", scenario.selectFirst(".card-header .log").text());
        }
        var success = html.select("a.node").stream().filter(n -> n.text().startsWith("recordsValues("))
                .findFirst().orElseThrow().closest(".card");
        check.same("All actual lifecycle phases remain visible", List.of("SETUP", "TEST BODY", "TEARDOWN"),
                success.select("a.node").eachText().stream().filter(List.of("SETUP", "TEST BODY", "TEARDOWN")::contains).toList());
        check.same("Expected, actual and verdict survive publication", true,
                success.select(".atf-ui-assertions").text().contains("Public body 7 7 ✅"));
        check.same("Original raw evidence is retained", true, success.text().contains("PUBLIC_RAW_END"));
    }

    @Test void focusedGovernanceSuiteRunsAllMovedMethods(@TempDir Path folder, Checks check) throws IOException {
        Path report = folder.resolve("diagram-suite.html");
        var listener = new SummaryGeneratingListener();
        LauncherFactory.create().execute(LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass(ChessDiagramGovernanceSuite.class))
                .configurationParameter("chess.extent", report.toString()).build(), listener);
        check.same("The extracted suite preserves all twelve original methods", 12L, listener.getSummary().getTestsSucceededCount());
        check.same("The extracted suite has no hidden skip", 0L, listener.getSummary().getTestsSkippedCount());
        check.same("The extracted suite has no failure", 0L, listener.getSummary().getTotalFailureCount());
        var html = Files.readString(report);
        check.same("The effective suite owner is visible", true, html.contains("ChessDiagramGovernanceSuite"));
        check.same("The real assertion table remains in Extent", true, html.contains("atf-ui-assertions"));
    }

    @ExtendWith(ExtentAudit.class)
    static class ApiProbe {
        @BeforeEach void setup(Checks check) { check.same("Public setup", 3, 3); }

        @AfterEach void teardown(Checks check) { check.same("Public teardown", 5, 5); }

        @Test void recordsValues(Checks check) {
            check.same("Public body", 7, 7);
            check.evidence("Original", "PUBLIC_RAW_END");
        }

        @Test void onlyEvidence(Checks check) { check.evidence("No assertion", "Observation only"); }

        @Test void fails(Checks check) { check.same("Failed body", 1, 2); }

        @Test void swallowed(Checks check) {
            try { check.same("Caught body", 1, 2); } catch (AssertionError expected) { /* deliberate negative */ }
        }
    }
}
