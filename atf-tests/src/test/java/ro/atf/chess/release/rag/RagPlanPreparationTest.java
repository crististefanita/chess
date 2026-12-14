package ro.atf.chess.release.rag;

import ro.atf.chess.release.GitTestChanges;
import ro.atf.chess.release.ReleaseEvidence;
import ro.atf.chess.release.PromotionDocument;
import static org.junit.jupiter.api.Assertions.assertThrows;

import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.yaml.snakeyaml.Yaml;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class RagPlanPreparationTest {
    private static final String RUN = "a".repeat(32);
    private static final List<String> SUITES = List.of("ro.atf.chess.governance.audit.ExtentGovernanceTest",
            "ro.atf.chess.governance.documentation.DocumentationGovernanceTest", "ro.atf.chess.qa.ReleaseGovernanceTest");

    @TempDir static Path checkout;
    @TempDir static Path reference;
    @TempDir Path evidence;
    private static String base;
    private static String head;
    private static Path candidate;
    private static Path frozen;

    @BeforeAll static void reviewedDiff() throws IOException {
        write(checkout.resolve("pom.xml"), "<project/>");
        write(checkout.resolve("release-tools/pom.xml"), "<project/>");
        write(checkout.resolve("artifacts/releases/index.json"), "{}");
        write(checkout.resolve("chess-core/.keep"), "");
        String workflow = RagEditionText.wording(RagRouteCatalog.Topic.RELEASE_WORKFLOW).heading();
        write(checkout.resolve("docs/release/README.md"), "# Release\n\n" + workflow + "\n\n1. Review evidence.\n");
        String extent = RagEditionText.wording(RagRouteCatalog.Topic.EXTENT).heading();
        String jvm = RagEditionText.wording(RagRouteCatalog.Topic.JVM_SUITES).heading();
        Path testing = checkout.resolve("docs/testing/README.md");
        write(testing, "# Testing\n\n" + extent + "\n\n" + jvm + "\n");
        for (String suite : SUITES) {
            int split = suite.lastIndexOf('.');
            write(sourceFile(checkout, suite),
                    "package " + suite.substring(0, split) + ";\nclass " + suite.substring(split + 1) + " {}\n");
        }
        write(checkout.resolve("README.md"), "# Baseline\n");
        GitTestChanges.command(checkout, "init", "--quiet");
        base = commit(checkout, "Reviewed baseline");
        write(checkout.resolve("README.md"), "# Candidate\n");
        Files.writeString(testing, Files.readString(testing) + "\nReview changed tests.\n");
        write(checkout.resolve("unclaimed.md"), "# Review this path\n");
        head = commit(checkout, "Candidate source");
        candidate = reference.resolve("build-artifact.json");
        writeCandidate(candidate, head);
        frozen = reference.resolve("plan.yaml");
        RagEvidenceReview.prepare(checkout, candidate, base, RUN, frozen);
    }

    @Test void cliDerivesTheSamePlanAndKeepsSeparateGuidanceVisible(Checks check) throws IOException {
        Path plan = evidence.resolve("plan.yaml");
        String output = cli("--plan", checkout.toString(), candidate.toString(), base, RUN, plan.toString());
        check.same("The same source and run reproduce the exact plan bytes", -1L, Files.mismatch(frozen, plan));
        check.same("The exact plan keeps catalog order and uses the tracked package", SUITES, PromotionDocument.read(plan).get("checks"));
        check.same("The CLI exposes the exact selector and digest used by the execution",
                true, output.contains("JVM_SELECTOR | " + String.join(",", SUITES))
                        && output.contains("planSha256=" + ReleaseEvidence.digest(plan)));
        check.same("Unmapped paths and suite entry points remain visible for review", true,
                output.contains("NEEDS_REVIEW | unclaimed.md") && output.contains("SEPARATE_CHECK | ChessJvmSuite"));
        check.same("Preparing a plan makes no execution or qualification claim", true,
                output.contains("ADVISORY_ONLY") && output.contains("OTHER_GUIDANCE | NOT_OBSERVED")
                        && !output.contains("RECEIPT_MATCHED") && !output.contains("QUALIFIED"));
        rejected(check, "An existing plan stays intact", "output already exists",
                () -> RagEvidenceReview.prepare(checkout, candidate, base, RUN, plan));
        check.same("Rejected overwrite preserves the original bytes", -1L, Files.mismatch(frozen, plan));
    }

    @Test void indexesOriginalFilesAndReplaysThroughTheExistingVerifier(Checks check) throws IOException {
        Path index = evidence.resolve("index.yaml");
        writeReceipts(frozen, SUITES, RUN);
        var originals = new ArrayList<String>();
        for (String suite : SUITES) originals.add(ReleaseEvidence.digest(receipt(suite)));
        String output = cli("--index", checkout.toString(), candidate.toString(), frozen.toString(), index.toString());
        var observed = RagEvidenceReview.verify(checkout, candidate, frozen, index);
        check.same("All receipts pass independently in planned order", SUITES, observed.receipts().stream()
                .map(RagEvidenceReview.Receipt::suite).toList());
        for (int position = 0; position < SUITES.size(); position++) {
            var entry = observed.receipts().get(position);
            check.same("The index and the preserved original XML agree for " + entry.suite(),
                    List.of(originals.get(position), originals.get(position)),
                    List.of(entry.sha256(), ReleaseEvidence.digest(receipt(entry.suite()))));
        }
        check.same("Indexing reports observations under advisory authority", true, output.contains("INDEX_WRITTEN")
                && output.contains("ADVISORY_ONLY") && !output.contains("QUALIFIED"));
        String hash = ReleaseEvidence.digest(index);
        rejected(check, "An existing index stays intact", "output already exists",
                () -> RagEvidenceReview.index(checkout, candidate, frozen, index));
        check.same("Rejected overwrite preserves the index", hash, ReleaseEvidence.digest(index));
    }

    @Test void refusesStaleSourcesAndOutputInsideTheCheckout(Checks check) throws IOException {
        Path plan = evidence.resolve("plan.yaml");
        Path stale = evidence.resolve("stale.json");
        writeCandidate(stale, base);
        rejected(check, "A genuine ancestor receipt cannot stand in for the candidate", "clean candidate source",
                () -> RagEvidenceReview.prepare(checkout, stale, base, RUN, plan));
        rejected(check, "Planning cannot place evidence inside the reviewed checkout", "outside the reviewed checkout",
                () -> RagEvidenceReview.prepare(checkout, candidate, base, RUN, checkout.resolve("plan.yaml")));
        rejected(check, "A malformed run ID cannot name a plan", "32-character execution ID",
                () -> RagEvidenceReview.prepare(checkout, candidate, base, "invalid", plan));
        Path drift = checkout.resolve("untracked-review-note.md");
        write(drift, "Review drift\n");
        try {
            rejected(check, "Unreviewed source changes block generation", "clean candidate source",
                    () -> RagEvidenceReview.prepare(checkout, candidate, base, RUN, plan));
        } finally {
            Files.delete(drift);
        }
        check.same("Invalid entry points leave no output file", false, Files.exists(plan) || Files.exists(checkout.resolve("plan.yaml")));
    }

    @Test void refusesAnIncompleteOrPollutedOriginalReceiptDirectory(Checks check) throws IOException {
        Path index = evidence.resolve("index.yaml");
        writeReceipts(frozen, SUITES.subList(0, 2), RUN);
        rejected(check, "A missing planned XML blocks indexing", "missing=[TEST-ro.atf.chess.qa.ReleaseGovernanceTest.xml]",
                () -> RagEvidenceReview.index(checkout, candidate, frozen, index));
        writeReceipts(frozen, SUITES, RUN);
        write(evidence.resolve("TEST-ro.atf.chess.UnrelatedTest.xml"), "<testsuite/>");
        rejected(check, "An extra XML cannot disappear from the inventory", "unexpected=[TEST-ro.atf.chess.UnrelatedTest.xml]",
                () -> RagEvidenceReview.index(checkout, candidate, frozen, index));
        rejected(check, "An index cannot present itself as an original receipt", "cannot use a Surefire XML name",
                () -> RagEvidenceReview.index(checkout, candidate, frozen, evidence.resolve("TEST-index.xml")));
        check.same("Inventory failures leave no index", false, Files.exists(index));
    }

    @Test void refusesASubstitutedReceiptAndAFilteredExecution(Checks check) throws IOException {
        Path index = evidence.resolve("index.yaml");
        writeReceipts(frozen, SUITES, "e".repeat(32));
        rejected(check, "A foreign execution cannot be indexed even with valid XML", "another source or run",
                () -> RagEvidenceReview.index(checkout, candidate, frozen, index));
        writeReceipts(frozen, SUITES, RUN);
        Path file = receipt(SUITES.getFirst());
        Files.writeString(file, Files.readString(file).replace("value=\"" + String.join(",", SUITES) + "\"",
                "value=\"" + SUITES.getFirst() + "#verified\""));
        rejected(check, "One method cannot replace the planned class roster", "whole planned suite list",
                () -> RagEvidenceReview.index(checkout, candidate, frozen, index));
        check.same("A substituted receipt never yields an index", false, Files.exists(index));
    }

    @Test void refusesASmallerGeneratedPlanEvenWhenItsOwnReceiptsAgree(Checks check) throws IOException {
        Path plan = evidence.resolve("reduced.yaml");
        Path index = evidence.resolve("index.yaml");
        Files.writeString(plan, Files.readString(frozen).replace("  - " + SUITES.getLast() + "\n", ""));
        writeReceipts(plan, SUITES.subList(0, 2), RUN);
        rejected(check, "A generated plan cannot omit a catalog-selected check", "checks differ from the exact reviewed diff",
                () -> RagEvidenceReview.index(checkout, candidate, plan, index));
        Files.writeString(plan, Files.readString(plan).replace("schema: 2", "schema: 1"));
        writeReceipts(plan, SUITES.subList(0, 2), RUN);
        rejected(check, "Changing the schema cannot turn the subset into a generated index", "requires a schema 2 plan",
                () -> RagEvidenceReview.index(checkout, candidate, plan, index));
        check.same("The shortened plan leaves no output", false, Files.exists(index));
    }

    @Test void keepsBenchmarksOutOfTheDirectReceiptSelectorAndRefusesAmbiguousOwners(Checks check) throws IOException {
        var selection = RagPlanChecks.select(checkout, head, List.of("AiLeagueBenchmarkTest", "ExtentGovernanceTest", "BoardSanity"));
        check.same("The standalone class remains eligible for exact receipts", List.of(SUITES.getFirst()), selection.suites());
        check.same("Benchmarks and platform commands retain their separate guidance",
                List.of("AiLeagueBenchmarkTest", "BoardSanity"), selection.separateChecks());
        Path duplicate = evidence.resolve("duplicate");
        write(sourceFile(duplicate, "ro.atf.chess.governance.audit.ExtentGovernanceTest"), "");
        write(sourceFile(duplicate, "ro.atf.chess.other.ExtentGovernanceTest"), "");
        GitTestChanges.command(duplicate, "init", "--quiet");
        String revision = commit(duplicate, "Ambiguous owners");
        rejected(check, "A short name with two tracked owners needs review", "Ambiguous RAG verification source",
                () -> RagPlanChecks.select(duplicate, revision, List.of("ExtentGovernanceTest")));
    }

    @Test void pilotReportsTheGitSelectionAndValidatesPartialOriginalReceipts(Checks check) throws IOException {
        writeReceipts(frozen, SUITES, RUN);
        Path good = receipt(SUITES.getFirst());
        Path foreign = receipt(SUITES.get(1));
        Files.writeString(foreign, Files.readString(foreign).replace(RUN, "f".repeat(32)));
        Files.delete(receipt(SUITES.getLast()));
        write(evidence.resolve("TEST-foreign.xml"), "<testsuite/>");
        var snapshot = PromotionDocument.parse(cli("--pilot", checkout.toString(), candidate.toString(), base, RUN,
                frozen.toString(), evidence.toString()), "pilot output");
        check.same("The committed diff recalculates the entire ordered selector", SUITES, snapshot.get("diffChecks"));
        check.same("The original plan selector stays separately visible", SUITES, snapshot.get("planChecks"));
        check.same("An unmapped file remains advisory work", List.of("unclaimed.md"), snapshot.get("needsReview"));
        check.same("Documentation has no supplemental UI scopes", List.of(), snapshot.get("requiredUi"));
        check.same("An extra Surefire XML is reported", List.of("TEST-foreign.xml"), snapshot.get("unexpected"));
        var receipts = PromotionDocument.map(snapshot.get("receipts"), "original observed XML");
        check.same("An absent receipt stays unobserved", false, receipts.containsKey(SUITES.getLast()));
        check.same("An original receipt keeps its raw digest and real case count",
                java.util.Map.of("sha256", ReleaseEvidence.digest(good), "cases", 1), receipts.get(SUITES.getFirst()));
        var rejected = PromotionDocument.map(receipts.get(SUITES.get(1)), "foreign received XML");
        check.same("An XML file from another run is rejected", true,
                PromotionDocument.text(rejected, "error").contains("another source or run"));
    }

    @Test void ciPlanReconcilesOriginalXmlWithoutACandidateReceipt(Checks check) throws IOException {
        Path plan = evidence.resolve("ci-plan.yaml");
        String guidance = cli("--ci-plan", checkout.toString(), base, RUN, plan.toString());
        check.same("CI uses the release catalog selector and retains unresolved paths", true,
                guidance.contains("JVM_SELECTOR | " + String.join(",", SUITES))
                        && guidance.contains("NEEDS_REVIEW | unclaimed.md"));
        writeReceipts(plan, SUITES, RUN);
        var review = RagCiReview.review(checkout, plan, evidence);
        check.same("The source review keeps its own scope and exact original receipt", true,
                "CI_SOURCE".equals(review.get("evidenceScope"))
                        && !PromotionDocument.map(review.get("identity"), "CI identity").containsKey("buildSha256")
                        && PromotionDocument.map(review.get("receipts"), "CI receipts").get(SUITES.getFirst())
                            .equals(java.util.Map.of("sha256", ReleaseEvidence.digest(receipt(SUITES.getFirst())), "cases", 1)));
        rejected(check, "The release verifier requires its own candidate plan", "unknown fields in RAG plan",
                () -> RagEvidenceReview.verify(checkout, candidate, plan, evidence.resolve("index.yaml")));
        Files.writeString(plan, Files.readString(plan).replace("  - " + SUITES.getLast() + "\n", ""));
        rejected(check, "Omitting a planned suite invalidates the CI proof", "differs from the exact reviewed diff",
                () -> RagCiReview.review(checkout, plan, evidence));
    }

    @Test void ciPlanAllowsAnEmptyReviewWithoutClaimingJVMExecution(Checks check) throws IOException {
        Path plan = evidence.resolve("ci-plan.yaml");
        var planned = RagCiReview.prepare(checkout, head, RUN, plan);
        var review = RagCiReview.review(checkout, plan, evidence);
        check.same("An empty comparison leaves both test and evidence lists empty", List.of(),
                planned.checks().suites());
        check.same("The review observes zero receipts", java.util.Map.of(), review.get("receipts"));
    }

    @Test void ciGovernancePilotReusesTheOriginalAndRejectsAnotherSelector(Checks check) throws IOException {
        Path plan = evidence.resolve("ci-plan.yaml");
        Path checkpoint = evidence.resolve("langgraph-final.json");
        RagCiReview.prepare(checkout, base, RUN, plan);
        writeReceipts(plan, SUITES, RUN);
        var review = RagCiReview.review(checkout, plan, evidence);
        String suite = SUITES.get(1);
        String original = ReleaseEvidence.digest(receipt(suite));
        var state = Map.of("evidenceScope", "CI_SOURCE", "selection", "MATCH", "status", "NEEDS_REVIEW",
                "identity", review.get("identity"), "planChecks", SUITES, "pins", Map.of(suite, original));
        write(checkpoint, new Yaml().dump(state));
        var reused = RagCiReview.reuse(checkout, plan, evidence, checkpoint);
        check.same("The second reader accepts the exact original for one class", Map.of("sha256", original, "cases", 1),
                reused.get("receipt"));
        check.same("The evidence keeps the complete original selector", String.join(",", SUITES), reused.get("selector"));
        Files.writeString(receipt(suite), Files.readString(receipt(suite)).replace(
                "value=\"" + String.join(",", SUITES) + "\"", "value=\"ChessGovernanceSuite\""));
        rejected(check, "The same class from the governance suite has a different execution selector",
                "requires valid original XML", () -> RagCiReview.reuse(checkout, plan, evidence, checkpoint));
    }

    private void writeReceipts(Path plan, List<String> suites, String run) throws IOException {
        String selector = String.join(",", suites);
        String hash = ReleaseEvidence.digest(plan);
        for (String suite : suites) {
            write(receipt(suite), """
                    <testsuite name="%s" tests="1" failures="0" errors="0" skipped="0">
                      <properties>
                        <property name="chess.preflight.commit" value="%s"/>
                        <property name="chess.preflight.runId" value="%s"/>
                        <property name="chess.rag.planSha256" value="%s"/>
                        <property name="test" value="%s"/>
                      </properties>
                      <testcase classname="%s" name="verified"/>
                    </testsuite>
                    """.formatted(suite, head, run, hash, selector, suite));
        }
    }

    private Path receipt(String suite) { return evidence.resolve("TEST-" + suite + ".xml"); }

    private static Path sourceFile(Path repository, String suite) {
        return repository.resolve("atf-tests/src/test/java/" + suite.replace('.', '/') + ".java");
    }

    private static void writeCandidate(Path file, String source) throws IOException {
        write(file, """
                {"version":"0.18.1","sourceCommit":"%s","apkBytes":1024,"apkSha256":"%s"}
                """.formatted(source, "b".repeat(64)));
    }

    private static String cli(String... arguments) throws IOException {
        var text = new StringWriter();
        ReleaseRag.print(arguments, new PrintWriter(text));
        return text.toString();
    }

    private static void rejected(Checks check, String message, String reason, org.junit.jupiter.api.function.Executable action) {
        var failure = assertThrows(IOException.class, action);
        check.evidence("Rejected advisory input", failure.getMessage());
        check.same(message, true, failure.getMessage().contains(reason));
    }

    private static void write(Path file, String body) throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, body);
    }

    private static String commit(Path root, String message) throws IOException {
        GitTestChanges.command(root, "add", "--all");
        GitTestChanges.command(root, "-c", "user.name=RAG Test", "-c", "user.email=rag-test@example.test",
                "-c", "commit.gpgsign=false", "commit", "--quiet", "-m", message);
        return GitTestChanges.line(GitTestChanges.command(root, "rev-parse", "HEAD"));
    }
}
