package ro.atf.chess.release.rag;

import ro.atf.chess.release.GitTestChanges;
import ro.atf.chess.release.ReleaseEvidence;
import static org.junit.jupiter.api.Assertions.assertThrows;

import atf.testkit.AtfComponentTest;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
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
class RagEvidenceReviewTest {
    private static final String SUITE = "ro.atf.chess.governance.documentation.DocumentationGovernanceTest";
    private static final String RUN = "a".repeat(32);
    private static final String APK_SHA = "b".repeat(64);

    @TempDir static Path checkout;
    @TempDir Path evidence;
    private static String base;
    private static String head;

    @BeforeAll static void reviewedSource() throws IOException {
        write(checkout.resolve("pom.xml"), "<project/>");
        write(checkout.resolve("release-tools/pom.xml"), "<project/>");
        write(checkout.resolve("artifacts/releases/index.json"), "{}");
        Files.createDirectory(checkout.resolve("chess-core"));
        String heading = RagEditionText.wording(RagRouteCatalog.Topic.RELEASE_WORKFLOW).heading();
        write(checkout.resolve("docs/release/README.md"), "# Release\n\n" + heading + "\n\n1. Review evidence.\n");
        write(checkout.resolve("atf-tests/src/test/java/ro/atf/chess/governance/documentation/DocumentationGovernanceTest.java"),
                "package ro.atf.chess;\nclass DocumentationGovernanceTest {}\n");
        write(checkout.resolve("README.md"), "# Baseline\n");
        GitTestChanges.command(checkout, "init", "--quiet");
        commit("Reviewed baseline");
        base = GitTestChanges.line(GitTestChanges.command(checkout, "rev-parse", "HEAD"));
        write(checkout.resolve("README.md"), "# Candidate\n");
        commit("Candidate source");
        head = GitTestChanges.line(GitTestChanges.command(checkout, "rev-parse", "HEAD"));
    }

    @Test void cliBindsActualReceiptsAndRemainsAdvisory(Checks check) throws IOException {
        var input = fixture(SUITE, head);
        String plan = ReleaseEvidence.digest(input.plan());
        String candidate = ReleaseEvidence.digest(input.build());
        String receipt = ReleaseEvidence.digest(input.receipt());
        var buffer = new StringWriter();
        ReleaseRag.print(new String[]{"--evidence", checkout.toString(), input.build().toString(),
                input.plan().toString(), input.index().toString()}, new PrintWriter(buffer));
        String output = buffer.toString();
        check.same("Only the reviewed Git path selects guidance", true, output.contains("COVERED | README.md"));
        check.same("The review names the candidate, plan and raw receipt bytes", true,
                output.contains("candidateReceiptSha256=" + candidate) && output.contains("planSha256=" + plan)
                        && output.contains("RECEIPT_MATCHED | " + SUITE + " sha256=" + receipt + " cases=1"));
        check.same("Advice leaves other guidance unobserved and release admission unexecuted", true,
                output.contains("ADVISORY_ONLY") && output.contains("NOT_RUN") && output.contains("OTHER_GUIDANCE | NOT_OBSERVED")
                        && !output.contains("QUALIFIED") && !output.contains("PASS preflight"));
        check.same("The CLI preserves the verified raw receipt bytes", receipt, ReleaseEvidence.digest(input.receipt()));
    }

    @Test void staleCandidateAndChangedCandidateBytesAreRejected(Checks check) throws IOException {
        var stale = fixture(SUITE, "f".repeat(40));
        rejected(check, "A self-consistent receipt for another commit is stale", stale, "clean candidate source");
        var current = fixture(SUITE, head);
        Files.writeString(current.build(), Files.readString(current.build()) + "\n");
        rejected(check, "Equivalent candidate metadata with different bytes cannot reuse the plan", current, "another candidate receipt");
    }

    @Test void changingPlanBytesCannotRelabelAnExistingExecution(Checks check) throws IOException {
        var input = fixture(SUITE, head);
        Files.writeString(input.plan(), Files.readString(input.plan()) + "# changed after the execution\n");
        rejected(check, "A different exact plan cannot reuse the index", input, "index belongs to another exact plan");
        writeIndex(input);
        rejected(check, "Updating the index cannot rebind the raw execution", input, "execution receipt belongs to another exact plan");
    }

    @Test void missingTamperedAndUnexpectedReceiptsAreRejected(Checks check) throws IOException {
        var input = fixture(SUITE, head);
        String valid = Files.readString(input.receipt());
        Files.delete(input.receipt());
        rejected(check, "A listed receipt must be physically present", input, "Missing or linked RAG evidence");
        Files.writeString(input.receipt(), valid + "\n");
        rejected(check, "Changed raw bytes fail the receipt digest", input, "RAG receipt digest mismatch");
        writeIndex(input);
        Files.writeString(input.index(), Files.readString(input.index()) + "  ro.atf.chess.OtherTest: \"" + APK_SHA + "\"\n");
        rejected(check, "Out-of-plan receipts cannot become evidence", input, "Missing or unexpected receipts");
    }

    @Test void aFreshDigestCannotHideAForeignRunOrFailedTest(Checks check) throws IOException {
        var input = fixture(SUITE, head);
        String valid = Files.readString(input.receipt());
        Files.writeString(input.receipt(), valid.replace(RUN, "e".repeat(32)));
        writeIndex(input);
        rejected(check, "A different execution is rejected even with a matching file digest", input, "another source or run");
        Files.writeString(input.receipt(), valid.replace("/>\n</testsuite>", "><failure/></testcase>\n</testsuite>"));
        writeIndex(input);
        rejected(check, "Passing counters cannot hide a failing testcase", input, "execution contains failure");
        Files.writeString(input.receipt(), valid.replace(head, "e".repeat(40)));
        writeIndex(input);
        rejected(check, "A receipt from another source is rejected even with a matching digest", input, "another source or run");
    }

    @Test void aReceiptMustMatchASelectedOwnerAndItsExactClass(Checks check) throws IOException {
        rejected(check, "An unrelated test cannot be added to the review plan",
                fixture("ro.atf.chess.match.ChessMatchTest", head), "RAG did not select this verification");
        rejected(check, "A differently qualified class with the same short name cannot take the slot",
                fixture("ro.atf.chess.other.DocumentationGovernanceTest", head), "Missing JVM verification source");
    }

    @Test void methodFiltersCannotStandInForThePlannedSuite(Checks check) throws IOException {
        var input = fixture(SUITE, head);
        String valid = Files.readString(input.receipt());
        Files.writeString(input.receipt(), valid.replace("name=\"test\" value=\"" + SUITE,
                "name=\"test\" value=\"" + SUITE + "#verifiedContract"));
        writeIndex(input);
        rejected(check, "One passing method does not cover the planned suite", input, "whole planned suite list");
    }

    private record Evidence(Path build, Path plan, Path index, Path receipt, String suite) { }

    private Evidence fixture(String suite, String source) throws IOException {
        Path dir = Files.createTempDirectory(evidence, "review-");
        var input = new Evidence(dir.resolve("build-artifact.json"), dir.resolve("plan.yaml"), dir.resolve("index.yaml"),
                dir.resolve("TEST-" + suite + ".xml"), suite);
        write(input.build(), """
                {"version":"0.18.1","sourceCommit":"%s","apkBytes":1024,"apkSha256":"%s"}
                """.formatted(source, APK_SHA));
        write(input.plan(), """
                schema: 1
                candidateReceiptSha256: "%s"
                reviewBase: "%s"
                runId: "%s"
                checks:
                  - %s
                """.formatted(ReleaseEvidence.digest(input.build()), base, RUN, suite));
        write(input.receipt(), """
                <testsuite name="%s" tests="1" failures="0" errors="0" skipped="0">
                  <properties>
                    <property name="chess.preflight.commit" value="%s"/>
                    <property name="chess.preflight.runId" value="%s"/>
                    <property name="chess.rag.planSha256" value="%s"/>
                    <property name="test" value="%s"/>
                  </properties>
                  <testcase classname="%s" name="verifiedContract"/>
                </testsuite>
                """.formatted(suite, source, RUN, ReleaseEvidence.digest(input.plan()), suite, suite));
        writeIndex(input);
        return input;
    }

    private static void writeIndex(Evidence input) throws IOException {
        write(input.index(), """
                schema: 1
                planSha256: "%s"
                receipts:
                  %s: "%s"
                """.formatted(ReleaseEvidence.digest(input.plan()), input.suite(), ReleaseEvidence.digest(input.receipt())));
    }

    private static void rejected(Checks check, String message, Evidence input, String reason) {
        var failure = assertThrows(IOException.class,
                () -> RagEvidenceReview.verify(checkout, input.build(), input.plan(), input.index()));
        check.evidence("Rejected advisory input", failure.getMessage());
        check.same(message, true, failure.getMessage().contains(reason));
    }

    private static void write(Path file, String text) throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
    }

    private static void commit(String message) throws IOException {
        GitTestChanges.command(checkout, "add", "--all");
        GitTestChanges.command(checkout, "-c", "user.name=RAG Test", "-c", "user.email=rag-test@example.test",
                "-c", "commit.gpgsign=false", "commit", "--quiet", "-m", message);
    }
}
